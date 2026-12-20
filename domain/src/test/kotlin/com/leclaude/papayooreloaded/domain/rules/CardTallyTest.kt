package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.fixtures.CAMILLE
import com.leclaude.papayooreloaded.domain.fixtures.FIVE_PLAYERS
import com.leclaude.papayooreloaded.domain.fixtures.JULIE
import com.leclaude.papayooreloaded.domain.fixtures.LEA
import com.leclaude.papayooreloaded.domain.fixtures.PAUL
import com.leclaude.papayooreloaded.domain.fixtures.SAM
import org.junit.Test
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
    fun `trick points add payoos and the papayoo`() {
        val points = complete.trickPoints(FIVE_PLAYERS)
        assertEquals(mapOf(CAMILLE to 15, PAUL to 58, JULIE to 0, SAM to 169, LEA to 8), points)
        assertEquals(PapayooDeck.ROUND_TOTAL, points.values.sum())
    }

    @Test
    fun `a complete tally has every payoo once and the papayoo`() {
        assertTrue(complete.isComplete)
        assertEquals(LEA, complete.payooOneHolder)
    }

    @Test
    fun `missing and duplicated payoos are reported`() {
        val tally = CardTally(payoos = mapOf(CAMILLE to setOf(1, 2), PAUL to setOf(2)), papayooHolder = null)
        assertEquals(setOf(2), tally.duplicatedPayoos)
        assertEquals((3..20).toSet(), tally.unassignedPayoos)
        assertFalse(tally.isComplete)
    }

    @Test
    fun `tally is incomplete until the papayoo holder is chosen`() {
        assertFalse(complete.copy(papayooHolder = null).isComplete)
        assertNull(CardTally(payoos = emptyMap(), papayooHolder = null).payooOneHolder)
    }

    @Test
    fun `payoo values are checked`() {
        assertFailsWith<IllegalArgumentException> {
            CardTally(payoos = mapOf(CAMILLE to setOf(21)), papayooHolder = null)
        }
    }
}
