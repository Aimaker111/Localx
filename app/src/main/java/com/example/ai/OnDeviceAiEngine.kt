package com.example.ai

import android.app.ActivityManager
import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.data.local.AccountEntity
import com.example.data.local.DirectMessageEntity
import com.example.data.local.PostSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.nehuatl.llamacpp.LlamaHelper
import java.io.File
import kotlin.math.max

private const val TAG = "OnDeviceAiEngine"

data class DeviceMemorySnapshot(
    val totalRamMb: Long,
    val availableRamMb: Long,
    val isLowRamDevice: Boolean
)

data class GenerationResult(
    val text: String,
    val source: PostSource,
    val tokensPerSec: Float = 0f,
    val durationMs: Long = 0L
)

sealed interface ModelRuntimeState {
    data object Idle : ModelRuntimeState
    data class Loading(val label: String) : ModelRuntimeState
    data class Ready(val modelLabel: String, val modelPath: String, val contextLength: Int) : ModelRuntimeState
    data class Generating(val taskLabel: String, val partialText: String = "") : ModelRuntimeState
    data class Error(val message: String) : ModelRuntimeState
}

/**
 * Runs SmolLM2-360M-Instruct locally on-device using llamacpp-kotlin (native llama.cpp JNI).
 * Serializes all native inference behind a Mutex so 3–4 GB RAM phones stay stable.
 * Gracefully falls back to TemplateFallbackEngine if the model isn't loaded, is warming up, or times out.
 */
class OnDeviceAiEngine(private val context: Context) {
    private val appContext = context.applicationContext
    private val engineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val inferenceMutex = Mutex()

