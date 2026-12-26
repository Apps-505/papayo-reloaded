package com.leclaude.papayooreloaded.screenshots

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.domain.rules.FinishState
import com.leclaude.papayooreloaded.feature.game.GameActions
import com.leclaude.papayooreloaded.feature.game.GameScreen
import com.leclaude.papayooreloaded.feature.game.GameUiMapper
import com.leclaude.papayooreloaded.feature.game.GameUiState
import com.leclaude.papayooreloaded.feature.game.ProgressCard
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.round
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class GameScreenshotTest : ScreenshotTest() {

    private val records = listOf(
        round(45, 45, 60, 75, 25, payooOne = 0),
        round(20, 30, 48, 40, 112, payooOne = 4),
        round(50, 40, 60, 70, 30, payooOne = 1),
        round(48, 52, 30, 60, 60, payooOne = 2),
        round(60, 62, 48, 55, 25, payooOne = 4),
        round(70, 45, 70, 40, 25, payooOne = 3),
    )

    private val game = GameUiMapper.map(SampleGames.game(records), SampleGames.players)

    @Test
    fun inProgress() = capture("game_in_progress") {
        GameScreen(GameUiState(loading = false, game = game), GameActions())
    }

    /** Écran assez haut pour montrer les boutons du bas. */
    @Test
    @Config(qualifiers = "+fr-h1500dp")
    fun inProgressWithButtons() = capture("game_in_progress_buttons_fr") {
        GameScreen(GameUiState(loading = false, game = game), GameActions())
    }

    @Test
    fun progressWithSelectedPlayer() = capture("game_progress_selected") {
        ProgressCard(game, selected = 2, onSelect = {})
    }

    @Test
    fun finished() = capture("game_finished", darkTheme = true) {
        val finished = SampleGames.game(records, target = 250).copy(finish = FinishState(at = 2, manual = false))
        GameScreen(GameUiState(loading = false, game = GameUiMapper.map(finished, SampleGames.players)), GameActions())
    }

    @Test
    fun noRoundYet() = capture("game_new") {
        GameScreen(
            GameUiState(loading = false, game = GameUiMapper.map(SampleGames.game(emptyList()), SampleGames.players)),
            GameActions(),
        )
    }
}
