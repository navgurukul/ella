package org.navgurukul.ella.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.navgurukul.ella.R
import org.navgurukul.ella.ui.components.StampButton
import org.navgurukul.ella.ui.theme.BlazeMain
import org.navgurukul.ella.ui.theme.Ink
import org.navgurukul.ella.ui.theme.NeutralBg
import org.navgurukul.ella.ui.theme.NeutralBorder
import org.navgurukul.ella.ui.theme.NeutralMuted
import org.navgurukul.ella.ui.theme.NeutralPrimary
import org.navgurukul.ella.ui.theme.NeutralSecondary
import org.navgurukul.ella.ui.theme.NeutralSurface
import org.navgurukul.ella.ui.theme.RoyalMain
import org.navgurukul.ella.ui.theme.SuccessMain
import org.navgurukul.ella.ui.theme.SunMain
import org.navgurukul.ella.ui.theme.ZoeSpacing
import org.navgurukul.ella.ui.theme.ZoeType

private data class LevelInfo(
    val badgeName: String,
    val cefrLabel: String,
)

private fun levelInfoFor(estimatedLevel: String): LevelInfo = when (estimatedLevel) {
    "Pre-A1" -> LevelInfo("Explorer", "Pre-A1 — Starting out")
    "A1" -> LevelInfo("Explorer", "CEFR Level: A1 — Starting out")
    "A2" -> LevelInfo("Thinker", "CEFR Level: A2 — Building up")
    "B1" -> LevelInfo("Speaker", "CEFR Level: B1 — Getting fluent")
    else -> LevelInfo("Explorer", "CEFR Level: A1 — Starting out")
}

@Composable
private fun badgeColorFor(estimatedLevel: String) = when (estimatedLevel) {
    "A2" -> RoyalMain
    "B1" -> BlazeMain
    "Champion" -> SuccessMain
    else -> SunMain
}

@Composable
fun PlacementResultScreen(
    viewModel: PlacementViewModel,
    onStartLearning: () -> Unit,
) {
    val assessment by viewModel.assessment.collectAsState()
    val level = assessment?.estimatedLevel ?: "A1"
    val levelInfo = levelInfoFor(level)
    val badgeColor = badgeColorFor(level)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeutralBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = ZoeSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(0.3f))

            // ── Zoe mascot ────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .border(2.5.dp, Ink, CircleShape)
                    .clip(CircleShape)
            ) {
                Image(
                    painter = painterResource(R.drawable.zoe_neutral),
                    contentDescription = "Zoe mascot",
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(modifier = Modifier.height(ZoeSpacing.xl))

            // ── Result card with hard shadow ──────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp, end = 4.dp)
            ) {
                // Hard shadow layer
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 4.dp, y = 4.dp)
                        .clip(RoundedCornerShape(ZoeSpacing.md))
                        .background(Ink)
                )
                // Card layer
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(ZoeSpacing.md))
                        .border(1.5.dp, Ink, RoundedCornerShape(ZoeSpacing.md))
                        .background(NeutralSurface)
                        .padding(ZoeSpacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Badge circle
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(badgeColor)
                            .border(2.dp, Ink, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = "⭐", fontSize = 36.sp)
                    }

                    Spacer(modifier = Modifier.height(ZoeSpacing.sm))

                    Text(
                        text = "${levelInfo.badgeName.uppercase()}!",
                        style = ZoeType.sectionHead,
                        color = NeutralPrimary,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(ZoeSpacing.xs))

                    Text(
                        text = "You are an ${levelInfo.badgeName}!",
                        style = ZoeType.body,
                        color = NeutralPrimary,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(ZoeSpacing.sm))

                    Text(
                        text = levelInfo.cefrLabel,
                        style = ZoeType.caption,
                        color = NeutralSecondary,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(ZoeSpacing.lg))

                    LevelProgressStrip(currentLevel = level)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            StampButton(
                text = "Let's Start Learning \u2192",
                onClick = onStartLearning,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(ZoeSpacing.section))
        }
    }
}

@Composable
private fun LevelProgressStrip(currentLevel: String) {
    val steps = listOf("Explorer", "Thinker", "Speaker", "Champion")
    val currentBadge = levelInfoFor(currentLevel).badgeName

    Row(modifier = Modifier.fillMaxWidth()) {
        steps.forEachIndexed { index, step ->
            val isCurrent = step == currentBadge
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (isCurrent) BlazeMain else NeutralBorder)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = step,
                    style = ZoeType.badge,
                    color = if (isCurrent) NeutralPrimary else NeutralMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
