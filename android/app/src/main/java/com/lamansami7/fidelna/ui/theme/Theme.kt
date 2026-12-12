package com.lamansami7.fidelna.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.lamansami7.fidelna.domain.ThemeMode

private val LightScheme = lightColorScheme(
    primary = Forest,
    onPrimary = Cream,
    primaryContainer = Sage,
    onPrimaryContainer = ForestDeep,
    secondary = Gold,
    onSecondary = ForestDeep,
    secondaryContainer = Color(0xFFF7E8C7),
    onSecondaryContainer = Color(0xFF4B370F),
    tertiary = Terracotta,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF6E0D6),
    onTertiaryContainer = Color(0xFF4A2213),
    background = Cream,
    onBackground = Ink,
    surface = Cloud,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF3EDE1),
    onSurfaceVariant = MutedInk,
    surfaceTint = Forest,
    outline = Color(0xFFD7CCB9),
    outlineVariant = Color(0xFFEAE2D3),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    inverseSurface = Forest,
    inverseOnSurface = Cream,
    inversePrimary = GoldSoft,
    scrim = Color(0x99000000),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF9FD3BE),
    onPrimary = Color(0xFF05251B),
    primaryContainer = Color(0xFF24483C),
    onPrimaryContainer = Color(0xFFD6F3E5),
    secondary = NightGold,
    onSecondary = Color(0xFF35280B),
    secondaryContainer = Color(0xFF4A3A1C),
    onSecondaryContainer = Color(0xFFF8E3B5),
    tertiary = Color(0xFFE0A080),
    onTertiary = Color(0xFF471F0E),
    tertiaryContainer = Color(0xFF5E3524),
    onTertiaryContainer = Color(0xFFFFDBCB),
    background = NightBackground,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightMuted,
    surfaceTint = Color(0xFF9FD3BE),
    outline = Color(0xFF3B5045),
    outlineVariant = Color(0xFF283C32),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    inverseSurface = Color(0xFFDDE5DC),
    inverseOnSurface = Color(0xFF15231D),
    inversePrimary = Forest,
    scrim = Color(0xCC000000),
)

val LocalFidelnaColors = staticCompositionLocalOf { LightExtras }
val LocalEthiopicFont = staticCompositionLocalOf { Ethiopic }

@Composable
fun FidelnaTheme(
    mode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val scheme = if (dark) DarkScheme else LightScheme
    val extras = if (dark) DarkExtras else LightExtras
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    CompositionLocalProvider(
        LocalFidelnaColors provides extras,
        LocalEthiopicFont provides Ethiopic,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = FidelnaTypography,
            shapes = FidelnaShapes,
            content = content,
        )
    }
}
