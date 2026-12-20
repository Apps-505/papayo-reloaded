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
private val Coral = Color(0xFFB5401C)
private val CoralLight = Color(0xFFFFB59C)

private val LightColors = lightColorScheme(primary = Green, secondary = Coral)

private val DarkColors = darkColorScheme(primary = GreenLight, secondary = CoralLight)

/**
 * Thème de l'application : couleurs dynamiques d'Android 12+ (tirées du fond d'écran),
 * clair ou sombre selon le téléphone. La palette des maquettes ([dynamicColor] faux)
 * sert aux aperçus et aux tests d'écran, pour des captures identiques partout.
 */
@Composable
fun PapayooTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && darkTheme -> dynamicDarkColorScheme(LocalContext.current)
        dynamicColor -> dynamicLightColorScheme(LocalContext.current)
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colorScheme, typography = PapayooTypography, content = content)
}
