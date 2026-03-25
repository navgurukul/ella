package org.navgurukul.ella.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ZoeColorScheme = lightColorScheme(
    primary = BlazeMain,
    onPrimary = BlazeOnMain,
    primaryContainer = BlazeLightest,
    onPrimaryContainer = BlazeDeepest,

    secondary = RoyalMain,
    onSecondary = RoyalOnMain,
    secondaryContainer = RoyalLightest,
    onSecondaryContainer = RoyalDeepest,

    tertiary = SunMain,
    onTertiary = SunOnMain,
    tertiaryContainer = SunLightest,
    onTertiaryContainer = SunDeepest,

    error = ErrorMain,
    onError = BlazeOnMain,
    errorContainer = ErrorLightest,
    onErrorContainer = ErrorDeep,

    background = NeutralBg,
    onBackground = NeutralPrimary,

    surface = NeutralSurface,
    onSurface = NeutralPrimary,
    surfaceVariant = NeutralBorder,
    onSurfaceVariant = NeutralSecondary,

    outline = NeutralBorder,
    outlineVariant = NeutralMuted,
)

@Composable
fun EllaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ZoeColorScheme,
        typography = Typography,
        content = content
    )
}
