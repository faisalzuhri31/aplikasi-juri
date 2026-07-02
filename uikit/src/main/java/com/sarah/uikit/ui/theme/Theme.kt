package com.sarah.uikit.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary             = Navy700,
    onPrimary           = Color.White,
    primaryContainer    = NavyLight,
    onPrimaryContainer  = Navy900,
    secondary           = Gold500,
    onSecondary         = Color.White,
    secondaryContainer  = GoldLight,
    onSecondaryContainer= Navy900,
    background          = Gray50,
    onBackground        = Gray900,
    surface             = Color.White,
    onSurface           = Gray900,
    surfaceVariant      = Gray100,
    onSurfaceVariant    = Gray600,
    error               = ErrorRed,
    onError             = Color.White,
    outline             = Gray400,
)

private val DarkColors = darkColorScheme(
    primary             = Navy600,
    onPrimary           = Color.White,
    primaryContainer    = Navy800,
    onPrimaryContainer  = NavyLight,
    secondary           = Gold400,
    onSecondary         = Navy900,
    secondaryContainer  = Navy700,
    onSecondaryContainer= Gold300,
    background          = Navy900,
    onBackground        = Color.White,
    surface             = Navy800,
    onSurface           = Color.White,
    surfaceVariant      = Navy700,
    onSurfaceVariant    = Gray400,
    error               = Color(0xFFEF9A9A),
    onError             = ErrorRed,
    outline             = Navy600,
)

@Composable
fun JuriAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}