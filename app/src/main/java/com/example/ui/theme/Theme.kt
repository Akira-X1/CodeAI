package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFC3F400),
    onPrimary = Color(0xFF283500),
    background = Color(0xFF131313),
    onBackground = Color(0xFFE5E2E1),
    surface = Color(0xFF131313),
    onSurface = Color(0xFFE5E2E1),
    error = Color(0xFFFF3B30),
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF4C6A00),
    onPrimary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F9FC),
    onBackground = Color(0xFF1A1D20),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1D20),
    error = Color(0xFFD32F2F),
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    isDark: Boolean = false, // Default to light theme since light is the default
    content: @Composable () -> Unit
) {
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val localColors = if (isDark) DarkCodeAiColors else LightCodeAiColors

    CompositionLocalProvider(
        LocalCodeAiColors provides localColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
