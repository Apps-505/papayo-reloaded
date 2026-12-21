package com.leclaude.papayooreloaded.screenshots

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.model.VariantChoice
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.rules.GameSetup
import com.leclaude.papayooreloaded.domain.rules.RoundRecord
import com.leclaude.papayooreloaded.domain.rules.SetupChange
import com.leclaude.papayooreloaded.feature.editgame.EditGameActions
import com.leclaude.papayooreloaded.feature.editgame.EditGameLogic
import com.leclaude.papayooreloaded.feature.editgame.EditGameScreen
import com.leclaude.papayooreloaded.feature.editgame.EditGameUiState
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

/** Modification d'une partie en cours : écran de modification, ligne du changement dans le tableau. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class EditGameScreenshotTest : ScreenshotTest() {

    private val max = Player(PlayerId(6), "Max")
    private val players = SampleGames.players + max
    private val ids = SampleGames.ids
    private val records = listOf(
        round(45, 45, 60, 75, 25, payooOne = 0),
        round(20, 30, 48, 40, 112, payooOne = 4),
    )
    private val game = SampleGames.game(records).copy(draft = RoundDraft(Suit.HEARTS))

    /** Léa part, Max arrive avec la moyenne, la cible passe à 500, plus de variantes. */
    private val changed = run {
        val seating = listOf(ids[0], ids[1], max.id, ids[2], ids[3])
        val change = SetupChange(
            beforeRound = 3,
            setup = GameSetup(seating, Variants.NONE, firstDealer = ids[3]),
            arrivals = mapOf(max.id to 108),
            previousTarget = 350,
            target = 500,
        )
        val next = RoundInput(trickPoints = seating.zip(listOf(50, 40, 60, 70, 30)).toMap())
        SampleGames.game(records).copy(
            target = 500,
            changes = listOf(change),
            records =
                records + RoundRecord(next, 500),
        )
    }

    @Test
    fun editScreen() = capture("edit_game") {
        val form = EditGameLogic.initialForm(game).let {
            it.copy(seated = it.seated - ids[4] + max.id, variantChoice = VariantChoice(enabled = false, Variants.NONE))
        }
        EditGameScreen(
            EditGameUiState(loading = false, edit = EditGameLogic.map(form, game, players)),
            EditGameActions(),
        )
    }

    @Test
    fun gameWithChanges() = capture("game_with_changes") {
        GameScreen(GameUiState(loading = false, game = GameUiMapper.map(changed, players)), GameActions())
    }

    @Test
    fun progressOfAnArrivingPlayer() = capture("game_progress_arrival") {
        ProgressCard(GameUiMapper.map(changed, players), selected = 5, onSelect = {})
    }
}
