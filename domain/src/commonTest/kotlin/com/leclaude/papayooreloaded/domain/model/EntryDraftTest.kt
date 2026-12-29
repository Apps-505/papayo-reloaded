package com.leclaude.papayooreloaded.domain.model

import com.leclaude.papayooreloaded.domain.fixtures.CAMILLE
import com.leclaude.papayooreloaded.domain.fixtures.FIVE_PLAYERS
import com.leclaude.papayooreloaded.domain.fixtures.JULIE
import com.leclaude.papayooreloaded.domain.fixtures.LEA
import com.leclaude.papayooreloaded.domain.fixtures.PAUL
import com.leclaude.papayooreloaded.domain.fixtures.SAM
import com.leclaude.papayooreloaded.domain.rules.GameSetup
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EntryDraftTest {

    @Test
    fun the_mode_the_displayed_player_and_unticked_cards_are_not_an_entry() {
        assertTrue(EntryDraft(detailed = true, detailPlayer = CAMILLE, payoos = mapOf(PAUL to emptySet())).isEmpty)
    }

    @Test
    fun each_typed_value_alone_starts_the_entry() {
        val started = listOf(
            EntryDraft(trickPoints = mapOf(CAMILLE to 0)),
            EntryDraft(payoos = mapOf(CAMILLE to setOf(3))),
            EntryDraft(papayooHolder = CAMILLE),
            EntryDraft(payooOneHolder = CAMILLE),
            EntryDraft(detailPapayooHolder = CAMILLE),
        )
        started.forEach { assertFalse(it.isEmpty, "$it") }
    }

    @Test
    fun every_player_of_the_entry_is_listed() {
        val entry = EntryDraft(
            trickPoints = mapOf(CAMILLE to 10),
            payoos = mapOf(PAUL to setOf(3)),
            papayooHolder = JULIE,
            payooOneHolder = SAM,
            detailPapayooHolder = LEA,
        )
        assertEquals(FIVE_PLAYERS.toSet(), entry.players)
        assertEquals(setOf(SAM), EntryDraft(detailPlayer = SAM).players)
    }

    @Test
    fun a_round_is_started_by_its_beginning_or_its_end() {
        val setup = GameSetup(FIVE_PLAYERS, Variants.NONE, firstDealer = CAMILLE)
        val game = SavedGame(id = 1, createdAt = 0, setup, records = emptyList(), target = 250, finish = null)
        assertFalse(game.isRoundStarted)
        assertTrue(game.copy(draft = RoundDraft(papayooSuit = Suit.entries.first())).isRoundStarted)
        assertTrue(game.copy(entry = EntryDraft(papayooHolder = PAUL)).isRoundStarted)
    }
}
