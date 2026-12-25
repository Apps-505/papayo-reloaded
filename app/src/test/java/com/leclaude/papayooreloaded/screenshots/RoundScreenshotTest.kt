package com.leclaude.papayooreloaded.screenshots

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.feature.round.EntryMode
import com.leclaude.papayooreloaded.feature.round.RoundEntryActions
import com.leclaude.papayooreloaded.feature.round.RoundEntryForm
import com.leclaude.papayooreloaded.feature.round.RoundEntryLogic
import com.leclaude.papayooreloaded.feature.round.RoundEntryScreen
import com.leclaude.papayooreloaded.feature.round.RoundEntryUi
import com.leclaude.papayooreloaded.feature.round.RoundEntryUiState
import com.leclaude.papayooreloaded.feature.round.RoundStartActions
import com.leclaude.papayooreloaded.feature.round.RoundStartScreen
import com.leclaude.papayooreloaded.feature.round.RoundStartUiMapper
import com.leclaude.papayooreloaded.feature.round.RoundStartUiState
import com.leclaude.papayooreloaded.feature.round.SeatUi
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.ids
import com.leclaude.papayooreloaded.testing.SampleGames.round
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class RoundScreenshotTest : ScreenshotTest() {

    private val bets = mapOf(ids[0] to 15, ids[2] to 0, ids[4] to 8)
    private val seats = SampleGames.players.mapIndexed { index, player -> SeatUi(player.id, player.name, index) }

    private fun entry(form: RoundEntryForm) = RoundEntryUi(
        roundNumber = 2,
        editing = false,
        seats = seats,
        variants = SampleGames.variants,
        papayooSuit = Suit.HEARTS,
        form = form,
        evaluation = RoundEntryLogic.evaluate(form, ids, SampleGames.variants, Suit.HEARTS, bets),
    )

    @Test
    fun roundStart() = capture("round_start") {
        val game = SampleGames.game(listOf(round(50, 50, 50, 50, 50)))
            .copy(draft = RoundDraft(papayooSuit = Suit.HEARTS, bets = bets))
        RoundStartScreen(
            RoundStartUiState(loading = false, round = RoundStartUiMapper.map(game, SampleGames.players)),
            RoundStartActions(),
        )
    }

    @Test
    fun totalEntryValid() = capture("round_entry_total") {
        val form = RoundEntryForm(
            totals = ids.zip(listOf("15", "52", "6", "169", "8")).toMap(),
            papayooHolder = ids[3],
            payooOneHolder = ids[4],
        )
        RoundEntryScreen(RoundEntryUiState(loading = false, entry = entry(form)), RoundEntryActions())
    }

    @Test
    fun totalEntryIncomplete() = capture("round_entry_incomplete") {
        val form = RoundEntryForm(totals = ids.take(3).zip(listOf("15", "52", "6")).toMap())
        RoundEntryScreen(RoundEntryUiState(loading = false, entry = entry(form)), RoundEntryActions())
    }

    @Test
    fun totalEntrySuggestion() = capture("round_entry_suggestion") {
        // La proposition apparaît en cours de saisie, comme sur un téléphone, et non dès l'ouverture de l'écran.
        var form by remember { mutableStateOf(RoundEntryForm()) }
        LaunchedEffect(Unit) {
            form = RoundEntryForm(totals = ids.take(4).zip(listOf("15", "52", "6", "169")).toMap())
        }
        RoundEntryScreen(RoundEntryUiState(loading = false, entry = entry(form)), RoundEntryActions())
    }

    @Test
    @Config(qualifiers = "fr-w411dp-h891dp-xxhdpi")
    fun totalEntryExcess() = capture("round_entry_excess_fr_dark", darkTheme = true) {
        val form = RoundEntryForm(totals = ids.take(4).zip(listOf("15", "52", "26", "169")).toMap())
        RoundEntryScreen(RoundEntryUiState(loading = false, entry = entry(form)), RoundEntryActions())
    }

    @Test
    fun detailEntry() = capture("round_entry_detail") {
        val form = RoundEntryForm(
            mode = EntryMode.DETAIL,
            payoos = mapOf(
                ids[0] to setOf(15),
                ids[3] to setOf(2, 3, 5, 9, 11, 12, 14, 16, 18, 19, 20),
                ids[4] to setOf(1, 7),
            ),
            detailPapayooHolder = ids[3],
            detailPlayer = ids[3],
        )
        RoundEntryScreen(RoundEntryUiState(loading = false, entry = entry(form)), RoundEntryActions())
    }

    @Test
    fun correctionWithBets() = capture("round_entry_correction") {
        val form = RoundEntryForm(
            totals = ids.zip(listOf("15", "52", "6", "169", "8")).toMap(),
            papayooHolder = ids[3],
            payooOneHolder = ids[4],
            bets = mapOf(ids[0] to "15", ids[2] to "10"),
        )
        RoundEntryScreen(
            RoundEntryUiState(loading = false, entry = entry(form).copy(editing = true)),
            RoundEntryActions(),
        )
    }
}
