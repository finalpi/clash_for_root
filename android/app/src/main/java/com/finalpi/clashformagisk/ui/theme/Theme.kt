package com.finalpi.clashformagisk.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.finalpi.clashformagisk.data.AccentPreset
import com.finalpi.clashformagisk.data.ThemeMode

/**
 * Refined Material 3 tonal surface hierarchy (inspired by FlClash Prism UI & Material 3 Expressive).
 * Elevation is communicated through distinct tonal container layers rather than wireframe 1dp borders.
 */
object AppColors {
    val AuroraMint = Color(0xFF34E0B6)
    val AuroraCyan = Color(0xFF38BDF8)
    val EmeraldDeep = Color(0xFF0D9488)
    val UploadViolet = Color(0xFF818CF8)
    val UploadBlueLight = Color(0xFF2563EB)
    val Amber = Color(0xFFFBBF24)
    val AmberDeep = Color(0xFFD97706)
    val Coral = Color(0xFFFB7185)
    val CoralDeep = Color(0xFFE11D48)

    // Obsidian Midnight Dark Surface Ladder (zero-border tonal depth)
    val DarkBg = Color(0xFF0B0F14)
    val DarkContainerLowest = Color(0xFF080B0F)
    val DarkContainerLow = Color(0xFF131A23)      // Primary Cards
    val DarkContainer = Color(0xFF18212D)         // Elevated / Nav Bar
    val DarkContainerHigh = Color(0xFF1E2937)     // Nested Concentric Tiles
    val DarkContainerHighest = Color(0xFF273446)  // Highlighted / Active Neutral
    val DarkOutline = Color(0xFF334256)
    val DarkOutlineVariant = Color(0xFF202B3A)
    val DarkOnSurface = Color(0xFFF0F4F8)
    val DarkMuted = Color(0xFF8C9DB2)

    // Architectural Porcelain Light Surface Ladder (pure white cards over soft cool canvas)
    val LightBg = Color(0xFFF2F4F8)
    val LightContainerLowest = Color(0xFFFFFFFF)
    val LightContainerLow = Color(0xFFFFFFFF)     // Primary Cards pop naturally on #F2F4F8
    val LightContainer = Color(0xFFF8FAFC)
    val LightContainerHigh = Color(0xFFEBEFF5)    // Nested Concentric Tiles
    val LightContainerHighest = Color(0xFFE0E6EE)
    val LightOutline = Color(0xFFC8D3E0)
    val LightOutlineVariant = Color(0xFFE3E9F0)
    val LightOnSurface = Color(0xFF101824)
    val LightMuted = Color(0xFF5C6D80)

    // Terminal / Monospace dark backdrop
    val TerminalBg = Color(0xFF0A0F15)
    val TerminalText = Color(0xFFD0E4DC)

    // Curated Flagship Accent Swatches
    fun swatchColor(preset: AccentPreset, dark: Boolean): Color = when (preset) {
        AccentPreset.AURORA_MINT -> if (dark) AuroraMint else EmeraldDeep
        AccentPreset.OCEAN_COBALT -> if (dark) Color(0xFF60A5FA) else Color(0xFF2563EB)
        AccentPreset.CYBER_AMETHYST -> if (dark) Color(0xFFC084FC) else Color(0xFF7C3AED)
        AccentPreset.AMBER_GOLD -> if (dark) Color(0xFFF59E0B) else Color(0xFFD97706)
    }
}

private fun buildDarkScheme(preset: AccentPreset): ColorScheme = when (preset) {
    AccentPreset.AURORA_MINT -> DarkColorScheme
    AccentPreset.OCEAN_COBALT -> DarkColorScheme.copy(
        primary = Color(0xFF60A5FA),
        onPrimary = Color(0xFF062044),
        primaryContainer = Color(0xFF132F52),
        onPrimaryContainer = Color(0xFFDBEAFE),
        secondary = Color(0xFF34D399),
        secondaryContainer = Color(0xFF10382F),
        onSecondaryContainer = Color(0xFFA7F3D0)
    )
    AccentPreset.CYBER_AMETHYST -> DarkColorScheme.copy(
        primary = Color(0xFFC084FC),
        onPrimary = Color(0xFF2B0B4E),
        primaryContainer = Color(0xFF321A4C),
        onPrimaryContainer = Color(0xFFF3E8FF),
        secondary = Color(0xFF38BDF8),
        secondaryContainer = Color(0xFF133047),
        onSecondaryContainer = Color(0xFFBAE6FD)
    )
    AccentPreset.AMBER_GOLD -> DarkColorScheme.copy(
        primary = Color(0xFFFBBF24),
        onPrimary = Color(0xFF2E1A00),
        primaryContainer = Color(0xFF422C0B),
        onPrimaryContainer = Color(0xFFFEF3C7),
        secondary = Color(0xFF38BDF8),
        tertiary = Color(0xFFFB923C)
    )
}

private fun buildLightScheme(preset: AccentPreset): ColorScheme = when (preset) {
    AccentPreset.AURORA_MINT -> LightColorScheme
    AccentPreset.OCEAN_COBALT -> LightColorScheme.copy(
        primary = Color(0xFF2563EB),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDBEAFE),
        onPrimaryContainer = Color(0xFF1E3A8A),
        secondary = Color(0xFF0D9488),
        secondaryContainer = Color(0xFFCCFBF1),
        onSecondaryContainer = Color(0xFF115E59)
    )
    AccentPreset.CYBER_AMETHYST -> LightColorScheme.copy(
        primary = Color(0xFF7C3AED),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFEDE9FE),
        onPrimaryContainer = Color(0xFF4C1D95),
        secondary = Color(0xFF0284C7),
        secondaryContainer = Color(0xFFE0F2FE),
        onSecondaryContainer = Color(0xFF0C4A6E)
    )
    AccentPreset.AMBER_GOLD -> LightColorScheme.copy(
        primary = Color(0xFFD97706),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFEF3C7),
        onPrimaryContainer = Color(0xFF78350F),
        secondary = Color(0xFF0284C7),
        tertiary = Color(0xFFEA580C)
    )
}

