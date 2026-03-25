package org.navgurukul.ella.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.navgurukul.ella.R

val YatraOne = FontFamily(
    Font(R.font.yatra_one_regular, FontWeight.Normal)
)

val Baloo2 = FontFamily(
    Font(R.font.baloo_2_medium, FontWeight.Medium),
    Font(R.font.baloo_2_bold, FontWeight.Bold),
    Font(R.font.baloo_2_extrabold, FontWeight.ExtraBold)
)

val Caveat = FontFamily(
    Font(R.font.caveat_semibold, FontWeight.SemiBold)
)

// Zoe Design System type styles — access via ZoeType.displayHero etc.
object ZoeType {
    val displayHero = TextStyle(
        fontFamily = YatraOne,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 44.sp
    )
    val screenTitle = TextStyle(
        fontFamily = YatraOne,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 36.sp
    )
    val sectionHead = TextStyle(
        fontFamily = Baloo2,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    )
    val body = TextStyle(
        fontFamily = Baloo2,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 24.sp
    )
    val caption = TextStyle(
        fontFamily = Baloo2,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
    val badge = TextStyle(
        fontFamily = Baloo2,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
    val zoeAnnotation = TextStyle(
        fontFamily = Caveat,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    )
    val zoeHint = TextStyle(
        fontFamily = Caveat,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )
}

// Material3 Typography — maps Zoe scale to M3 slots
val Typography = Typography(
    displayLarge = ZoeType.displayHero,
    displayMedium = ZoeType.screenTitle,
    headlineLarge = ZoeType.sectionHead,
    bodyLarge = ZoeType.body,
    bodyMedium = ZoeType.caption,
    labelSmall = ZoeType.badge,
    titleLarge = ZoeType.sectionHead,
    titleMedium = ZoeType.body,
)
