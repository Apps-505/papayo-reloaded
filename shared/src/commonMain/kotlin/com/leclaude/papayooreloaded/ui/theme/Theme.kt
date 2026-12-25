package com.leclaude.papayooreloaded.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Fond teinté de vert, cartes blanches, orange pour l'action principale. */
val LightColors = lightColorScheme(
    primary = Color(0xFF1F5C4A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCEBE3),
    onPrimaryContainer = Color(0xFF0B2A20),
    secondary = Color(0xFFC4420E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFDEBE4),
    onSecondaryContainer = Color(0xFF3D1205),
    background = Color(0xFFF0F8F3),
    onBackground = Color(0xFF1B1F1D),
    surface = Color(0xFFF0F8F3),
    onSurface = Color(0xFF1B1F1D),
    surfaceVariant = Color(0xFFE3EFE7),
    onSurfaceVariant = Color(0xFF46564D),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFFFFFFF),
    outlineVariant = Color(0xFFC6D9CE),
)

/** Fond brun très foncé, commun aux applis d'Apps-505. */
val DarkColors = darkColorScheme(
    primary = Color(0xFF8FD1B5),
    onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF1F5C4A),
    onPrimaryContainer = Color(0xFFDCEBE3),
    secondary = Color(0xFFFFB59C),
    onSecondary = Color(0xFF5C1900),
    secondaryContainer = Color(0xFF7A2B10),
    onSecondaryContainer = Color(0xFFFFDBCF),
    background = Color(0xFF1B1718),
    onBackground = Color(0xFFF2E6E1),
    surface = Color(0xFF1B1718),
    onSurface = Color(0xFFF2E6E1),
    surfaceVariant = Color(0xFF3A3233),
    onSurfaceVariant = Color(0xFFD6C5BE),
    surfaceContainerLow = Color(0xFF241F20),
    surfaceContainer = Color(0xFF2A2425),
    surfaceContainerHigh = Color(0xFF2F282A),
    surfaceContainerHighest = Color(0xFF2C2627),
    outlineVariant = Color(0xFF54484A),
)

/**
 * Thème de l'application : couleurs fixes, qui ne suivent pas le fond d'écran, claires ou sombres
 * (docs/adr/0025-design-commun.md).
 */
@Composable
fun PapayooTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = papayooTypography(),
        content = content,
    )
}
