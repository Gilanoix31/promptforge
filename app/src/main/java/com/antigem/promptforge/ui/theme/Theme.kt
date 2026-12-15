package com.antigem.promptforge.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.antigem.promptforge.model.PromptLevel
import com.antigem.promptforge.model.ThemeMode

// Ink on paper, with one electric signal colour. No gradients on chrome.
private val LightColors = lightColorScheme(
    primary = Color(0xFF1E3AE0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE2FF),
    onPrimaryContainer = Color(0xFF0B1660),
    secondary = Color(0xFFD9452B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE1D9),
    onSecondaryContainer = Color(0xFF4A0F05),
    tertiary = Color(0xFF0B7A68),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCFF4EC),
    onTertiaryContainer = Color(0xFF04332C),
    background = Color(0xFFF2EFE6),
    onBackground = Color(0xFF14140F),
    surface = Color(0xFFFBF9F2),
    onSurface = Color(0xFF14140F),
    surfaceVariant = Color(0xFFE7E2D4),
    onSurfaceVariant = Color(0xFF5F5B50),
    outline = Color(0xFFC9C2B2),
    outlineVariant = Color(0xFFDFD9CA),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD4),
    onErrorContainer = Color(0xFF410E0B),
    inverseSurface = Color(0xFF181811),
    inverseOnSurface = Color(0xFFF4F1E6),
    inversePrimary = Color(0xFFA9B7FF),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9B7FF),
    onPrimary = Color(0xFF0C1860),
    primaryContainer = Color(0xFF22307A),
    onPrimaryContainer = Color(0xFFDDE2FF),
    secondary = Color(0xFFFF9C86),
    onSecondary = Color(0xFF5A1408),
    secondaryContainer = Color(0xFF7A2314),
    onSecondaryContainer = Color(0xFFFFDAD0),
    tertiary = Color(0xFF57E0C2),
    onTertiary = Color(0xFF00251D),
    tertiaryContainer = Color(0xFF06483C),
    onTertiaryContainer = Color(0xFFB8F5E5),
    background = Color(0xFF0D0D0B),
    onBackground = Color(0xFFF3EFE2),
    surface = Color(0xFF151512),
    onSurface = Color(0xFFF3EFE2),
    surfaceVariant = Color(0xFF20201A),
    onSurfaceVariant = Color(0xFFA6A091),
    outline = Color(0xFF45443B),
    outlineVariant = Color(0xFF2D2D26),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    inverseSurface = Color(0xFFF3EFE2),
    inverseOnSurface = Color(0xFF181811),
    inversePrimary = Color(0xFF1E3AE0),
)

data class LevelColors(
    val accent: Color,
    val container: Color,
    val onContainer: Color,
    val glow: Color,
)

val LocalAppDark = staticCompositionLocalOf { false }

@Composable
fun PromptLevel.levelColors(): LevelColors {
    val dark = LocalAppDark.current
    return when (this) {
        PromptLevel.SIMPLE -> if (dark) LevelColors(
            accent = Color(0xFF57E0C2),
            container = Color(0xFF0A3B31),
            onContainer = Color(0xFFB8F5E5),
            glow = Color(0xFF0E5D4A),
        ) else LevelColors(
            accent = Color(0xFF0B7A68),
            container = Color(0xFFD3F2E9),
            onContainer = Color(0xFF043A30),
            glow = Color(0xFF8FDCC9),
        )

        PromptLevel.INTERMEDIATE -> if (dark) LevelColors(
            accent = Color(0xFFA9B7FF),
            container = Color(0xFF1B2A6E),
            onContainer = Color(0xFFDDE2FF),
            glow = Color(0xFF2A3DA8),
        ) else LevelColors(
            accent = Color(0xFF1E3AE0),
            container = Color(0xFFDDE2FF),
            onContainer = Color(0xFF0B1660),
            glow = Color(0xFFA9B7FF),
        )

        PromptLevel.ADVANCED -> if (dark) LevelColors(
            accent = Color(0xFFC9B2FF),
            container = Color(0xFF2E1F52),
            onContainer = Color(0xFFEDE3FF),
            glow = Color(0xFF5B33B8),
        ) else LevelColors(
            accent = Color(0xFF6B35D6),
            container = Color(0xFFE9DEFF),
            onContainer = Color(0xFF28105C),
            glow = Color(0xFFC6AEFF),
        )

        PromptLevel.COMPLEX -> if (dark) LevelColors(
            accent = Color(0xFFFF9C86),
            container = Color(0xFF441A11),
            onContainer = Color(0xFFFFDAD0),
            glow = Color(0xFF9D2F1C),
        ) else LevelColors(
            accent = Color(0xFFC93A22),
            container = Color(0xFFFFDFD6),
            onContainer = Color(0xFF4A0F05),
            glow = Color(0xFFFFB3A1),
        )
    }
}

// Tight display type for headlines, generous body type for reading.
private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 45.sp,
        letterSpacing = (-1.9).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 38.sp,
        letterSpacing = (-1.5).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 33.sp,
        letterSpacing = (-1.0).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.7).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 23.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.1.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.1.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 9.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.9.sp,
    ),
)

// Squarer than the default Material shapes: this is an instrument, not a toy.
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun PromptForgeTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(LocalAppDark provides dark) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
