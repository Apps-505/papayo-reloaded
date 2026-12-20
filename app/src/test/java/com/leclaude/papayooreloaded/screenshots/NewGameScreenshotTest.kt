package com.leclaude.papayooreloaded.screenshots

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.domain.model.BetPenalty
import com.leclaude.papayooreloaded.domain.model.BetVariant
import com.leclaude.papayooreloaded.domain.model.PassRotation
import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.VariantChoice
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.feature.newgame.NameError
import com.leclaude.papayooreloaded.feature.newgame.NewGameActions
import com.leclaude.papayooreloaded.feature.newgame.NewGameScreen
import com.leclaude.papayooreloaded.feature.newgame.NewGameUiState
import com.leclaude.papayooreloaded.feature.newgame.VariantsSection
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class NewGameScreenshotTest : ScreenshotTest() {

    private val players = listOf("Camille", "Paul", "Julie", "Sam", "Léa", "Hugo", "Inès")
        .mapIndexed { index, name -> Player(PlayerId(index + 1L), name) }

    private val variants = Variants(
        grandSlam = true,
        payooOneBonus = true,
        bet = BetVariant(BetPenalty.Fixed()),
        passRotation = PassRotation.Progressive,
    )

    private val filled = NewGameUiState(
        knownPlayers = players,
        seated = players.take(5),
        target = 350,
        variantChoice = VariantChoice(enabled = true, variants = variants),
    )

    @Test
    fun playersSeated() = capture("new_game_players") { NewGameScreen(filled, NewGameActions()) }

    @Test
    fun notEnoughPlayers() = capture("new_game_not_enough_players") {
        NewGameScreen(filled.copy(seated = players.take(2), target = 420), NewGameActions())
    }

    @Test
    fun newPlayerDialogWithError() = capture("new_game_name_taken") {
        NewGameScreen(filled.copy(newPlayerDialog = true, nameError = NameError.Taken("Paul")), NewGameActions())
    }

    @Test
    fun variantsEnabled() = capture("new_game_variants") {
        VariantsSection(choice = filled.variantChoice, playerCount = 5, onEnabled = {}, onVariants = {})
    }

    @Test
    fun variantsLeftRightWithoutPassRound() = capture("new_game_variants_left_right", darkTheme = true) {
        VariantsSection(
            choice = VariantChoice(
                enabled = true,
                variants = Variants(
                    bet = BetVariant(BetPenalty.EqualToBet),
                    passRotation = PassRotation.LeftRight(withNoPassRound = true),
                    exactScore = true,
                ),
            ),
            playerCount = 4,
            onEnabled = {},
            onVariants = {},
        )
    }

    @Test
    fun variantsDisabled() = capture("new_game_variants_off") {
        VariantsSection(choice = filled.variantChoice.copy(enabled = false), playerCount = 5, onEnabled = {
        }, onVariants = {})
    }
}
