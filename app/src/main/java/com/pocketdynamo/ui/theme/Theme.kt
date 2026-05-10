package com.pocketdynamo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary              = BrandOrange,
    onPrimary            = SurfaceLight,
    primaryContainer     = Color(0xFFFFDDD3),
    onPrimaryContainer   = BrandOrangeDim,

    secondary            = BrandSlate,
    onSecondary          = SurfaceLight,
    secondaryContainer   = Color(0xFFD9E3F5),
    onSecondaryContainer = BrandSlateDim,

    tertiary             = BrandTeal,
    onTertiary           = SurfaceLight,
    tertiaryContainer    = Color(0xFFB8EDE9),
    onTertiaryContainer  = BrandTealDim,

    background           = BackgroundLight,
    onBackground         = OnSurfaceLight,
    surface              = SurfaceLight,
    onSurface            = OnSurfaceLight,
    surfaceVariant       = Color(0xFFEBEBF0),
    onSurfaceVariant     = Color(0xFF5A5A72),
    outline              = Color(0xFFB0B0C0),
    error                = Color(0xFFB00020),
    onError              = SurfaceLight,
)

private val DarkColorScheme = darkColorScheme(
    primary              = BrandOrangeLight,
    onPrimary            = BrandOrangeDim,
    primaryContainer     = Color(0xFF7A2710),
    onPrimaryContainer   = Color(0xFFFFDDD3),

    secondary            = BrandSlateLight,
    onSecondary          = BrandSlateDim,
    secondaryContainer   = Color(0xFF2C3B5F),
    onSecondaryContainer = Color(0xFFD9E3F5),

    tertiary             = BrandTealLight,
    onTertiary           = BrandTealDim,
    tertiaryContainer    = Color(0xFF1A6B61),
    onTertiaryContainer  = Color(0xFFB8EDE9),

    background           = BackgroundDark,
    onBackground         = OnSurfaceDark,
    surface              = SurfaceDark,
    onSurface            = OnSurfaceDark,
    surfaceVariant       = Color(0xFF2A3547),
    onSurfaceVariant     = Color(0xFFADB8CC),
    outline              = Color(0xFF4A5568),
    error                = Color(0xFFCF6679),
    onError              = Color(0xFF370013),
)

@Composable
fun PocketDynamoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
