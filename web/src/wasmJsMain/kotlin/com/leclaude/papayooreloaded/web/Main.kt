package com.leclaude.papayooreloaded.web

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.window.ComposeViewport
import androidx.navigation.ExperimentalBrowserHistoryApi
import androidx.navigation.bindToBrowserNavigation
import com.leclaude.papayooreloaded.App
import com.leclaude.papayooreloaded.di.repositoryModule
import com.leclaude.papayooreloaded.di.viewModelModule
import com.leclaude.papayooreloaded.web.resources.Res
import com.leclaude.papayooreloaded.web.resources.symbols
import kotlinx.browser.document
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.preloadFont
import org.koin.core.context.startKoin

/** Point d'entrée de la version web : injection de dépendances, puis l'interface commune ([App]). */
@OptIn(ExperimentalComposeUiApi::class, ExperimentalBrowserHistoryApi::class)
fun main() {
    startKoin { modules(webDataModule, repositoryModule, viewModelModule) }
    val body = document.body ?: return
    ComposeViewport(body) {
        WithSymbolFont {
            // Boutons Précédent/Suivant du navigateur et adresse (#partie/12) reliés à la navigation de l'appli.
            App(onNavHostReady = { it.bindToBrowserNavigation() })
        }
    }
    document.getElementById("loading")?.remove()
}

/**
 * Le navigateur ne fournit pas de police de secours à Compose : les symboles absents des polices de l'appli
 * (♠ ♥ ♦ ♣, flèches) s'afficheraient en carrés vides. Une police de symboles est donc préchargée avant l'interface.
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
private fun WithSymbolFont(content: @Composable () -> Unit) {
    val symbols by preloadFont(Res.font.symbols)
    val resolver = LocalFontFamilyResolver.current
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(symbols) {
        symbols?.let {
            resolver.preload(FontFamily(it))
            ready = true
        }
    }
    if (ready) content()
}
