package com.a7wal.camera.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B4965),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCAE9FF),
    onPrimaryContainer = Color(0xFF001E30),
    secondary = Color(0xFF2D6A4F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8F3DC),
    onSecondaryContainer = Color(0xFF081C15),
    background = Color(0xFFF7F9FB),
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF62B6CB),
    onPrimary = Color(0xFF002A3A),
    secondary = Color(0xFF74C69D),
    onSecondary = Color(0xFF081C15)
)

@Composable
fun A7walTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
