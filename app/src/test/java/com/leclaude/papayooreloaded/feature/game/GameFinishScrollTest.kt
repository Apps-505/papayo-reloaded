package com.leclaude.papayooreloaded.feature.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToKeyAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.domain.rules.FinishState
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.round
import com.leclaude.papayooreloaded.ui.theme.PapayooTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h891dp-xxhdpi")
class GameFinishScrollTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val inProgress = SampleGames.game(List(3) { round(45, 45, 60, 75, 25, payooOne = 0) })
    private val finished = inProgress.copy(finish = FinishState(at = 3, manual = true))

    @Test
    fun `finishing a game from the bottom of the screen shows the winner`() {
        var game by mutableStateOf(inProgress)
        composeRule.setContent {
            PapayooTheme {
                val state = GameUiState(loading = false, game = GameUiMapper.map(game, SampleGames.players))
                GameScreen(state, GameActions())
            }
        }
        composeRule.onNode(hasScrollToKeyAction()).performScrollToKey("next")

        game = finished

        composeRule.onNodeWithText("Partie terminée").assertIsDisplayed()
    }
}
