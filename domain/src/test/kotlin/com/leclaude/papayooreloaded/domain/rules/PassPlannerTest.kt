package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.fixtures.CAMILLE
import com.leclaude.papayooreloaded.domain.fixtures.FIVE_PLAYERS
import com.leclaude.papayooreloaded.domain.fixtures.JULIE
import com.leclaude.papayooreloaded.domain.fixtures.LEA
import com.leclaude.papayooreloaded.domain.fixtures.PAUL
import com.leclaude.papayooreloaded.domain.fixtures.SAM
import com.leclaude.papayooreloaded.domain.model.PassRotation
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PassPlannerTest {

    @Test
    fun `without rotation everyone always passes left`() {
        (1..6).forEach { round -> assertEquals(1, PassPlanner.seatOffset(round, 5, null)) }
    }

    @Test
    fun `left-right alternates and never skips`() {
        val offsets = (1..4).map { PassPlanner.seatOffset(it, 5, PassRotation.LeftRight()) }
        assertEquals(listOf(1, 4, 1, 4), offsets)
    }

    @Test
    fun `left-right can end its cycle with a round without pass`() {
        val offsets = (1..4).map { PassPlanner.seatOffset(it, 5, PassRotation.LeftRight(withNoPassRound = true)) }
        assertEquals(listOf(1, 4, null, 1), offsets)
    }

    @Test
    fun `progressive rotation ends its cycle with a round without pass`() {
        val offsets = (1..6).map { PassPlanner.seatOffset(it, 5, PassRotation.Progressive) }
        assertEquals(listOf(1, 2, 3, 4, null, 1), offsets)
    }

    @Test
    fun `progressive rotation with 3 players`() {
        val offsets = (1..4).map { PassPlanner.seatOffset(it, 3, PassRotation.Progressive) }
        assertEquals(listOf(1, 2, null, 1), offsets)
    }

    @Test
    fun `passes go to the player two seats to the left in round 2 of progressive rotation`() {
        val passes = PassPlanner.passes(2, FIVE_PLAYERS, PassRotation.Progressive)
        assertEquals(
            listOf(
                Pass(CAMILLE, JULIE),
                Pass(PAUL, SAM),
                Pass(JULIE, LEA),
                Pass(SAM, CAMILLE),
                Pass(LEA, PAUL),
            ),
            passes,
        )
    }

    @Test
    fun `right pass goes to the previous player`() {
        val passes = PassPlanner.passes(2, FIVE_PLAYERS, PassRotation.LeftRight())
        assertEquals(Pass(CAMILLE, LEA), passes.first())
    }

    @Test
    fun `no passes on a round without pass`() {
        assertTrue(PassPlanner.passes(5, FIVE_PLAYERS, PassRotation.Progressive).isEmpty())
        assertNull(PassPlanner.seatOffset(5, 5, PassRotation.Progressive))
    }

    @Test
    fun `invalid inputs are rejected`() {
        assertFailsWith<IllegalArgumentException> { PassPlanner.seatOffset(0, 5, null) }
        assertFailsWith<IllegalArgumentException> { PassPlanner.seatOffset(1, 2, null) }
        assertFailsWith<IllegalArgumentException> { PassPlanner.passes(1, listOf(CAMILLE, CAMILLE, PAUL), null) }
    }
}
