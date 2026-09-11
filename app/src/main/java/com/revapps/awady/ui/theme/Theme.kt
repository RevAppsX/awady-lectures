package com.revapps.awady.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AwadyGold = Color(0xFFC9A227)
val AwadyGoldLight = Color(0xFFE4C567)
val AwadyDarkBackground = Color(0xFF121008)
val AwadyDarkSurface = Color(0xFF1C1810)

private val DarkColors = darkColorScheme(
    primary = AwadyGold,
    secondary = AwadyGoldLight,
    background = AwadyDarkBackground,
    surface = AwadyDarkSurface,
)

private val LightColors = lightColorScheme(
    primary = AwadyGold,
    secondary = AwadyGoldLight,
)

@Composable
fun AwadyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, content = content)
}
