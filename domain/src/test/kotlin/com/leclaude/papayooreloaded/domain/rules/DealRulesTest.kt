package com.leclaude.papayooreloaded.domain.rules

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DealRulesTest {

    @Test
    fun `cards to pass follow the official table`() {
        val expected = mapOf(3 to 5, 4 to 5, 5 to 4, 6 to 3, 7 to 3, 8 to 3)
        expected.forEach { (players, cards) -> assertEquals(cards, DealRules.cardsToPass(players), "$players joueurs") }
    }

    @Test
    fun `cards per player follow the official table`() {
        val expected = mapOf(3 to 20, 4 to 15, 5 to 12, 6 to 10, 7 to 8, 8 to 7)
        expected.forEach { (players, cards) ->
            assertEquals(cards, DealRules.cardsPerPlayer(players), "$players joueurs")
        }
    }

    @Test
    fun `suit ones are removed only from 7 players`() {
        assertFalse(DealRules.removesSuitOnes(6))
        assertTrue(DealRules.removesSuitOnes(7))
        assertTrue(DealRules.removesSuitOnes(8))
    }

    @Test
    fun `player count outside 3 to 8 is rejected`() {
        assertFalse(DealRules.isValidPlayerCount(2))
        assertFalse(DealRules.isValidPlayerCount(9))
        assertFailsWith<IllegalArgumentException> { DealRules.cardsToPass(2) }
        assertFailsWith<IllegalArgumentException> { DealRules.cardsPerPlayer(9) }
    }

    @Test
    fun `a round is worth 250 points`() {
        assertEquals(250, PapayooDeck.ROUND_TOTAL)
    }
}
