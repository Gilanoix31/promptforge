package com.antigem.promptforge.ui.theme

import android.app.Activity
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

private val LightColors = lightColorScheme(
    primary = Color(0xFF5B4BDB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6E0FF),
    onPrimaryContainer = Color(0xFF1D125C),
    secondary = Color(0xFFE85D75),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDDE3),
    onSecondaryContainer = Color(0xFF5C1222),
    tertiary = Color(0xFF0F8F7E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCFF5EC),
    onTertiaryContainer = Color(0xFF06352F),
    background = Color(0xFFF6F4FB),
    onBackground = Color(0xFF17131F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF17131F),
    surfaceVariant = Color(0xFFECE8F5),
    onSurfaceVariant = Color(0xFF5E586B),
    outline = Color(0xFFD3CCE0),
    outlineVariant = Color(0xFFE7E1F0),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    inverseSurface = Color(0xFF332D3F),
    inverseOnSurface = Color(0xFFF6F0FF),
    inversePrimary = Color(0xFFC4B5FD),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC7B9FF),
    onPrimary = Color(0xFF2B1A78),
    primaryContainer = Color(0xFF3D2A92),
    onPrimaryContainer = Color(0xFFE7E0FF),
    secondary = Color(0xFFFFB2BE),
    onSecondary = Color(0xFF5B1220),
    secondaryContainer = Color(0xFF7A2333),
    onSecondaryContainer = Color(0xFFFFDDE3),
    tertiary = Color(0xFF5ADBC4),
    onTertiary = Color(0xFF00382F),
    tertiaryContainer = Color(0xFF005146),
    onTertiaryContainer = Color(0xFFB9F5E9),
    background = Color(0xFF0D0B13),
    onBackground = Color(0xFFF2EDFA),
    surface = Color(0xFF15111E),
    onSurface = Color(0xFFF2EDFA),
    surfaceVariant = Color(0xFF221C2E),
    onSurfaceVariant = Color(0xFFB6AEC6),
    outline = Color(0xFF4B435A),
    outlineVariant = Color(0xFF332C40),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    inverseSurface = Color(0xFFF2EDFA),
    inverseOnSurface = Color(0xFF332D3F),
    inversePrimary = Color(0xFF5B4BDB),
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
            accent = Color(0xFF63E0BC),
            container = Color(0xFF123B31),
            onContainer = Color(0xFFB6F5E1),
            glow = Color(0xFF0E5D4A),
        ) else LevelColors(
            accent = Color(0xFF0A7D63),
            container = Color(0xFFDDF6EC),
            onContainer = Color(0xFF073D33),
            glow = Color(0xFF9DEBD3),
        )

        PromptLevel.INTERMEDIATE -> if (dark) LevelColors(
            accent = Color(0xFF8CB8FF),
            container = Color(0xFF172D52),
            onContainer = Color(0xFFD9E7FF),
            glow = Color(0xFF1B4D91),
        ) else LevelColors(
            accent = Color(0xFF1D5FD1),
            container = Color(0xFFE0EAFF),
            onContainer = Color(0xFF0A2D69),
            glow = Color(0xFFAFC8FF),
        )

        PromptLevel.ADVANCED -> if (dark) LevelColors(
            accent = Color(0xFFC3A7FF),
            container = Color(0xFF322052),
            onContainer = Color(0xFFEADFFF),
            glow = Color(0xFF5E32B8),
        ) else LevelColors(
            accent = Color(0xFF6D3BD1),
            container = Color(0xFFEDE2FF),
            onContainer = Color(0xFF2C0F63),
            glow = Color(0xFFCBB2FF),
        )

        PromptLevel.COMPLEX -> if (dark) LevelColors(
            accent = Color(0xFFFFA2B6),
            container = Color(0xFF4A1724),
            onContainer = Color(0xFFFFD9E1),
            glow = Color(0xFF9D2F4B),
        ) else LevelColors(
            accent = Color(0xFFC62A52),
            container = Color(0xFFFFE1E8),
            onContainer = Color(0xFF5A0A1E),
            glow = Color(0xFFFFB3C5),
        )
    }
}

private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black,
        fontSize = 46.sp,
        lineHeight = 48.sp,
        letterSpacing = (-1.8).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black,
        fontSize = 38.sp,
        lineHeight = 41.sp,
        letterSpacing = (-1.4).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-1.0).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 33.sp,
        letterSpacing = (-0.7).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.25).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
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
        letterSpacing = 0.2.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
    ),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun PromptForgeTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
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
