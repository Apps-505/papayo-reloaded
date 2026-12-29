package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.fixtures.CAMILLE
import com.leclaude.papayooreloaded.domain.fixtures.FIVE_PLAYERS
import com.leclaude.papayooreloaded.domain.fixtures.JULIE
import com.leclaude.papayooreloaded.domain.fixtures.LEA
import com.leclaude.papayooreloaded.domain.fixtures.PAUL
import com.leclaude.papayooreloaded.domain.fixtures.SAM
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CardTallyTest {

    private val complete = CardTally(
        payoos = mapOf(
            CAMILLE to setOf(15),
            PAUL to setOf(4, 6, 8, 10, 13, 17),
            JULIE to setOf(),
            SAM to setOf(2, 3, 5, 9, 11, 12, 14, 16, 18, 19, 20),
            LEA to setOf(1, 7),
        ),
        papayooHolder = SAM,
    )

    @Test
    fun trick_points_add_payoos_and_the_papayoo() {
        val points = complete.trickPoints(FIVE_PLAYERS)
        assertEquals(mapOf(CAMILLE to 15, PAUL to 58, JULIE to 0, SAM to 169, LEA to 8), points)
        assertEquals(PapayooDeck.ROUND_TOTAL, points.values.sum())
    }

    @Test
    fun a_complete_tally_has_every_payoo_once_and_the_papayoo() {
        assertTrue(complete.isComplete)
        assertEquals(LEA, complete.payooOneHolder)
    }

    @Test
    fun missing_and_duplicated_payoos_are_reported() {
        val tally = CardTally(payoos = mapOf(CAMILLE to setOf(1, 2), PAUL to setOf(2)), papayooHolder = null)
        assertEquals(setOf(2), tally.duplicatedPayoos)
        assertEquals((3..20).toSet(), tally.unassignedPayoos)
        assertFalse(tally.isComplete)
    }

    @Test
    fun tally_is_incomplete_until_the_papayoo_holder_is_chosen() {
        assertFalse(complete.copy(papayooHolder = null).isComplete)
        assertNull(CardTally(payoos = emptyMap(), papayooHolder = null).payooOneHolder)
    }

    @Test
    fun a_payoo_counted_twice_makes_the_tally_incomplete() {
        val twice = complete.copy(payoos = complete.payoos + (JULIE to setOf(1)))
        assertEquals(emptySet(), twice.unassignedPayoos)
        assertFalse(twice.isComplete)
    }

    @Test
    fun payoo_values_are_checked() {
        listOf(0, 21).forEach { payoo ->
            assertFailsWith<IllegalArgumentException> {
                CardTally(payoos = mapOf(CAMILLE to setOf(payoo)), papayooHolder = null)
            }
        }
    }
}
