package com.leclaude.papayooreloaded

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.leclaude.papayooreloaded.data.settings.ThemeMode
import com.leclaude.papayooreloaded.ui.icons.LocalPlayerIcons
import com.leclaude.papayooreloaded.ui.navigation.PapayooNavHost
import com.leclaude.papayooreloaded.ui.theme.PapayooTheme
import org.koin.compose.viewmodel.koinViewModel

/**
 * Racine de l'interface, commune à l'appli Android et à la version web : thème choisi et navigation.
 * [onNavHostReady] : voir [PapayooNavHost].
 */
@Composable
fun App(onNavHostReady: suspend (NavController) -> Unit = {}) {
    val viewModel: MainViewModel = koinViewModel()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val playerIcons by viewModel.playerIcons.collectAsStateWithLifecycle()
    PapayooTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalPlayerIcons provides playerIcons) {
            PapayooNavHost(onNavHostReady = onNavHostReady)
        }
    }
}