    private val eventFlow = MutableSharedFlow<LlamaHelper.LLMEvent>(
        extraBufferCapacity = 128,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    private var llamaHelper: LlamaHelper? = null
    private var loadedModelPath: String? = null
    private var loadedContextLength: Int = 1024

    private val _runtimeState = MutableStateFlow<ModelRuntimeState>(ModelRuntimeState.Idle)
    val runtimeState: StateFlow<ModelRuntimeState> = _runtimeState.asStateFlow()

    private val _lastTokensPerSec = MutableStateFlow(0f)
    val lastTokensPerSec: StateFlow<Float> = _lastTokensPerSec.asStateFlow()

    private val _memorySnapshot = MutableStateFlow(queryDeviceMemory())
    val memorySnapshot: StateFlow<DeviceMemorySnapshot> = _memorySnapshot.asStateFlow()

    private val _isModelReady = MutableStateFlow(false)
    val isModelReady: StateFlow<Boolean> = _isModelReady.asStateFlow()

    private fun queryDeviceMemory(): DeviceMemorySnapshot {
        val am = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(info)
        val totalMb = info.totalMem / (1024L * 1024L)
        val availMb = info.availMem / (1024L * 1024L)
        return DeviceMemorySnapshot(
            totalRamMb = totalMb,
            availableRamMb = availMb,
            isLowRamDevice = am?.isLowRamDevice == true || totalMb in 1..4300
        )
    }

    fun readDeviceMemory(): DeviceMemorySnapshot {
        val snapshot = queryDeviceMemory()
        _memorySnapshot.value = snapshot
        return snapshot
    }

    suspend fun loadModel(
        pathOrUri: String,
        displayLabel: String = ModelSpec.DISPLAY_NAME,
        contextLength: Int = 1024
    ): Result<Unit> = withContext(Dispatchers.IO) {
        inferenceMutex.withLock {
            try {
                readDeviceMemory()
                _runtimeState.value = ModelRuntimeState.Loading("Warming up $displayLabel…")

                // Unload any prior context cleanly
                llamaHelper?.let { prev ->
                    try {
                        prev.stopPrediction()
                        prev.release()
                    } catch (e: Exception) {
                        Log.w(TAG, "Error releasing previous llama context", e)
                    }
                }
                _isModelReady.value = false

                val normalizedUri = when {
                    pathOrUri.startsWith("content://") -> pathOrUri
                    pathOrUri.startsWith("file://") -> pathOrUri
                    else -> Uri.fromFile(File(pathOrUri)).toString()
                }

                val helper = LlamaHelper(appContext.contentResolver, engineScope, eventFlow)
                llamaHelper = helper

                val safeCtx = if (_memorySnapshot.value.isLowRamDevice) {
                    contextLength.coerceIn(512, 1024)
                } else {
                    contextLength.coerceIn(512, 2048)
                }

                val deferred = CompletableDeferred<Result<Unit>>()
                helper.load(
                    normalizedUri,
                    safeCtx,
                    true, // useMmap: keeps heap pressure tiny on 3–4 GB RAM phones
                    "",
                    {
                        if (!deferred.isCompleted) {
                            deferred.complete(Result.success(Unit))
                        }
                    },
                    { reason ->
                        if (!deferred.isCompleted) {
                            deferred.complete(Result.failure(IllegalStateException(reason)))
                        }
                    }
                )

                val result = withTimeout(90_000L) { deferred.await() }
                if (result.isSuccess) {
                    loadedModelPath = pathOrUri
                    loadedContextLength = safeCtx
                    _isModelReady.value = true
                    _runtimeState.value = ModelRuntimeState.Ready(displayLabel, pathOrUri, safeCtx)
                    readDeviceMemory()
                    Log.i(TAG, "Loaded on-device model $displayLabel (ctx=$safeCtx)")
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Failed to initialize GGUF model."
                    _runtimeState.value = ModelRuntimeState.Error(msg)
                    _isModelReady.value = false
                }
                result
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Log.e(TAG, "Unable to load local model", e)
                val msg = e.localizedMessage ?: "Failed to load SmolLM2 on this device."
                _runtimeState.value = ModelRuntimeState.Error(msg)
                _isModelReady.value = false
                Result.failure(e)
            }
        }
    }

    suspend fun unloadModel() = withContext(Dispatchers.IO) {
        inferenceMutex.withLock {
            try {
                llamaHelper?.stopPrediction()
                llamaHelper?.release()
            } catch (e: Exception) {
                Log.w(TAG, "Unload warning", e)
            }
            llamaHelper = null
            loadedModelPath = null
            _isModelReady.value = false
            _runtimeState.value = ModelRuntimeState.Idle
            readDeviceMemory()
        }
    }

    fun stopActiveGeneration() {
        try {
            llamaHelper?.stopPrediction()
        } catch (e: Exception) {
            Log.w(TAG, "Stop prediction warning", e)
        }
    }

    private fun buildChatMlPrompt(
        systemPrompt: String,
        messages: List<Pair<String, String>>
    ): String {
        val sb = StringBuilder()
        sb.append("<|im_start|>system\n")
        sb.append(systemPrompt.trim())
        sb.append("<|im_end|>\n")
        for ((role, text) in messages) {
            sb.append("<|im_start|>").append(role).append("\n")
            sb.append(text.trim())
            sb.append("<|im_end|>\n")
        }
        sb.append("<|im_start|>assistant\n")
        return sb.toString()
    }

    private fun cleanOutput(raw: String, maxChars: Int = 260): String {
        var cleaned = raw
            .replace("<|im_end|>", "")
            .replace("<|im_start|>", "")
            .replace("<|endoftext|>", "")
            .replace("</s>", "")
            .replace(Regex("^assistant\\s*:?\\s*", RegexOption.IGNORE_CASE), "")
            .trim()
        if (cleaned.startsWith("\"") && cleaned.endsWith("\"") && cleaned.length > 2) {
            cleaned = cleaned.substring(1, cleaned.length - 1).trim()
        }
        // Keep social posts crisp and single-thought
        val firstBlock = cleaned.split("\n\n").firstOrNull()?.trim().orEmpty()
        val chosen = if (firstBlock.length >= 24) firstBlock else cleaned
        return if (chosen.length > maxChars) {
            val cut = chosen.take(maxChars)
            val lastSpace = cut.lastIndexOf(' ')
            if (lastSpace > 80) cut.take(lastSpace).trimEnd(',', ';', ':') + "…" else "$cut…"
        } else {
            chosen
        }
    }

    suspend fun runRawStream(
        systemPrompt: String,
        userPrompt: String,
        taskLabel: String = "Generating",
        timeoutMs: Long = 35_000L,
        maxChars: Int = 360,
        onToken: (String) -> Unit = {}
    ): Result<GenerationResult> = withContext(Dispatchers.IO) {
        val helper = llamaHelper
        if (!_isModelReady.value || helper == null) {
            return@withContext Result.failure(IllegalStateException("SmolLM2 is not loaded yet."))
        }

        val chatPrompt = buildChatMlPrompt(
            systemPrompt = systemPrompt,
            messages = listOf("user" to userPrompt)
        )
        runPromptLocked(helper, chatPrompt, taskLabel, timeoutMs, maxChars, onToken)
    }

    suspend fun generateFeedPost(
        account: AccountEntity,
        topicHint: String,
        existingContents: Set<String>,
        preferTemplatesWhenSlow: Boolean
    ): GenerationResult {
        val helper = llamaHelper
        if (!_isModelReady.value || helper == null) {
            return GenerationResult(
                text = TemplateFallbackEngine.generateFeedPost(account, existingContents),
                source = PostSource.TEMPLATE
            )
        }
        val prompt = buildChatMlPrompt(
            systemPrompt = account.systemPrompt.ifBlank {
                "You write short, authentic social media posts under 200 characters."
            },
            messages = listOf(
                "user" to "Write one short, engaging X post about $topicHint. Output only the post text, no quotes."
            )
        )
        val timeout = if (preferTemplatesWhenSlow) 18_000L else 40_000L
        val result = runPromptLocked(helper, prompt, "Post by @${account.handle}", timeout, 260) {}
        return result.getOrElse {
            GenerationResult(
                text = TemplateFallbackEngine.generateFeedPost(account, existingContents),
                source = PostSource.TEMPLATE
            )
        }
    }

    suspend fun generateReply(
        account: AccountEntity,
        originalPostText: String,
        preferTemplatesWhenSlow: Boolean
    ): GenerationResult {
        val helper = llamaHelper
        if (!_isModelReady.value || helper == null) {
            return GenerationResult(
                text = TemplateFallbackEngine.generateContextualReply(account, originalPostText),
                source = PostSource.TEMPLATE
            )
        }
        val prompt = buildChatMlPrompt(
            systemPrompt = account.systemPrompt.ifBlank {
                "You reply naturally to X posts in 1–2 short sentences."
            },
            messages = listOf(
                "user" to "Reply casually to this post in under 190 characters:\n\"$originalPostText\"\nOutput only the reply."
            )
        )
        val timeout = if (preferTemplatesWhenSlow) 18_000L else 40_000L
        val result = runPromptLocked(helper, prompt, "Reply by @${account.handle}", timeout, 240) {}
        return result.getOrElse {
            GenerationResult(
                text = TemplateFallbackEngine.generateContextualReply(account, originalPostText),
                source = PostSource.TEMPLATE
            )
        }
    }

    suspend fun generateDmReply(
        account: AccountEntity,
        history: List<DirectMessageEntity>,
        userHandle: String,
        latestUserMessage: String,
        preferTemplatesWhenSlow: Boolean,
        onPartial: (String) -> Unit
    ): GenerationResult {
        val helper = llamaHelper
        if (!_isModelReady.value || helper == null) {
            val fallback = TemplateFallbackEngine.generateDmReply(account, latestUserMessage)
            onPartial(fallback)
            return GenerationResult(text = fallback, source = PostSource.TEMPLATE)
        }
        val turns = history
            .takeLast(6)
            .map { msg ->
                val role = if (msg.senderHandle == userHandle) "user" else "assistant"
                role to msg.content
            }
            .toMutableList()
        if (turns.lastOrNull()?.first != "user" || turns.lastOrNull()?.second != latestUserMessage) {
            turns.add("user" to latestUserMessage)
        }
        val prompt = buildChatMlPrompt(
            systemPrompt = "${account.systemPrompt} You are in a direct message chat. Reply naturally in 1–3 concise sentences.",
            messages = turns
        )
        val timeout = if (preferTemplatesWhenSlow) 25_000L else 50_000L
        val result = runPromptLocked(helper, prompt, "DM from @${account.handle}", timeout, 360, onPartial)
        return result.getOrElse {
            val fallback = TemplateFallbackEngine.generateDmReply(account, latestUserMessage)
            onPartial(fallback)
            GenerationResult(text = fallback, source = PostSource.TEMPLATE)
        }
    }

    private suspend fun runPromptLocked(
        helper: LlamaHelper,
        formattedPrompt: String,
        taskLabel: String,
        timeoutMs: Long,
        maxChars: Int,
        onToken: (String) -> Unit
    ): Result<GenerationResult> = inferenceMutex.withLock {
        val startMs = System.currentTimeMillis()
        val buffer = StringBuilder()
        var tokens = 0
        val completed = CompletableDeferred<Result<GenerationResult>>()

        val collectorJob = engineScope.launch {
            eventFlow.collect { event ->
                when (event) {
                    is LlamaHelper.LLMEvent.Ongoing -> {
                        val word = event.word
                        if (word.isNotEmpty()) {
                            buffer.append(word)
                            tokens = max(tokens + 1, event.tokenCount)
                            val display = cleanOutput(buffer.toString(), maxChars)
                            _runtimeState.value = ModelRuntimeState.Generating(taskLabel, display)
                            onToken(display)
                            if (buffer.contains("<|im_end|>") || buffer.length > maxChars + 80) {
                                helper.stopPrediction()
                            }
                        }
                    }
                    is LlamaHelper.LLMEvent.Done -> {
                        val durationMs = max(1L, event.duration.takeIf { it > 0L } ?: (System.currentTimeMillis() - startMs))
                        val finalCount = max(tokens, event.tokenCount)
                        val tps = if (durationMs > 0L) (finalCount * 1000f) / durationMs else 0f
                        _lastTokensPerSec.value = tps
                        val text = cleanOutput(
                            event.fullText.ifBlank { buffer.toString() },
                            maxChars
                        )
                        if (!completed.isCompleted) {
                            if (text.isNotBlank()) {
                                completed.complete(
                                    Result.success(
                                        GenerationResult(
                                            text = text,
                                            source = PostSource.SMOLLM2,
                                            tokensPerSec = tps,
                                            durationMs = durationMs
                                        )
                                    )
                                )
                            } else {
                                completed.complete(Result.failure(IllegalStateException("Model emitted blank output.")))
                            }
                        }
                    }
                    is LlamaHelper.LLMEvent.Error -> {
                        if (!completed.isCompleted) {
                            completed.complete(Result.failure(IllegalStateException(event.message)))
                        }
                    }
                    else -> Unit
                }
            }
        }

        try {
            _runtimeState.value = ModelRuntimeState.Generating(taskLabel, "")
            helper.predict(formattedPrompt, "", false)
            val result = withTimeout(timeoutMs) { completed.await() }
            restoreReadyState()
            result
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "Generation timed out for $taskLabel after ${timeoutMs}ms; stopping")
            helper.stopPrediction()
            val partial = cleanOutput(buffer.toString(), maxChars)
            restoreReadyState()
            if (partial.length >= 24) {
                val dur = max(1L, System.currentTimeMillis() - startMs)
                val tps = (tokens * 1000f) / dur
                _lastTokensPerSec.value = tps
                Result.success(GenerationResult(partial, PostSource.SMOLLM2, tps, dur))
            } else {
                Result.failure(e)
            }
        } catch (e: CancellationException) {
            helper.stopPrediction()
            restoreReadyState()
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "On-device inference failed", e)
            restoreReadyState()
            Result.failure(e)
        } finally {
            collectorJob.cancel()
        }
    }

    private fun restoreReadyState() {
        val path = loadedModelPath
        if (_isModelReady.value && path != null) {
            val label = File(path).nameWithoutExtension.ifBlank { ModelSpec.DISPLAY_NAME }
            _runtimeState.value = ModelRuntimeState.Ready(label, path, loadedContextLength)
        } else {
            _runtimeState.value = ModelRuntimeState.Idle
        }
        readDeviceMemory()
    }
}
