package com.mochi.emulator.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

// Mochi Emulator Color Palette
// Premium, modern, minimalist, elegant, gaming, fluid, cohesive

private val DarkColorPalette = darkColorScheme(
    primary = Color(0xFF6C8EBF),       // Muted blue - elegant gaming
    primaryContainer = Color(0xFF1E2D4A),
    secondary = Color(0xFF8FA3BF),     // Soft blue-gray
    secondaryContainer = Color(0xFF28384A),
    tertiary = Color(0xFFA8C0D8),      // Light accent
    tertiaryContainer = Color(0xFF1A2A3A),
    surface = Color(0xFF121212),       // Near black for AMOLED
    surfaceDim = Color(0xFF0A0A0A),
    surfaceBright = Color(0xFF1E1E1E),
    surfaceContainer = Color(0xFF1A1A1A),
    surfaceContainerHigh = Color(0xFF222222),
    surfaceContainerHighest = Color(0xFF2A2A2A),
    background = Color(0xFF0A0A0A),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFFE8EFF8),
    onSecondary = Color(0xFF1A1A2E),
    onSecondaryContainer = Color(0xFFE8EFF8),
    onTertiary = Color(0xFF1A1A2E),
    onTertiaryContainer = Color(0xFFE8EFF8),
    onSurface = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFFB8C8E0),
    onBackground = Color(0xFFFFFFFF),
    outline = Color(0xFF3A4A5A),
    outlineVariant = Color(0xFF2A3A4A),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE8EFF8),
    inverseOnSurface = Color(0xFF121212),
    inversePrimary = Color(0xFF4A6FA5),
    primaryFixed = Color(0xFFD8E8F8),
    primaryFixedDim = Color(0xFFB8D0F0),
    onPrimaryFixed = Color(0xFF0A1A2A),
    onPrimaryFixedVariant = Color(0xFF2A4A7A),
    secondaryFixed = Color(0xFFE0E8F8),
    secondaryFixedDim = Color(0xFFC8D8F0),
    onSecondaryFixed = Color(0xFF0A1A2A),
    onSecondaryFixedVariant = Color(0xFF2A3A5A),
    tertiaryFixed = Color(0xFFF0F8FF),
    tertiaryFixedDim = Color(0xFFD8E8F8),
    onTertiaryFixed = Color(0xFF0A1A2A),
    onTertiaryFixedVariant = Color(0xFF2A3A5A),
)

private val LightColorPalette = lightColorScheme(
    primary = Color(0xFF3A5A8C),       // Deep muted blue
    primaryContainer = Color(0xFFD8E8F8),
    secondary = Color(0xFF5A6A8A),     // Blue-gray
    secondaryContainer = Color(0xFFE0E8F8),
    tertiary = Color(0xFF4A6A8A),      // Accent blue
    tertiaryContainer = Color(0xFFE8F0F8),
    surface = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFF0F4F8),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFEFF4F8),
    surfaceContainerHigh = Color(0xFFE0E8F0),
    surfaceContainerHighest = Color(0xFFD0DCE8),
    background = Color(0xFFFAFCFF),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFF0A1A2A),
    onSecondary = Color(0xFFFFFFFF),
    onSecondaryContainer = Color(0xFF0A1A2A),
    onTertiary = Color(0xFFFFFFFF),
    onTertiaryContainer = Color(0xFF0A1A2A),
    onSurface = Color(0xFF121212),
    onSurfaceVariant = Color(0xFF3A4A5A),
    onBackground = Color(0xFF121212),
    outline = Color(0xFF6A7A8A),
    outlineVariant = Color(0xFFB8C8D8),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF1A1A2E),
    inverseOnSurface = Color(0xFFFAFCFF),
    inversePrimary = Color(0xFFB8D0F0),
    primaryFixed = Color(0xFFD8E8F8),
    primaryFixedDim = Color(0xFFB8D0F0),
    onPrimaryFixed = Color(0xFF0A1A2A),
    onPrimaryFixedVariant = Color(0xFF2A4A7A),
    secondaryFixed = Color(0xFFE0E8F8),
    secondaryFixedDim = Color(0xFFC8D8F0),
    onSecondaryFixed = Color(0xFF0A1A2A),
    onSecondaryFixedVariant = Color(0xFF2A3A5A),
    tertiaryFixed = Color(0xFFF0F8FF),
    tertiaryFixedDim = Color(0xFFD8E8F8),
    onTertiaryFixed = Color(0xFF0A1A2A),
    onTertiaryFixedVariant = Color(0xFF2A3A5A),
)

