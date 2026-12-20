package com.leclaude.papayooreloaded.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val Green = Color(0xFF1F5C4A)
private val GreenLight = Color(0xFF8FD1B5)
private val Coral = Color(0xFFE0603A)
private val CoralLight = Color(0xFFFFB59C)

private val LightColors = lightColorScheme(
    primary = Green,
    secondary = Coral,
)

private val DarkColors = darkColorScheme(
    primary = GreenLight,
    secondary = CoralLight,
)

/**
 * Thème de l'application. Les couleurs dynamiques d'Android 12+ (fond d'écran)
 * sont utilisées si [dynamicColor] est vrai ; sinon, la palette des maquettes.
 */
@Composable
fun PapayooTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && darkTheme -> dynamicDarkColorScheme(LocalContext.current)
        dynamicColor -> dynamicLightColorScheme(LocalContext.current)
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
