package com.leclaude.papayooreloaded.domain.rules

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DealRulesTest {

    @Test
    fun cards_to_pass_follow_the_official_table() {
        val expected = mapOf(3 to 5, 4 to 5, 5 to 4, 6 to 3, 7 to 3, 8 to 3)
        expected.forEach { (players, cards) -> assertEquals(cards, DealRules.cardsToPass(players), "$players joueurs") }
    }

    @Test
    fun cards_per_player_follow_the_official_table() {
        val expected = mapOf(3 to 20, 4 to 15, 5 to 12, 6 to 10, 7 to 8, 8 to 7)
        expected.forEach { (players, cards) ->
            assertEquals(cards, DealRules.cardsPerPlayer(players), "$players joueurs")
        }
    }

    @Test
    fun suit_ones_are_removed_only_from_7_players() {
        assertFalse(DealRules.removesSuitOnes(6))
        assertTrue(DealRules.removesSuitOnes(7))
        assertTrue(DealRules.removesSuitOnes(8))
    }

    @Test
    fun player_count_outside_3_to_8_is_rejected() {
        assertFalse(DealRules.isValidPlayerCount(2))
        assertFalse(DealRules.isValidPlayerCount(9))
        assertFailsWith<IllegalArgumentException> { DealRules.cardsToPass(2) }
        assertFailsWith<IllegalArgumentException> { DealRules.cardsPerPlayer(9) }
    }

    @Test
    fun a_round_is_worth_250_points() {
        assertEquals(250, PapayooDeck.ROUND_TOTAL)
    }
}
