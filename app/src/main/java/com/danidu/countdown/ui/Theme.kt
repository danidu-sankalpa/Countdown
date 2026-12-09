package com.danidu.countdown.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF0E0F11)
val CardBg = Color(0xFF1A1B1E)
val Stroke = Color(0xFF2A2B30)
val Muted = Color(0xFF9A9CA3)
val Accent = Color(0xFFE4E4E7)
val OnAccent = Color(0xFF111113)

@Composable
fun CountdownTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            onPrimary = OnAccent,
            background = Bg,
            onBackground = Color.White,
            surface = CardBg,
            onSurface = Color.White,
        ),
        content = content,
    )
}
