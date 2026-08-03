package com.example.countdown.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

// Light theme colors - 橙红色主题
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFE86C37),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDCC8),
    onPrimaryContainer = Color(0xFF4A1E00),
    secondary = Color(0xFFE86C37),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDCC8),
    onSecondaryContainer = Color(0xFF4A1E00),
    tertiary = Color(0xFF006874),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCFEBFA),
    onTertiaryContainer = Color(0xFF001F24),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    surface = Color(0xFFFEFCF8),
    onSurface = Color(0xFF1D1B19),
    onSurfaceVariant = Color(0xFF4A4541),
    outline = Color(0xFF7A7570),
    outlineVariant = Color(0xFFCAC5BF),
    surfaceTint = Color(0xFFE86C37),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF33302E),
    inverseOnSurface = Color(0xFFF5F0EB),
    inversePrimary = Color(0xFFFFB590)
)

// Dark theme colors
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB590),
    onPrimary = Color(0xFF692B00),
    primaryContainer = Color(0xFF923E00),
    onPrimaryContainer = Color(0xFFFFDCC8),
    secondary = Color(0xFFFFB590),
    onSecondary = Color(0xFF692B00),
    secondaryContainer = Color(0xFF923E00),
    onSecondaryContainer = Color(0xFFFFDCC8),
    tertiary = Color(0xFFA6CEE5),
    onTertiary = Color(0xFF00363F),
    tertiaryContainer = Color(0xFF004E59),
    onTertiaryContainer = Color(0xFFCFEBFA),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    surface = Color(0xFF1D1B19),
    onSurface = Color(0xFFF5F0EB),
    onSurfaceVariant = Color(0xFFCAC5BF),
    outline = Color(0xFF948F8A),
    outlineVariant = Color(0xFF4A4541),
    surfaceTint = Color(0xFFFFB590),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFFEFCF8),
    inverseOnSurface = Color(0xFF33302E),
    inversePrimary = Color(0xFFE86C37)
)

val CountdownLightColors = LightColorScheme
val CountdownDarkColors = DarkColorScheme