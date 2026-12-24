package com.finalpi.clashformagisk.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Curated Emerald-Obsidian palette inspired by modern FlClash / Hiddify Material 3 designs
object AppColors {
    val Emerald = Color(0xFF2DD4A0)
    val EmeraldDeep = Color(0xFF0D9488)
    val EmeraldGlow = Color(0xFF73E0B1)
    val UploadIndigo = Color(0xFFA78BFA)
    val UploadIndigoLight = Color(0xFF6366F1)
    val Amber = Color(0xFFFBBF24)
    val AmberDeep = Color(0xFFD97706)
    val Coral = Color(0xFFFB7185)
    val CoralDeep = Color(0xFFE11D48)

    val DarkBg = Color(0xFF081013)
    val DarkSurface = Color(0xFF101B20)
    val DarkSurfaceHigh = Color(0xFF16242B)
    val DarkOutline = Color(0xFF243740)
    val DarkOnSurface = Color(0xFFEAF4F1)
    val DarkMuted = Color(0xFF8AA1A8)

    val LightBg = Color(0xFFF3F7F6)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceHigh = Color(0xFFEBF3F0)
    val LightOutline = Color(0xFFD5E2DE)
    val LightOnSurface = Color(0xFF0F1F24)
    val LightMuted = Color(0xFF5A7077)
}

private val DarkColorScheme = darkColorScheme(
    primary = AppColors.Emerald,
    onPrimary = Color(0xFF042219),
    primaryContainer = Color(0xFF103A2E),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = AppColors.UploadIndigo,
    onSecondary = Color(0xFF1A103D),
    secondaryContainer = Color(0xFF271F48),
    onSecondaryContainer = Color(0xFFDDD6FE),
    tertiary = AppColors.Amber,
    onTertiary = Color(0xFF2C1B00),
    tertiaryContainer = Color(0xFF3A2A0B),
    onTertiaryContainer = Color(0xFFFDE68A),
    error = AppColors.Coral,
    onError = Color(0xFF3B0814),
    errorContainer = Color(0xFF3E1520),
    onErrorContainer = Color(0xFFFECDD3),
    background = AppColors.DarkBg,
    onBackground = AppColors.DarkOnSurface,
    surface = AppColors.DarkSurface,
    onSurface = AppColors.DarkOnSurface,
    surfaceVariant = AppColors.DarkSurfaceHigh,
    onSurfaceVariant = AppColors.DarkMuted,
    outline = AppColors.DarkOutline,
    outlineVariant = Color(0xFF1A2A32)
)

private val LightColorScheme = lightColorScheme(
    primary = AppColors.EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = AppColors.UploadIndigoLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF312E81),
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
    surface = AppColors.LightSurface,
    onSurface = AppColors.LightOnSurface,
    surfaceVariant = AppColors.LightSurfaceHigh,
    onSurfaceVariant = AppColors.LightMuted,
    outline = AppColors.LightOutline,
    outlineVariant = Color(0xFFE3ECE9)
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.Normal),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp)
)

@Composable
fun ClashForMagiskTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = AppTypography,
        content = content
    )
}
