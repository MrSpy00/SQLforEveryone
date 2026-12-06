package com.aegissoft.sqlforeveryone.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aegissoft.sqlforeveryone.data.local.ThemeMode

private val DarkIdeColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = OnAmberDark,
    primaryContainer = AmberContainerDark,
    onPrimaryContainer = AmberBright,
    secondary = SkyAccent,
    onSecondary = Color(0xFF041C2C),
    secondaryContainer = SkyContainerDark,
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = EmeraldSuccess,
    onTertiary = Color(0xFF032318),
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = CarbonBg,
    onBackground = SlateTextPrimary,
    surface = CarbonSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = CarbonSurfaceHigh,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerLowest = CarbonBg,
    surfaceContainerLow = CarbonSurface,
    surfaceContainer = CarbonSurfaceHigh,
    surfaceContainerHigh = CarbonSurfaceHighest,
    outline = CarbonBorderStrong,
    outlineVariant = CarbonBorder,
    error = CoralError,
    onError = Color(0xFF2F040E),
    errorContainer = CoralContainerDark,
    onErrorContainer = Color(0xFFFECDD3)
)

private val LightStudioColorScheme = lightColorScheme(
    primary = AmberPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = AmberContainerLight,
    onPrimaryContainer = Color(0xFF78350F),
    secondary = SkyAccentLight,
    onSecondary = Color.White,
    secondaryContainer = SkyContainerLight,
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = EmeraldSuccessLight,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = Color(0xFF064E3B),
    background = StoneBg,
    onBackground = InkTextPrimary,
    surface = StoneSurface,
    onSurface = InkTextPrimary,
    surfaceVariant = StoneSurfaceHigh,
    onSurfaceVariant = InkTextSecondary,
    surfaceContainerLowest = StoneSurface,
    surfaceContainerLow = StoneBg,
    surfaceContainer = StoneSurfaceHigh,
    surfaceContainerHigh = StoneSurfaceHighest,
    outline = StoneBorderStrong,
    outlineVariant = StoneBorder,
    error = CoralErrorLight,
    onError = Color.White,
    errorContainer = CoralContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SQLforEveryoneTheme(
    themeMode: ThemeMode = ThemeMode.DARK_IDE,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK_IDE -> true
        ThemeMode.LIGHT_STUDIO -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) DarkIdeColorScheme else LightStudioColorScheme
    val sqlColors = if (useDark) DarkSqlStudioColors else LightSqlStudioColors

    CompositionLocalProvider(
        LocalSqlColors provides sqlColors,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
