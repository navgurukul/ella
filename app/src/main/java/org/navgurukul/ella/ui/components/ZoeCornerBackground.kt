package org.navgurukul.ella.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import org.navgurukul.ella.ui.theme.BlazeMain
import org.navgurukul.ella.ui.theme.CoralMain
import org.navgurukul.ella.ui.theme.NeutralBg
import org.navgurukul.ella.ui.theme.RoyalMain
import org.navgurukul.ella.ui.theme.SunMain

private val cornerSize = 130.dp
private val innerRadius = 16.dp

@Composable
fun ZoeCornerBackground(
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeutralBg)
    ) {
        // Top-left: Blaze (orange)
        Box(
            modifier = Modifier
                .size(cornerSize)
                .align(Alignment.TopStart)
                .clip(RoundedCornerShape(bottomEnd = innerRadius))
                .background(BlazeMain)
        )
        // Top-right: Royal (blue)
        Box(
            modifier = Modifier
                .size(cornerSize)
                .align(Alignment.TopEnd)
                .clip(RoundedCornerShape(bottomStart = innerRadius))
                .background(RoyalMain)
        )
        // Bottom-left: Sun (yellow)
        Box(
            modifier = Modifier
                .size(cornerSize)
                .align(Alignment.BottomStart)
                .clip(RoundedCornerShape(topEnd = innerRadius))
                .background(SunMain)
        )
        // Bottom-right: Coral (red)
        Box(
            modifier = Modifier
                .size(cornerSize)
                .align(Alignment.BottomEnd)
                .clip(RoundedCornerShape(topStart = innerRadius))
                .background(CoralMain)
        )

        content()
    }
}
