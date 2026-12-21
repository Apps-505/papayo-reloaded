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
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DealerTest {

    @Test
    fun `by default the first seated player deals and it turns clockwise`() {
        val setup = GameSetup(FIVE_PLAYERS, Variants.NONE)
        assertEquals(listOf(CAMILLE, PAUL, JULIE, SAM, LEA, CAMILLE), (1..6).map(setup::dealer))
    }

    @Test
    fun `the chosen first dealer can turn counterclockwise`() {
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
    fun `the first dealer must play and rounds start at 1`() {
        assertFailsWith<IllegalArgumentException> { GameSetup(FIVE_PLAYERS, Variants.NONE, firstDealer = PlayerId(99)) }
        assertFailsWith<IllegalArgumentException> { GameSetup(FIVE_PLAYERS, Variants.NONE).dealer(0) }
    }

    @Test
    fun `a draft is empty until something is entered`() {
        assertTrue(RoundDraft.EMPTY.isEmpty)
        assertFalse(RoundDraft(papayooSuit = Suit.CLUBS).isEmpty)
        assertFalse(RoundDraft(bets = mapOf(SAM to 10)).isEmpty)
    }
}