@Composable
private fun ColorScheme.animated(): ColorScheme {
    val spec = tween<Color>(durationMillis = 300, easing = FastOutSlowInEasing)
    val primary by animateColorAsState(primary, spec, label = "csPrimary")
    val onPrimary by animateColorAsState(onPrimary, spec, label = "csOnPrimary")
    val primaryContainer by animateColorAsState(primaryContainer, spec, label = "csPrimaryC")
    val onPrimaryContainer by animateColorAsState(onPrimaryContainer, spec, label = "csOnPrimaryC")
    val secondary by animateColorAsState(secondary, spec, label = "csSecondary")
    val secondaryContainer by animateColorAsState(secondaryContainer, spec, label = "csSecondaryC")
    val onSecondaryContainer by animateColorAsState(onSecondaryContainer, spec, label = "csOnSecondaryC")
    val tertiary by animateColorAsState(tertiary, spec, label = "csTertiary")
    val background by animateColorAsState(background, spec, label = "csBg")
    val onBackground by animateColorAsState(onBackground, spec, label = "csOnBg")
    val surface by animateColorAsState(surface, spec, label = "csSurface")
    val onSurface by animateColorAsState(onSurface, spec, label = "csOnSurface")
    val surfaceVariant by animateColorAsState(surfaceVariant, spec, label = "csSurfaceVar")
    val onSurfaceVariant by animateColorAsState(onSurfaceVariant, spec, label = "csOnSurfaceVar")
    val surfaceContainerLowest by animateColorAsState(surfaceContainerLowest, spec, label = "csLowest")
    val surfaceContainerLow by animateColorAsState(surfaceContainerLow, spec, label = "csLow")
    val surfaceContainer by animateColorAsState(surfaceContainer, spec, label = "csCont")
    val surfaceContainerHigh by animateColorAsState(surfaceContainerHigh, spec, label = "csHigh")
    val surfaceContainerHighest by animateColorAsState(surfaceContainerHighest, spec, label = "csHighest")
    val outline by animateColorAsState(outline, spec, label = "csOutline")
    val outlineVariant by animateColorAsState(outlineVariant, spec, label = "csOutlineVar")
    return copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        outline = outline,
        outlineVariant = outlineVariant
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = AppColors.AuroraMint,
    onPrimary = Color(0xFF03231B),
    primaryContainer = Color(0xFF113B33),
    onPrimaryContainer = Color(0xFFA7F5E3),
    secondary = AppColors.AuroraCyan,
    onSecondary = Color(0xFF052033),
    secondaryContainer = Color(0xFF133047),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = AppColors.Amber,
    onTertiary = Color(0xFF2C1B00),
    tertiaryContainer = Color(0xFF3B2B0D),
    onTertiaryContainer = Color(0xFFFDE68A),
    error = AppColors.Coral,
    onError = Color(0xFF3B0814),
    errorContainer = Color(0xFF3E1624),
    onErrorContainer = Color(0xFFFECDD3),
    background = AppColors.DarkBg,
    onBackground = AppColors.DarkOnSurface,
    surface = AppColors.DarkContainerLow,
    onSurface = AppColors.DarkOnSurface,
    surfaceVariant = AppColors.DarkContainerHigh,
    onSurfaceVariant = AppColors.DarkMuted,
    surfaceContainerLowest = AppColors.DarkContainerLowest,
    surfaceContainerLow = AppColors.DarkContainerLow,
    surfaceContainer = AppColors.DarkContainer,
    surfaceContainerHigh = AppColors.DarkContainerHigh,
    surfaceContainerHighest = AppColors.DarkContainerHighest,
    outline = AppColors.DarkOutline,
    outlineVariant = AppColors.DarkOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = AppColors.EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD0FBF1),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = AppColors.UploadBlueLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = AppColors.AmberDeep,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    error = AppColors.CoralDeep,
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337),
    background = AppColors.LightBg,
    onBackground = AppColors.LightOnSurface,
    surface = AppColors.LightContainerLow,
    onSurface = AppColors.LightOnSurface,
    surfaceVariant = AppColors.LightContainerHigh,
    onSurfaceVariant = AppColors.LightMuted,
    surfaceContainerLowest = AppColors.LightContainerLowest,
    surfaceContainerLow = AppColors.LightContainerLow,
    surfaceContainer = AppColors.LightContainer,
    surfaceContainerHigh = AppColors.LightContainerHigh,
    surfaceContainerHighest = AppColors.LightContainerHighest,
    outline = AppColors.LightOutline,
    outlineVariant = AppColors.LightOutlineVariant
)

private val AppTypography = Typography(
    displaySmall = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontSize = 15.5.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.1).sp),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 13.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.2.sp)
)

@Composable
fun ClashForMagiskTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    accentPreset: AccentPreset = AccentPreset.AURORA_MINT,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val context = LocalContext.current
    val targetScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        useDark -> buildDarkScheme(accentPreset)
        else -> buildLightScheme(accentPreset)
    }
    val colorScheme = targetScheme.animated()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !useDark
            controller.isAppearanceLightNavigationBars = !useDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
