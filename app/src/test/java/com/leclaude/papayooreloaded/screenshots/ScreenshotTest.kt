package com.leclaude.papayooreloaded.screenshots

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.ui.icons.LocalPlayerIcons
import com.leclaude.papayooreloaded.ui.theme.PapayooTheme
import org.junit.Rule
import org.robolectric.annotation.GraphicsMode

/**
 * Base des tests d'écran : rendu Robolectric natif, palette fixe des maquettes (pas de couleurs dynamiques)
 * pour des captures identiques partout. Références dans `app/src/test/snapshots/`.
 */
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class ScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    /** [screen] : capture tout l'écran, fenêtres de dialogue comprises (sinon, le seul contenu de la page). */
    @OptIn(ExperimentalRoborazziApi::class)
    protected fun capture(
        name: String,
        darkTheme: Boolean = false,
        screen: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        composeRule.setContent {
            PapayooTheme(darkTheme = darkTheme, dynamicColor = false) {
                CompositionLocalProvider(LocalPlayerIcons provides SampleGames.icons) {
                    Surface(color = MaterialTheme.colorScheme.background, content = content)
                }
            }
        }
        val path = "src/test/snapshots/$name.png"
        if (screen) captureScreenRoboImage(path) else composeRule.onRoot().captureRoboImage(path)
    }
}
