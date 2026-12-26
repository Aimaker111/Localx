package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.DeviceMemorySnapshot
import com.example.ai.DownloadState
import com.example.ai.ModelRuntimeState
import com.example.ai.ModelSpec
import com.example.data.local.AccountEntity
import com.example.data.local.AppPreferences
import com.example.ui.SandboxState
import com.example.ui.components.UserAvatar
import com.example.ui.theme.XTheme

@Composable
fun ModelHubScreen(
    currentUser: AccountEntity?,
    prefs: AppPreferences,
    downloadState: DownloadState,
    runtimeState: ModelRuntimeState,
    isModelReady: Boolean,
    lastTokensPerSec: Float,
    memory: DeviceMemorySnapshot,
    sandbox: SandboxState,
    onOpenDrawer: () -> Unit,
    onStartOrResumeDownload: () -> Unit,
    onPauseDownload: () -> Unit,
    onDeleteDownload: () -> Unit,
    onLoadModel: () -> Unit,
    onUnloadModel: () -> Unit,
    onImportModel: (Uri) -> Unit,
    onRefreshMemory: () -> Unit,
    onToggleAutoGenerate: (Boolean) -> Unit,
    onTogglePreferTemplatesSlow: (Boolean) -> Unit,
    onUpdateSandboxPrompt: (String) -> Unit,
    onRunSandbox: () -> Unit,
    onStopSandbox: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = XTheme.colors
    val ggufPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportModel(uri)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenDrawer) {
                    UserAvatar(account = currentUser, size = 32.dp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Local AI Engine",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            IconButton(
                onClick = onRefreshMemory,
                modifier = Modifier.testTag("model_refresh_ram_btn")
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Refresh RAM stats", tint = colors.textSecondary)
            }
        }
        HorizontalDivider(thickness = 0.75.dp, color = colors.divider)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Hero Model Card
            item {
                Surface(
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isModelReady) colors.repostGreen.copy(alpha = 0.6f) else colors.divider
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(colors.accentContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Memory,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = ModelSpec.DISPLAY_NAME,
                                        color = colors.textPrimary,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${ModelSpec.QUANT_LABEL} · 248 MiB · llama.cpp",
                                        color = colors.textSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            StatusBadge(runtimeState = runtimeState, isReady = isModelReady)
                        }

                        Text(
                            text = "Runs 100% offline directly on your phone — zero cloud API, zero keys. Writes live posts, replies, and DMs for all AI accounts, with instant warm-up templates while loading.",
                            color = colors.textSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        // Runtime state indicator
                        when (runtimeState) {
                            is ModelRuntimeState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = colors.accent
                                    )
                                    Text(runtimeState.label, color = colors.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            is ModelRuntimeState.Error -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.ErrorOutline, null, tint = Color(0xFFF4212E), modifier = Modifier.size(18.dp))
                                    Text(runtimeState.message, color = Color(0xFFF4212E), fontSize = 12.sp)
                                }
                            }
                            is ModelRuntimeState.Ready -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = colors.repostGreen, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Loaded in RAM (${runtimeState.contextLength} ctx · mmap on)",
                                        color = colors.repostGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            else -> Unit
                        }

                        // Download progress section
                        when (downloadState) {
                            is DownloadState.Downloading -> {
                                val downMb = downloadState.bytesDownloaded / (1024f * 1024f)
                                val totMb = downloadState.totalBytes / (1024f * 1024f)
                                val spdMb = downloadState.speedBytesPerSec / (1024f * 1024f)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    LinearProgressIndicator(
                                        progress = { downloadState.progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = colors.accent,
                                        trackColor = colors.divider
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${"%.1f".format(downMb)} / ${"%.1f".format(totMb)} MiB (${(downloadState.progress * 100).toInt()}%)",
                                            color = colors.textPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = if (spdMb > 0.05f) "${"%.2f".format(spdMb)} MiB/s" else "Connecting…",
                                            color = colors.textSecondary,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = onPauseDownload,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("model_pause_btn")
                                    ) {
                                        Icon(Icons.Outlined.Pause, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.model_pause))
                                    }
                                    OutlinedButton(
                                        onClick = onDeleteDownload,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier.height(48.dp).testTag("model_cancel_btn")
                                    ) {
                                        Text(stringResource(R.string.model_cancel), color = Color(0xFFF4212E))
                                    }
                                }
                            }

                            is DownloadState.Paused -> {
                                val downMb = downloadState.bytesDownloaded / (1024f * 1024f)
                                val totMb = downloadState.totalBytes / (1024f * 1024f)
                                LinearProgressIndicator(
                                    progress = { downloadState.progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = Color(0xFFFFA726),
                                    trackColor = colors.divider
                                )
                                Text(
                                    text = "Paused at ${"%.1f".format(downMb)} / ${"%.1f".format(totMb)} MiB",
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = onStartOrResumeDownload,
                                        shape = RoundedCornerShape(999.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("model_resume_btn")
                                    ) {
                                        Icon(Icons.Outlined.PlayArrow, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.model_resume), fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = onDeleteDownload,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.DeleteOutline, null, tint = Color(0xFFF4212E))
                                    }
                                }
                            }

                            is DownloadState.Completed -> {
                                val mb = downloadState.sizeBytes / (1024f * 1024f)
                                Text(
                                    text = "Saved locally: ${"%.1f".format(mb)} MiB verified GGUF",
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (isModelReady) {
                                        OutlinedButton(
                                            onClick = onUnloadModel,
                                            shape = RoundedCornerShape(999.dp),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("model_unload_btn")
                                        ) {
                                            Text(stringResource(R.string.model_unload), color = colors.textPrimary, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Button(
                                            onClick = onLoadModel,
                                            shape = RoundedCornerShape(999.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("model_load_btn")
                                        ) {
                                            Icon(Icons.Outlined.PlayArrow, null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(stringResource(R.string.model_load), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = onDeleteDownload,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier.height(48.dp).testTag("model_delete_btn")
                                    ) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.model_delete), tint = Color(0xFFF4212E))
                                    }
                                }
                            }

                            is DownloadState.Error -> {
                                Text(downloadState.message, color = Color(0xFFF4212E), fontSize = 12.sp)
                                Button(
                                    onClick = onStartOrResumeDownload,
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("model_retry_btn")
                                ) {
                                    Icon(Icons.Outlined.CloudDownload, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Retry download", fontWeight = FontWeight.Bold)
                                }
                            }

                            DownloadState.NotDownloaded -> {
                                Button(
                                    onClick = onStartOrResumeDownload,
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("model_download_btn")
                                ) {
                                    Icon(Icons.Outlined.CloudDownload, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.model_download_cta), fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Zero-permission SAF import option for pre-downloaded .gguf files
                        OutlinedButton(
                            onClick = { ggufPicker.launch(arrayOf("*/*")) },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, colors.divider),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("model_import_btn")
                        ) {
                            Icon(Icons.Outlined.FolderOpen, null, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.model_import_cta), color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Telemetry Strip (RAM + tok/s + context)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        title = "Free RAM",
                        value = "${memory.availableRamMb} MB",
                        sub = "of ${memory.totalRamMb} MB",
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        title = "Speed",
                        value = if (lastTokensPerSec > 0f) "${"%.1f".format(lastTokensPerSec)}" else "—",
                        sub = "tok/sec",
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        title = "Context",
                        value = "${prefs.contextLength}",
                        sub = if (memory.isLowRamDevice) "low-RAM safe" else "mmap on",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick toggles
            item {
                Surface(
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTogglePreferTemplatesSlow(!prefs.preferTemplatesWhenSlow) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Template fallback while slow", color = colors.textPrimary, style = MaterialTheme.typography.titleSmall)
                                Text("Keep feed instant during warm-up or timeouts.", color = colors.textSecondary, fontSize = 12.sp)
                            }
                            Switch(
                                checked = prefs.preferTemplatesWhenSlow,
                                onCheckedChange = onTogglePreferTemplatesSlow,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = colors.accent)
                            )
                        }
                        HorizontalDivider(thickness = 0.65.dp, color = colors.divider)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleAutoGenerate(!prefs.autoGeneratePosts) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Auto-react to my posts", color = colors.textPrimary, style = MaterialTheme.typography.titleSmall)
                                Text("AI accounts like & reply automatically.", color = colors.textSecondary, fontSize = 12.sp)
                            }
                            Switch(
                                checked = prefs.autoGeneratePosts,
                                onCheckedChange = onToggleAutoGenerate,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = colors.accent)
                            )
                        }
                    }
                }
            }

            // Test Prompt Sandbox
            item {
                Surface(
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.Speed, null, tint = colors.accent, modifier = Modifier.size(18.dp))
                            Text(
                                text = "On-device prompt test",
                                color = colors.textPrimary,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        OutlinedTextField(
                            value = sandbox.prompt,
                            onValueChange = onUpdateSandboxPrompt,
                            label = { Text("Prompt") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accent,
                                unfocusedBorderColor = colors.divider,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary
                            ),
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth().testTag("sandbox_prompt_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = if (sandbox.isRunning) onStopSandbox else onRunSandbox,
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (sandbox.isRunning) Color(0xFFF4212E) else colors.accent,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("sandbox_run_btn")
                            ) {
                                Icon(
                                    if (sandbox.isRunning) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (sandbox.isRunning) "Stop" else "Test SmolLM2",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (sandbox.output.isNotBlank() || sandbox.statusNote.isNotBlank()) {
                            Surface(
                                color = colors.background,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    if (sandbox.output.isNotBlank()) {
                                        Text(
                                            text = sandbox.output,
                                            color = colors.textPrimary,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    if (sandbox.statusNote.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = sandbox.statusNote,
                                            color = colors.textSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(92.dp)) }
        }
    }
}

@Composable
private fun StatusBadge(runtimeState: ModelRuntimeState, isReady: Boolean) {
    val colors = XTheme.colors
    val (label, tint, bg) = when {
        runtimeState is ModelRuntimeState.Generating -> Triple("Writing", colors.accent, colors.accentContainer)
        runtimeState is ModelRuntimeState.Loading -> Triple("Loading", Color(0xFFFFA726), colors.elevated)
        isReady -> Triple("Live", colors.repostGreen, colors.repostGreen.copy(alpha = 0.16f))
        runtimeState is ModelRuntimeState.Error -> Triple("Error", Color(0xFFF4212E), Color(0xFFF4212E).copy(alpha = 0.16f))
        else -> Triple("Offline", colors.textSecondary, colors.elevated)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text = label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    val colors = XTheme.colors
    Surface(
        color = colors.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, color = colors.textSecondary, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium)
            Text(sub, color = colors.textSecondary, fontSize = 11.sp)
        }
    }
}
