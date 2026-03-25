package org.navgurukul.ella.ui

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.navgurukul.ella.R
import org.navgurukul.ella.ui.components.StampButton
import org.navgurukul.ella.ui.components.ZoeCornerBackground
import org.navgurukul.ella.ui.theme.BlazeMain
import org.navgurukul.ella.ui.theme.BlazeOnMain
import org.navgurukul.ella.ui.theme.CoralMain
import org.navgurukul.ella.ui.theme.ErrorMain
import org.navgurukul.ella.ui.theme.Ink
import org.navgurukul.ella.ui.theme.NeutralMuted
import org.navgurukul.ella.ui.theme.NeutralPrimary
import org.navgurukul.ella.ui.theme.NeutralSecondary
import org.navgurukul.ella.ui.theme.NeutralSurface
import org.navgurukul.ella.ui.theme.ZoeRadius
import org.navgurukul.ella.ui.theme.ZoeSpacing
import org.navgurukul.ella.ui.theme.ZoeType

@Composable
fun NameScreen(
    onProceed: (String) -> Unit,
    onRequestPermission: () -> Unit,
    nameViewModel: NameViewModel = viewModel(),
) {
    val nameInput by nameViewModel.nameInput.collectAsState()
    val isListening by nameViewModel.isListening.collectAsState()
    val error by nameViewModel.error.collectAsState()
    val focusManager = LocalFocusManager.current

    // Pulse animation for mic button when listening
    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val micColor by infiniteTransition.animateColor(
        initialValue = BlazeMain,
        targetValue = CoralMain,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "mic_color",
    )

    ZoeCornerBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = ZoeSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Zoe mascot with ink ring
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

            Spacer(modifier = Modifier.height(ZoeSpacing.xl))

            Text(
                text = "What's your name?",
                style = ZoeType.screenTitle,
                color = NeutralPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(ZoeSpacing.xxl))

            // Name text field
            TextField(
                value = nameInput,
                onValueChange = { nameViewModel.updateName(it) },
                placeholder = {
                    Text(
                        text = "Type your name...",
                        style = ZoeType.body,
                        color = NeutralMuted,
                    )
                },
                textStyle = ZoeType.body.copy(color = NeutralPrimary),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                shape = RoundedCornerShape(ZoeRadius.button),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = NeutralSurface,
                    unfocusedContainerColor = NeutralSurface,
                    disabledContainerColor = NeutralSurface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    focusedTextColor = NeutralPrimary,
                    unfocusedTextColor = NeutralPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            )

            // Error message
            if (error != null) {
                Spacer(modifier = Modifier.height(ZoeSpacing.sm))
                Text(
                    text = error!!,
                    style = ZoeType.caption,
                    color = ErrorMain,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(ZoeSpacing.xl))

            // Mic button
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (isListening) micColor else BlazeMain)
                    .border(2.5.dp, Ink, CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        focusManager.clearFocus()
                        if (!nameViewModel.hasAudioPermission()) {
                            onRequestPermission()
                        } else {
                            nameViewModel.startListening()
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = if (isListening) "Listening..." else "Tap to speak",
                    tint = BlazeOnMain,
                    modifier = Modifier.size(26.dp),
                )
            }

            Spacer(modifier = Modifier.height(ZoeSpacing.sm))

            Text(
                text = if (isListening) "Listening..." else "Tap to speak",
                style = ZoeType.caption,
                color = if (isListening) BlazeMain else NeutralSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.weight(1f))

            StampButton(
                text = "Let's go!",
                onClick = {
                    focusManager.clearFocus()
                    nameViewModel.proceed(onProceed)
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(ZoeSpacing.section))
        }
    }
}
