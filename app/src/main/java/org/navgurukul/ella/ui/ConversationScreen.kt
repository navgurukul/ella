package org.navgurukul.ella.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.navgurukul.ella.ConversationState
import org.navgurukul.ella.ConversationViewModel
import org.navgurukul.ella.LatencyMetrics
import org.navgurukul.ella.Message
import org.navgurukul.ella.SttMode
import org.navgurukul.ella.llm.GeminiClient
import org.navgurukul.ella.tts.TtsMode
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
    viewModel: ConversationViewModel,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val messages by viewModel.messages.collectAsState()
    val state by viewModel.state.collectAsState()
    val sttMode by viewModel.sttMode.collectAsState()
    val ttsMode by viewModel.ttsMode.collectAsState()
    val showSettings by viewModel.showSettings.collectAsState()
    val systemPrompt by viewModel.systemPrompt.collectAsState()
    val speechSpeed by viewModel.speechSpeed.collectAsState()
    val temperature by viewModel.temperature.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    if (showSettings) {
        SettingsBottomSheet(
            systemPrompt = systemPrompt,
            sttMode = sttMode,
            ttsMode = ttsMode,
            speechSpeed = speechSpeed,
            temperature = temperature,
            isPiperAvailable = viewModel.isPiperAvailable,
            onDismiss = { viewModel.toggleSettings() },
            onSavePrompt = { viewModel.updateSystemPrompt(it) },
            onResetPrompt = { viewModel.resetSystemPrompt() },
            onToggleStt = { viewModel.toggleStt() },
            onToggleTts = { viewModel.toggleTts() },
            onSpeedChange = { viewModel.setSpeechSpeed(it) },
            onTemperatureChange = { viewModel.setTemperature(it) },
            onClearConversation = { viewModel.clearConversation(); viewModel.toggleSettings() },
        )
    }

    Column(modifier = modifier.fillMaxSize()) {

        // ── Header ────────────────────────────────────────────────────────────
        Surface(shadowElevation = 4.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Ella",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
                Row(modifier = Modifier.align(Alignment.CenterEnd)) {
                    IconButton(onClick = { viewModel.clearConversation() }) {
                        Icon(Icons.Default.Delete, "Clear conversation",
                            tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    IconButton(onClick = { viewModel.toggleSettings() }) {
                        Icon(Icons.Default.Settings, "Settings",
                            tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }

        // ── Engine labels ─────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val sttLabel = if (sttMode == SttMode.WHISPER) "Whisper" else "Android STT"
            val ttsLabel = if (ttsMode == TtsMode.PIPER) "Piper" else "Android TTS"
            AssistChip(onClick = { viewModel.toggleSettings() },
                label = { Text(sttLabel, style = MaterialTheme.typography.labelSmall) })
            AssistChip(onClick = { viewModel.toggleSettings() },
                label = { Text(ttsLabel, style = MaterialTheme.typography.labelSmall) })
            AssistChip(onClick = { viewModel.toggleSettings() },
                label = { Text(GeminiClient.MODEL_NAME, style = MaterialTheme.typography.labelSmall) })
            AssistChip(onClick = { viewModel.toggleSettings() },
                label = { Text("${String.format("%.1f", temperature)}\u00B0", style = MaterialTheme.typography.labelSmall) })
            AssistChip(onClick = { viewModel.toggleSettings() },
                label = { Text("${String.format("%.2f", speechSpeed)}x", style = MaterialTheme.typography.labelSmall) })
        }

        // ── Messages ──────────────────────────────────────────────────────────
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { message ->
                MessageBubble(message)
            }
        }

        // ── Status ────────────────────────────────────────────────────────────
        AnimatedVisibility(
            visible = state != ConversationState.IDLE,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            StatusBar(state, sttMode)
        }

        // ── Mic button ────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            MicButton(
                state = state,
                sttMode = sttMode,
                onRequestPermission = onRequestPermission,
                onStartListening = { viewModel.startListening() },
                onStopListening = { viewModel.stopListening() },
                hasPermission = viewModel.hasAudioPermission()
            )
        }
    }
}

private fun formatMs(ms: Long): String {
    return if (ms < 1000) "${ms}ms" else "%.1fs".format(ms / 1000.0)
}

// ── Message Bubble with inline latency ───────────────────────────────────────

@Composable
private fun MessageBubble(message: Message) {
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val bubbleColor = if (message.isUser)
        MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (message.isUser)
        MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    val shape = if (message.isUser)
        RoundedCornerShape(16.dp, 4.dp, 16.dp, 16.dp)
    else
        RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp)

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(bubbleColor, shape)
                .padding(12.dp, 8.dp)
        ) {
            Text(text = message.text, color = textColor, fontSize = 15.sp)
        }
        // Per-message latency for bot replies
        message.latency?.let { m ->
            Text(
                text = "STT: ${formatMs(m.sttMs)} | LLM: ${formatMs(m.llmMs)} | TTS: ${formatMs(m.ttsMs)} | Total: ${formatMs(m.totalMs)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
            )
        }
    }
}

