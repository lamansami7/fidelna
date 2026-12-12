package com.lamansami7.fidelna.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.R

// Brand palette ---------------------------------------------------------------------------------

val Forest = Color(0xFF143F34)
val ForestDeep = Color(0xFF0C2A22)
val ForestLight = Color(0xFF2C6653)
val Gold = Color(0xFFC99A3F)
val GoldSoft = Color(0xFFEED9A9)
val Cream = Color(0xFFFBF7EE)
val CreamDeep = Color(0xFFF4ECD9)
val Sand = Color(0xFFE7DCC6)
val Terracotta = Color(0xFFB56545)
val Ink = Color(0xFF1B2922)
val MutedInk = Color(0xFF6B7A72)
val Sage = Color(0xFFDDE9DE)
val SageDeep = Color(0xFFC6D9C9)
val Cloud = Color(0xFFFFFFFF)
val ErrorRed = Color(0xFFB3261E)
val SuccessGreen = Color(0xFF3F7D5D)

val NightBackground = Color(0xFF0B1814)
val NightSurface = Color(0xFF12241E)
val NightSurfaceVariant = Color(0xFF1B2F27)
val NightInk = Color(0xFFEDF2EC)
val NightMuted = Color(0xFFA5B6AB)
val NightGold = Color(0xFFE5C078)
val NightSage = Color(0xFF203A30)

// Typography ------------------------------------------------------------------------------------

val Manrope = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold),
)

val Fraunces = FontFamily(
    Font(R.font.fraunces_semibold, FontWeight.SemiBold),
    Font(R.font.fraunces_bold, FontWeight.Bold),
)

val Ethiopic = FontFamily(
    Font(R.font.noto_ethiopic_regular, FontWeight.Normal),
    Font(R.font.noto_ethiopic_medium, FontWeight.Medium),
    Font(R.font.noto_ethiopic_semibold, FontWeight.SemiBold),
    Font(R.font.noto_ethiopic_bold, FontWeight.Bold),
)

val FidelnaTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 46.sp, lineHeight = 50.sp, letterSpacing = (-0.8).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 38.sp, lineHeight = 43.sp, letterSpacing = (-0.5).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.3).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 34.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 27.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 25.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.2.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 25.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 1.1.sp,
    ),
)

val TigrinyaHero = TextStyle(
    fontFamily = Ethiopic, fontWeight = FontWeight.Bold, fontSize = 64.sp, lineHeight = 78.sp,
)

@Immutable
data class FidelnaExtraColors(
    val gold: Color,
    val goldSoft: Color,
    val onGoldSoft: Color,
    val forest: Color,
    val forestDeep: Color,
    val onForest: Color,
    val sage: Color,
    val onSage: Color,
    val terracotta: Color,
    val success: Color,
    val heroTop: Color,
    val heroBottom: Color,
    val isDark: Boolean,
)

val LightExtras = FidelnaExtraColors(
    gold = Gold,
    goldSoft = GoldSoft,
    onGoldSoft = Forest,
    forest = Forest,
    forestDeep = ForestDeep,
    onForest = Cream,
    sage = Sage,
    onSage = Forest,
    terracotta = Terracotta,
    success = SuccessGreen,
    heroTop = Color(0xFF1B4B3D),
    heroBottom = Color(0xFF0D2C24),
    isDark = false,
)

val DarkExtras = FidelnaExtraColors(
    gold = NightGold,
    goldSoft = Color(0xFF4A3A1C),
    onGoldSoft = NightGold,
    forest = Color(0xFF2E6B56),
    forestDeep = Color(0xFF173D31),
    onForest = Color(0xFFF4F9F3),
    sage = NightSage,
    onSage = NightInk,
    terracotta = Color(0xFFD89272),
    success = Color(0xFF8AC7A3),
    heroTop = Color(0xFF1E4A3C),
    heroBottom = Color(0xFF0C241D),
    isDark = true,
)

@Suppress("unused")
val EthiopicItalic = FontFamily(
    Font(R.font.noto_ethiopic_regular, FontWeight.Normal, FontStyle.Italic),
)
