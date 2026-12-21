package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.fixtures.CAMILLE
import com.leclaude.papayooreloaded.domain.fixtures.FIVE_PLAYERS
import com.leclaude.papayooreloaded.domain.fixtures.JULIE
import com.leclaude.papayooreloaded.domain.fixtures.LEA
import com.leclaude.papayooreloaded.domain.fixtures.PAUL
import com.leclaude.papayooreloaded.domain.fixtures.SAM
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.model.Variants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DealerTest {

    @Test
    fun by_default_the_first_seated_player_deals_and_it_turns_clockwise() {
        val setup = GameSetup(FIVE_PLAYERS, Variants.NONE)
        assertEquals(listOf(CAMILLE, PAUL, JULIE, SAM, LEA, CAMILLE), (1..6).map(setup::dealer))
    }

    @Test
    fun the_chosen_first_dealer_can_turn_counterclockwise() {
        val setup =
            GameSetup(
                FIVE_PLAYERS,
                Variants.NONE,
                firstDealer = JULIE,
                dealerRotation = DealerRotation.COUNTERCLOCKWISE,
            )
        assertEquals(listOf(JULIE, PAUL, CAMILLE, LEA, SAM, JULIE), (1..6).map(setup::dealer))
    }

    @Test
    fun the_first_dealer_must_play_and_rounds_start_at_1() {
        assertFailsWith<IllegalArgumentException> { GameSetup(FIVE_PLAYERS, Variants.NONE, firstDealer = PlayerId(99)) }
        assertFailsWith<IllegalArgumentException> { GameSetup(FIVE_PLAYERS, Variants.NONE).dealer(0) }
    }

    @Test
    fun a_draft_is_empty_until_something_is_entered() {
        assertTrue(RoundDraft.EMPTY.isEmpty)
        assertFalse(RoundDraft(papayooSuit = Suit.CLUBS).isEmpty)
        assertFalse(RoundDraft(bets = mapOf(SAM to 10)).isEmpty)
    }
}
