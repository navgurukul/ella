package org.navgurukul.ella.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.navgurukul.ella.ConversationState
import org.navgurukul.ella.Message
import org.navgurukul.ella.R
import org.navgurukul.ella.ui.theme.BlazeMain
import org.navgurukul.ella.ui.theme.BlazeOnMain
import org.navgurukul.ella.ui.theme.CoralMain
import org.navgurukul.ella.ui.theme.Ink
import org.navgurukul.ella.ui.theme.NeutralBg
import org.navgurukul.ella.ui.theme.NeutralBorder
import org.navgurukul.ella.ui.theme.NeutralMuted
import org.navgurukul.ella.ui.theme.NeutralPrimary
import org.navgurukul.ella.ui.theme.NeutralSurface
import org.navgurukul.ella.ui.theme.ZoeSpacing
import org.navgurukul.ella.ui.theme.ZoeType

@Composable
fun PlacementConversationScreen(
    viewModel: PlacementViewModel,
    userName: String,
    onAssessmentComplete: () -> Unit,
    onRequestPermission: () -> Unit,
) {
    val messages by viewModel.messages.collectAsState()
    val state by viewModel.state.collectAsState()
    val assessment by viewModel.assessment.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        viewModel.initPlacement(userName)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    LaunchedEffect(assessment) {
        if (assessment != null) onAssessmentComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeutralBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Header ────────────────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = ZoeSpacing.lg, bottom = ZoeSpacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Let's find your level",
                    style = ZoeType.screenTitle,
                    color = NeutralPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = ZoeSpacing.lg),
                )
                Spacer(modifier = Modifier.height(ZoeSpacing.md))
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .border(2.5.dp, Ink, CircleShape)
                        .clip(CircleShape)
                ) {
                    Image(
                        painter = painterResource(R.drawable.zoe_neutral),
                        contentDescription = "Zoe mascot",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(ZoeSpacing.sm))
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = ZoeSpacing.lg),
                    thickness = 1.dp,
                    color = NeutralBorder,
                )
            }

            // ── Messages ──────────────────────────────────────────────────────
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(ZoeSpacing.base),
                verticalArrangement = Arrangement.spacedBy(ZoeSpacing.sm),
            ) {
                items(messages, key = { it.id }) { message ->
                    PlacementMessageBubble(message)
                }
            }

            // ── Status bar ────────────────────────────────────────────────────
            AnimatedVisibility(
                visible = state != ConversationState.IDLE,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                PlacementStatusBar(state)
            }

            // ── Mic area ──────────────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = ZoeSpacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PlacementMicButton(
                    state = state,
                    hasPermission = viewModel.hasAudioPermission(),
                    onRequestPermission = onRequestPermission,
                    onStartListening = { viewModel.startListening() },
                    onStopListening = { viewModel.stopListening() },
                )
                Spacer(modifier = Modifier.height(ZoeSpacing.xs))
                val micLabel = when (state) {
                    ConversationState.LISTENING -> "Listening..."
                    ConversationState.PROCESSING -> "Thinking..."
                    ConversationState.SPEAKING -> "Speaking..."
                    ConversationState.IDLE -> "Tap to speak"
                }
                Text(
                    text = micLabel,
                    style = ZoeType.caption,
                    color = NeutralMuted,
                )
            }
        }
    }
}

@Composable
private fun PlacementMessageBubble(message: Message) {
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val bubbleColor = if (message.isUser) BlazeMain else NeutralSurface
    val textColor = if (message.isUser) BlazeOnMain else NeutralPrimary
    val shape = if (message.isUser)
        RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomEnd = 16.dp, bottomStart = 16.dp)
    else
        RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(bubbleColor, shape)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(text = message.text, color = textColor, fontSize = 15.sp)
        }
    }
}

@Composable
private fun PlacementStatusBar(state: ConversationState) {
    val label = when (state) {
        ConversationState.LISTENING -> "Listening..."
        ConversationState.PROCESSING -> "Thinking..."
        ConversationState.SPEAKING -> "Speaking..."
        ConversationState.IDLE -> ""
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(NeutralSurface)
            .padding(ZoeSpacing.sm),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = ZoeType.caption,
            color = NeutralMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PlacementMicButton(
    state: ConversationState,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
) {
    val isListening = state == ConversationState.LISTENING
    val isDisabled = state == ConversationState.PROCESSING || state == ConversationState.SPEAKING

    val infiniteTransition = rememberInfiniteTransition(label = "micPulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.15f else 1f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "micScale",
    )

    val bgColor = when {
        isListening -> CoralMain
        isDisabled -> NeutralBorder
        else -> BlazeMain
    }

    Box(
        modifier = Modifier
            .size(72.dp)
            .scale(scale)
            .border(2.5.dp, if (isDisabled) NeutralBorder else Ink, CircleShape)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(enabled = !isDisabled) {
                if (!hasPermission) {
                    onRequestPermission()
                } else if (isListening) {
                    onStopListening()
                } else {
                    onStartListening()
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
            contentDescription = if (isListening) "Stop listening" else "Tap to speak",
            tint = BlazeOnMain,
            modifier = Modifier.size(32.dp),
        )
    }
}
