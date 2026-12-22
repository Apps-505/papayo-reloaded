package com.leclaude.papayooreloaded

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.leclaude.papayooreloaded.data.settings.ThemeMode
import com.leclaude.papayooreloaded.feature.backup.EndOfGameBackupHost
import com.leclaude.papayooreloaded.ui.components.UpdateBanner
import com.leclaude.papayooreloaded.ui.icons.LocalPlayerIcons
import com.leclaude.papayooreloaded.ui.navigation.PapayooNavHost
import com.leclaude.papayooreloaded.ui.theme.PapayooTheme
import org.koin.compose.viewmodel.koinViewModel

/** Marge basse de la confirmation de sauvegarde, au-dessus de la barre de navigation de l'appli. */
private val SnackbarBottomOffset = 88.dp

/**
 * Racine de l'interface, commune à l'appli Android et à la version web : thème choisi, navigation, bandeau de
 * mise à jour (version web) et sauvegarde de fin de partie.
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
    val updateBanner by viewModel.updateBanner.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    PapayooTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalPlayerIcons provides playerIcons) {
            Box(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize()) {
                    if (updateBanner) {
                        UpdateBanner(onReload = viewModel::applyUpdate, onClose = viewModel::closeUpdateBanner)
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .then(
                                if (updateBanner) Modifier.consumeWindowInsets(WindowInsets.statusBars) else Modifier,
                            ),
                    ) {
                        PapayooNavHost(onNavHostReady = onNavHostReady)
                    }
                }
                EndOfGameBackupHost(snackbar)
                SnackbarHost(
                    hostState = snackbar,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = SnackbarBottomOffset),
                )
            }
        }
    }
}