private val AmoledColorPalette = darkColorScheme(
    primary = Color(0xFF6C8EBF),
    primaryContainer = Color(0xFF1A2A42),
    secondary = Color(0xFF8FA3BF),
    secondaryContainer = Color(0xFF1A2A3A),
    tertiary = Color(0xFFA8C0D8),
    tertiaryContainer = Color(0xFF1A2A3A),
    surface = Color(0xFF000000),       // True black for AMOLED
    surfaceDim = Color(0xFF000000),
    surfaceBright = Color(0xFF0A0A0A),
    surfaceContainer = Color(0xFF0A0A0A),
    surfaceContainerHigh = Color(0xFF121212),
    surfaceContainerHighest = Color(0xFF1A1A1A),
    background = Color(0xFF000000),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFFE8EFF8),
    onSecondary = Color(0xFF1A1A2E),
    onSecondaryContainer = Color(0xFFE8EFF8),
    onTertiary = Color(0xFF1A1A2E),
    onTertiaryContainer = Color(0xFFE8EFF8),
    onSurface = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFFB8C8E0),
    onBackground = Color(0xFFFFFFFF),
    outline = Color(0xFF2A3A4A),
    outlineVariant = Color(0xFF1A2A3A),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE8EFF8),
    inverseOnSurface = Color(0xFF000000),
    inversePrimary = Color(0xFF4A6FA5),
    primaryFixed = Color(0xFFD8E8F8),
    primaryFixedDim = Color(0xFFB8D0F0),
    onPrimaryFixed = Color(0xFF0A1A2A),
    onPrimaryFixedVariant = Color(0xFF2A4A7A),
    secondaryFixed = Color(0xFFE0E8F8),
    secondaryFixedDim = Color(0xFFC8D8F0),
    onSecondaryFixed = Color(0xFF0A1A2A),
    onSecondaryFixedVariant = Color(0xFF2A3A5A),
    tertiaryFixed = Color(0xFFF0F8FF),
    tertiaryFixedDim = Color(0xFFD8E8F8),
    onTertiaryFixed = Color(0xFF0A1A2A),
    onTertiaryFixedVariant = Color(0xFF2A3A5A),
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED
}

data class MochiColors(
    val primary: Color,
    val primaryContainer: Color,
    val onPrimary: Color,
    val onPrimaryContainer: Color,
    val surface: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val background: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    // Gaming-specific colors
    val gameBoyGreen: Color = Color(0xFF8BAC0F),
    val gameBoyDarkGreen: Color = Color(0xFF0F380F),
    val gameBoyLightGreen: Color = Color(0xFF9BBC0F),
    val gameBoyPaleGreen: Color = Color(0xFFD8E8A0),
    val gbaPurple: Color = Color(0xFF7A5AA3),
    val dsBlue: Color = Color(0xFF4A7ABC),
    val ndsRed: Color = Color(0xFFC84A4A),
)

class ThemeViewModel : androidx.lifecycle.ViewModel() {
    var themeMode by mutableStateOf(ThemeMode.SYSTEM)
        private set

    var accentColor by mutableStateOf<Int?>(null)
        private set

    fun setThemeMode(mode: ThemeMode) {
        themeMode = mode
    }

    fun setAccentColor(color: Int?) {
        accentColor = color
    }
}

@Composable
fun MochiTheme(
    darkTheme: Boolean = true,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentColor: Int? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        themeMode == ThemeMode.LIGHT -> LightColorPalette
        themeMode == ThemeMode.DARK -> DarkColorPalette
        themeMode == ThemeMode.AMOLED -> AmoledColorPalette
        else -> if (darkTheme) DarkColorPalette else LightColorPalette
    }

    val customColors = remember {
        MochiColors(
            primary = colorScheme.primary,
            primaryContainer = colorScheme.primaryContainer,
            onPrimary = colorScheme.onPrimary,
            onPrimaryContainer = colorScheme.onPrimaryContainer,
            surface = colorScheme.surface,
            surfaceContainer = colorScheme.surfaceContainer,
            surfaceContainerHigh = colorScheme.surfaceContainerHigh,
            background = colorScheme.background,
            onSurface = colorScheme.onSurface,
            onSurfaceVariant = colorScheme.onSurfaceVariant,
            outline = colorScheme.outline,
            outlineVariant = colorScheme.outlineVariant,
        )
    }

    CompositionLocalProviders(
        LocalMochiColors provides customColors,
        LocalThemeMode provides themeMode,
        LocalAccentColor provides (accentColor?.let { Color(it) })
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MochiTypography,
            shapes = MochiShapes,
            content = content
        )
    }
}

// CompositionLocals for theme access
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalMochiColors = staticCompositionLocalOf { MochiColors(
    primary = Color.Unspecified,
    primaryContainer = Color.Unspecified,
    onPrimary = Color.Unspecified,
    onPrimaryContainer = Color.Unspecified,
    surface = Color.Unspecified,
    surfaceContainer = Color.Unspecified,
    surfaceContainerHigh = Color.Unspecified,
    background = Color.Unspecified,
    onSurface = Color.Unspecified,
    onSurfaceVariant = Color.Unspecified,
    outline = Color.Unspecified,
    outlineVariant = Color.Unspecified,
) }

val LocalThemeMode = staticCompositionLocalOf { ThemeMode.SYSTEM }
val LocalAccentColor = staticCompositionLocalOf { null as Color? }

// Typography
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val MochiTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W700,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = -0.25.sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W700,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W600,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W600,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W600,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W600,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W600,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W500,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W500,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W400,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W400,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W400,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W500,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W500,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W500,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
)

// Shapes
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

val MochiShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

// Extension functions for easy access
@Composable
fun mochiColors(): MochiColors = LocalMochiColors.current

@Composable
fun themeMode(): ThemeMode = LocalThemeMode.current

@Composable
fun accentColor(): Color? = LocalAccentColor.current