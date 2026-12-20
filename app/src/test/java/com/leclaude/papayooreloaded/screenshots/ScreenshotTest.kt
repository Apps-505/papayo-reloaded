package com.leclaude.papayooreloaded.screenshots

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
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

    protected fun capture(name: String, darkTheme: Boolean = false, content: @Composable () -> Unit) {
        composeRule.setContent {
            PapayooTheme(darkTheme = darkTheme, dynamicColor = false) {
                Surface(color = MaterialTheme.colorScheme.background, content = content)
            }
        }
        composeRule.onRoot().captureRoboImage("src/test/snapshots/$name.png")
    }
}
