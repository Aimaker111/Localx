package com.example.ai

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.RandomAccessFile
import java.util.concurrent.TimeUnit

private const val TAG = "ModelDownloader"

object ModelSpec {
    const val DISPLAY_NAME = "SmolLM2-360M-Instruct"
    const val QUANT_LABEL = "Q4_K_S · GGUF"
    const val FILE_NAME = "SmolLM2-360M-Instruct-Q4_K_S.gguf"
    const val EXPECTED_BYTES = 259_915_680L
    const val DOWNLOAD_URL =
        "https://huggingface.co/bartowski/SmolLM2-360M-Instruct-GGUF/resolve/main/SmolLM2-360M-Instruct-Q4_K_S.gguf"
    const val MIN_VALID_BYTES = 20_000_000L
    private val GGUF_MAGIC = byteArrayOf('G'.code.toByte(), 'G'.code.toByte(), 'U'.code.toByte(), 'F'.code.toByte())

    fun isValidGgufHeader(file: File): Boolean {
        if (!file.exists() || file.length() < 16L) return false
        return try {
            FileInputStream(file).use { input ->
                val header = ByteArray(4)
                val read = input.read(header)
                read == 4 && header.contentEquals(GGUF_MAGIC)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed checking GGUF header", e)
            false
        }
    }
}

sealed interface DownloadState {
    data object NotDownloaded : DownloadState
    data class Downloading(
        val bytesDownloaded: Long,
        val totalBytes: Long,
        val speedBytesPerSec: Long
    ) : DownloadState {
        val progress: Float
            get() = if (totalBytes > 0L) (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
    }
    data class Paused(val bytesDownloaded: Long, val totalBytes: Long) : DownloadState {
        val progress: Float
            get() = if (totalBytes > 0L) (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
    }
    data class Completed(val file: File, val sizeBytes: Long) : DownloadState
    data class Error(val message: String, val partialBytes: Long) : DownloadState
}

class ModelDownloader(context: Context) {
    private val modelsDir = File(context.applicationContext.filesDir, "models").apply { mkdirs() }
    val modelFile: File get() = File(modelsDir, ModelSpec.FILE_NAME)
    private val partFile: File get() = File(modelsDir, "${ModelSpec.FILE_NAME}.part")

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val _state = MutableStateFlow<DownloadState>(inspectInitialState())
    val state: StateFlow<DownloadState> = _state.asStateFlow()

    @Volatile
    private var activeCall: okhttp3.Call? = null

    @Volatile
    private var pauseRequested = false

    private fun inspectInitialState(): DownloadState {
        val completed = modelFile
        if (completed.exists() && completed.length() >= ModelSpec.MIN_VALID_BYTES && ModelSpec.isValidGgufHeader(completed)) {
            return DownloadState.Completed(completed, completed.length())
        }
        val partial = partFile
        if (partial.exists() && partial.length() > 0L) {
            return DownloadState.Paused(partial.length(), ModelSpec.EXPECTED_BYTES)
        }
        return DownloadState.NotDownloaded
    }

    fun refreshState() {
        if (_state.value !is DownloadState.Downloading) {
            _state.value = inspectInitialState()
        }
    }

    suspend fun downloadOrResume() = withContext(Dispatchers.IO) {
        if (_state.value is DownloadState.Downloading) return@withContext
        pauseRequested = false

        try {
            if (!modelsDir.exists()) modelsDir.mkdirs()

            var existingBytes = if (partFile.exists()) partFile.length() else 0L
            if (existingBytes >= ModelSpec.EXPECTED_BYTES && ModelSpec.isValidGgufHeader(partFile)) {
                partFile.renameTo(modelFile)
                _state.value = DownloadState.Completed(modelFile, modelFile.length())
                return@withContext
            }

            val reqBuilder = Request.Builder()
                .url(ModelSpec.DOWNLOAD_URL)
                .header("User-Agent", "LocalX-Android/1.0")
            if (existingBytes > 0L) {
                reqBuilder.header("Range", "bytes=$existingBytes-")
            }

            val call = client.newCall(reqBuilder.build())
            activeCall = call
            _state.value = DownloadState.Downloading(existingBytes, ModelSpec.EXPECTED_BYTES, 0L)

            call.execute().use { response ->
                if (!response.isSuccessful && response.code != 206) {
                    if (response.code == 416) {
                        partFile.delete()
                        existingBytes = 0L
                        _state.value = DownloadState.Error("Resume range invalid. Tap Download to restart.", 0L)
                        return@withContext
                    }
                    _state.value = DownloadState.Error(
                        "Download failed (HTTP ${response.code}). Check connection and retry.",
                        existingBytes
                    )
                    return@withContext
                }

                val isResumed = response.code == 206 && existingBytes > 0L
                val body = response.body ?: run {
                    _state.value = DownloadState.Error("Empty response from Hugging Face.", existingBytes)
                    return@withContext
                }

                val contentLength = body.contentLength()
                val totalBytes = when {
                    isResumed && contentLength > 0L -> existingBytes + contentLength
                    contentLength > 0L -> contentLength
                    else -> ModelSpec.EXPECTED_BYTES
                }

                if (!isResumed) {
                    existingBytes = 0L
                    if (partFile.exists()) partFile.delete()
                }

                RandomAccessFile(partFile, "rw").use { raf ->
                    if (isResumed) {
                        raf.seek(existingBytes)
                    } else {
                        raf.setLength(0L)
                    }

                    val buffer = ByteArray(64 * 1024)
                    val input = body.byteStream()
                    var downloaded = existingBytes
                    var windowStartMs = System.currentTimeMillis()
                    var windowBytes = 0L
                    var lastSpeed = 0L

                    while (true) {
                        currentCoroutineContext().ensureActive()
                        if (pauseRequested) {
                            _state.value = DownloadState.Paused(downloaded, totalBytes)
                            return@withContext
                        }
                        val read = input.read(buffer)
                        if (read == -1) break
                        raf.write(buffer, 0, read)
                        downloaded += read
                        windowBytes += read

                        val nowMs = System.currentTimeMillis()
                        val elapsedMs = nowMs - windowStartMs
                        if (elapsedMs >= 350L) {
                            lastSpeed = (windowBytes * 1000L) / elapsedMs.coerceAtLeast(1L)
                            windowStartMs = nowMs
                            windowBytes = 0L
                            _state.value = DownloadState.Downloading(downloaded, totalBytes, lastSpeed)
                        }
                    }
                }

                if (!ModelSpec.isValidGgufHeader(partFile)) {
                    partFile.delete()
                    _state.value = DownloadState.Error(
                        "Downloaded file failed GGUF verification. Please retry.",
                        0L
                    )
                    return@withContext
                }

                if (modelFile.exists()) modelFile.delete()
                val moved = partFile.renameTo(modelFile)
                val finalFile = if (moved) modelFile else partFile
                _state.value = DownloadState.Completed(finalFile, finalFile.length())
            }
        } catch (e: CancellationException) {
            val partialLen = if (partFile.exists()) partFile.length() else 0L
            if (pauseRequested) {
                _state.value = DownloadState.Paused(partialLen, ModelSpec.EXPECTED_BYTES)
            }
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Model download error", e)
            val partialLen = if (partFile.exists()) partFile.length() else 0L
            if (pauseRequested) {
                _state.value = DownloadState.Paused(partialLen, ModelSpec.EXPECTED_BYTES)
            } else {
                _state.value = DownloadState.Error(
                    e.localizedMessage ?: "Network error while downloading SmolLM2.",
                    partialLen
                )
            }
        } finally {
            activeCall = null
        }
    }

    fun pause(downloadJob: Job?) {
        pauseRequested = true
        activeCall?.cancel()
        downloadJob?.cancel()
        val partial = if (partFile.exists()) partFile.length() else 0L
        _state.value = DownloadState.Paused(partial, ModelSpec.EXPECTED_BYTES)
    }

    fun cancelAndDelete(downloadJob: Job?) {
        pauseRequested = true
        activeCall?.cancel()
        downloadJob?.cancel()
        if (partFile.exists()) partFile.delete()
        if (modelFile.exists()) modelFile.delete()
        _state.value = DownloadState.NotDownloaded
    }

    fun deleteDownloadedFile() {
        if (partFile.exists()) partFile.delete()
        if (modelFile.exists()) modelFile.delete()
        _state.value = DownloadState.NotDownloaded
    }
}
