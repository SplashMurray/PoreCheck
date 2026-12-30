package com.porecheck.scanner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val PoreCheckColors = lightColorScheme(
    primary = Teal,
    secondary = Amber,
    background = WarmBackground,
    surface = androidx.compose.ui.graphics.Color.White
)

@Composable
fun PoreCheckTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = PoreCheckColors, content = content)
}
