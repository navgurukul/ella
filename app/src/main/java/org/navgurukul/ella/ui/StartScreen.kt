package org.navgurukul.ella.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.navgurukul.ella.R
import org.navgurukul.ella.ui.components.StampButton
import org.navgurukul.ella.ui.components.ZoeCornerBackground
import org.navgurukul.ella.ui.theme.Ink
import org.navgurukul.ella.ui.theme.NeutralPrimary
import org.navgurukul.ella.ui.theme.NeutralSecondary
import org.navgurukul.ella.ui.theme.ZoeSpacing
import org.navgurukul.ella.ui.theme.ZoeType

@Composable
fun StartScreen(onStartClick: () -> Unit) {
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
                    .size(150.dp)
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
                text = "Namaste! I'm Zoe",
                style = ZoeType.screenTitle,
                color = NeutralPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(ZoeSpacing.sm))

            Text(
                text = "Your English speaking buddy",
                style = ZoeType.body,
                color = NeutralSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.weight(1f))

            StampButton(
                text = "Let's Start",
                onClick = onStartClick,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(ZoeSpacing.section))
        }
    }
}