// ── Settings Bottom Sheet ────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsBottomSheet(
    systemPrompt: String,
    sttMode: SttMode,
    ttsMode: TtsMode,
    speechSpeed: Float,
    temperature: Float,
    isPiperAvailable: Boolean,
    onDismiss: () -> Unit,
    onSavePrompt: (String) -> Unit,
    onResetPrompt: () -> Unit,
    onToggleStt: () -> Unit,
    onToggleTts: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onTemperatureChange: (Float) -> Unit,
    onClearConversation: () -> Unit,
) {
    var editedPrompt by remember(systemPrompt) { mutableStateOf(systemPrompt) }
    var showFullScreenPrompt by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (showFullScreenPrompt) {
        FullScreenPromptEditor(
            prompt = editedPrompt,
            onDone = { newPrompt ->
                editedPrompt = newPrompt
                showFullScreenPrompt = false
            },
            onDismiss = { showFullScreenPrompt = false }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text("Settings", style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))

            // ── System Prompt ──
            SectionHeader("System Prompt")
            OutlinedTextField(
                value = editedPrompt,
                onValueChange = { editedPrompt = it },
                modifier = Modifier.fillMaxWidth().height(200.dp),
                textStyle = MaterialTheme.typography.bodySmall,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                TextButton(onClick = { onSavePrompt(editedPrompt); onDismiss() }) {
                    Text("Save & Restart")
                }
                TextButton(onClick = { onResetPrompt(); onDismiss() }) {
                    Text("Reset Default")
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { showFullScreenPrompt = true }) {
                    Icon(Icons.Default.Fullscreen, "Expand prompt editor")
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            // ── LLM Settings ──
            SectionHeader("LLM")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Model", style = MaterialTheme.typography.bodyMedium)
                Text(GeminiClient.MODEL_NAME, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline)
            }
            Spacer(Modifier.height(8.dp))
            Text("Temperature: ${String.format("%.1f", temperature)}",
                style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = temperature,
                onValueChange = { onTemperatureChange((it * 10).roundToInt() / 10f) },
                valueRange = 0f..2f,
                steps = 19,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Deterministic", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline)
                Text("Creative", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            // ── TTS Settings ──
            SectionHeader("TTS")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Engine", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        if (ttsMode == TtsMode.PIPER) "Piper (Indian accent)" else "Android (default)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    if (ttsMode == TtsMode.PIPER && !isPiperAvailable) {
                        Text("Piper unavailable — using Android fallback",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error)
                    }
                }
                Switch(checked = ttsMode == TtsMode.PIPER, onCheckedChange = { onToggleTts() })
            }
            Spacer(Modifier.height(8.dp))
            Text("Speech Speed: ${String.format("%.2f", speechSpeed)}x",
                style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = speechSpeed,
                onValueChange = { onSpeedChange((it * 20).roundToInt() / 20f) },
                valueRange = 0.5f..1.5f,
                steps = 19,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Slow", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline)
                Text("Fast", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            // ── STT Settings ──
            SectionHeader("STT")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Engine", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        if (sttMode == SttMode.WHISPER) "Whisper (on-device)" else "Android (cloud)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                Switch(checked = sttMode == SttMode.WHISPER, onCheckedChange = { onToggleStt() })
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            // ── Actions ──
            SectionHeader("Actions")
            OutlinedButton(
                onClick = onClearConversation,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                Text("  Clear Conversation", style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

// ── Full-screen prompt editor ────────────────────────────────────────────────

@Composable
private fun FullScreenPromptEditor(
    prompt: String,
    onDone: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember { mutableStateOf(prompt) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Edit System Prompt", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                    TextButton(onClick = { onDone(text) }) {
                        Text("Done")
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    textStyle = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss) { Text("Cancel") }
                    TextButton(onClick = { onDone(text) }) { Text("Apply") }
                }
            }
        }
    }
}

// ── Status Bar ───────────────────────────────────────────────────────────────

@Composable
private fun StatusBar(state: ConversationState, sttMode: SttMode) {
    val label = when (state) {
        ConversationState.LISTENING ->
            if (sttMode == SttMode.WHISPER) "Listening... release mic to transcribe"
            else "Listening..."
        ConversationState.PROCESSING -> "Thinking..."
        ConversationState.SPEAKING -> "Speaking..."
        ConversationState.IDLE -> ""
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center
        )
    }
}

// ── Mic Button ───────────────────────────────────────────────────────────────

@Composable
private fun MicButton(
    state: ConversationState,
    sttMode: SttMode,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
) {
    val isListening = state == ConversationState.LISTENING
    val isDisabled = state == ConversationState.PROCESSING || state == ConversationState.SPEAKING

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.15f else 1f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "scale"
    )

    val containerColor = when {
        isListening -> MaterialTheme.colorScheme.error
        isDisabled -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.primary
    }
    val iconTint = if (isDisabled) MaterialTheme.colorScheme.onSurfaceVariant else Color.White

    if (sttMode == SttMode.WHISPER) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .scale(scale)
                .background(containerColor, CircleShape)
                .pointerInput(isDisabled) {
                    if (!isDisabled) {
                        detectTapGestures(
                            onPress = {
                                if (!hasPermission) { onRequestPermission(); return@detectTapGestures }
                                onStartListening()
                                tryAwaitRelease()
                                onStopListening()
                            }
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                contentDescription = if (isListening) "Recording... release to stop" else "Hold to speak",
                tint = iconTint,
                modifier = Modifier.size(32.dp)
            )
        }
    } else {
        FloatingActionButton(
            onClick = {
                if (!isDisabled && !isListening) {
                    if (hasPermission) onStartListening() else onRequestPermission()
                }
            },
            modifier = Modifier.size(72.dp).scale(scale),
            shape = CircleShape,
            containerColor = containerColor
        ) {
            Icon(
                imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                contentDescription = if (isListening) "Listening..." else "Tap to speak",
                tint = iconTint,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
