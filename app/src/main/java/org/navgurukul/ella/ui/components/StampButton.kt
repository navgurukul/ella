package org.navgurukul.ella.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.navgurukul.ella.ui.theme.BlazeMain
import org.navgurukul.ella.ui.theme.BlazeOnMain
import org.navgurukul.ella.ui.theme.Ink
import org.navgurukul.ella.ui.theme.ZoeRadius
import org.navgurukul.ella.ui.theme.ZoeType

@Composable
fun StampButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Hard stamp shadow effect: ink layer offset behind the button
    val offsetX = if (isPressed) 1.dp else 2.dp
    val offsetY = if (isPressed) 1.dp else 2.dp
    val buttonShiftX = if (isPressed) 1.dp else 0.dp
    val buttonShiftY = if (isPressed) 1.dp else 0.dp

    // Outer box reserves space for both the shadow and the button
    Box(modifier = modifier.padding(end = 2.dp, bottom = 2.dp)) {
        // Shadow layer (ink-colored rectangle offset behind)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = offsetX, y = offsetY)
                .clip(RoundedCornerShape(ZoeRadius.button))
                .background(Ink)
        )
        // Button layer (sits on top, shifts on press)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = -buttonShiftX, y = -buttonShiftY)
                .clip(RoundedCornerShape(ZoeRadius.button))
                .background(BlazeMain)
                .border(2.5.dp, Ink, RoundedCornerShape(ZoeRadius.button))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                )
                .padding(vertical = 14.dp, horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = ZoeType.body,
                color = BlazeOnMain,
                textAlign = TextAlign.Center,
            )
        }
    }
}
