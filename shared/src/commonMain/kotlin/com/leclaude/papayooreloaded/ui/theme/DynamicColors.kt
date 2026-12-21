package com.leclaude.papayooreloaded.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

/** Couleurs tirées du fond d'écran (Android 12+), ou null si la plateforme n'en propose pas. */
@Composable
expect fun dynamicColorScheme(darkTheme: Boolean): ColorScheme?
