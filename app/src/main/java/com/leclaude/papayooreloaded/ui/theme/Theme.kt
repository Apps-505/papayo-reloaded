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

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F5C4A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCEBE3),
    onPrimaryContainer = Color(0xFF0B2A20),
    secondary = Color(0xFFB5401C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFDEBE4),
    onSecondaryContainer = Color(0xFF3D1205),
    background = Color(0xFFF6F4EF),
    onBackground = Color(0xFF1B1F1D),
    surface = Color(0xFFF6F4EF),
    onSurface = Color(0xFF1B1F1D),
    surfaceVariant = Color(0xFFE4E1D9),
    onSurfaceVariant = Color(0xFF4E5551),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFECE9E2),
    outlineVariant = Color(0xFFCFCBC1),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FD1B5),
    onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF1F5C4A),
    onPrimaryContainer = Color(0xFFDCEBE3),
    secondary = Color(0xFFFFB59C),
    onSecondary = Color(0xFF5C1900),
    secondaryContainer = Color(0xFF7A2B10),
    onSecondaryContainer = Color(0xFFFFDBCF),
    background = Color(0xFF121614),
    onBackground = Color(0xFFE1E3E0),
    surface = Color(0xFF121614),
    onSurface = Color(0xFFE1E3E0),
    surfaceVariant = Color(0xFF3F4945),
    onSurfaceVariant = Color(0xFFBFC9C3),
    surfaceContainerLow = Color(0xFF1A1E1C),
    surfaceContainer = Color(0xFF1E2220),
    surfaceContainerHigh = Color(0xFF282C2A),
    surfaceContainerHighest = Color(0xFF333735),
    outlineVariant = Color(0xFF3F4945),
)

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
