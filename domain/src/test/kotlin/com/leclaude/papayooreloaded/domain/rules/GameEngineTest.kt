package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.fixtures.CAMILLE
import com.leclaude.papayooreloaded.domain.fixtures.FIVE_PLAYERS
import com.leclaude.papayooreloaded.domain.fixtures.JULIE
import com.leclaude.papayooreloaded.domain.fixtures.LEA
import com.leclaude.papayooreloaded.domain.fixtures.PAUL
import com.leclaude.papayooreloaded.domain.fixtures.SAM
import com.leclaude.papayooreloaded.domain.fixtures.round5
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.model.Variants
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameEngineTest {

    private val baseSetup = GameSetup(FIVE_PLAYERS, Variants.NONE)
    private val exactSetup = GameSetup(FIVE_PLAYERS, Variants(exactScore = true))

    @Test
    fun `totals accumulate round after round`() {
        val records = listOf(
            RoundRecord(round5(20, 45, 60, 100, 25).copy(papayooSuit = Suit.HEARTS), target = 350),
            RoundRecord(round5(12, 30, 48, 40, 120), target = 350),
        )
        val progress = GameEngine.progress(baseSetup, records, currentTarget = 350)
        assertEquals(mapOf(CAMILLE to 32, PAUL to 75, JULIE to 108, SAM to 140, LEA to 145), progress.totals)
        assertEquals(
            mapOf(CAMILLE to 20, PAUL to 45, JULIE to 60, SAM to 100, LEA to 25),
            progress.rounds[0].totalsAfter,
        )
        assertEquals(listOf(1, 2), progress.rounds.map { it.number })
        assertEquals(3, progress.nextRoundNumber)
        assertEquals(318, progress.remainingBeforeTarget(CAMILLE))
        assertFalse(progress.isTargetReached)
    }

    @Test
    fun `game ends when a player reaches the target and the lowest score wins`() {
        val records = listOf(RoundRecord(round5(10, 20, 30, 150, 40), target = 150))
        val progress = GameEngine.progress(baseSetup, records, currentTarget = 150)
        assertTrue(progress.isTargetReached)
        assertEquals(setOf(CAMILLE), progress.winners)
    }

    @Test
    fun `exact score halves the total, rounded down, and the game goes on`() {
        val records = listOf(RoundRecord(round5(101, 20, 30, 50, 49), target = 101))
        val progress = GameEngine.progress(exactSetup, records, currentTarget = 101)
        assertEquals(50, progress.totals.getValue(CAMILLE))
        assertEquals(setOf(CAMILLE), progress.rounds.single().halved)
        assertFalse(progress.isTargetReached)
    }

    @Test
    fun `without the exact score variant hitting the target ends the game`() {
        val records = listOf(RoundRecord(round5(100, 20, 30, 50, 50), target = 100))
        val progress = GameEngine.progress(baseSetup, records, currentTarget = 100)
        assertEquals(100, progress.totals.getValue(CAMILLE))
        assertTrue(progress.isTargetReached)
    }

    @Test
    fun `raising the target to resume a game keeps past halvings`() {
        val records = listOf(
            RoundRecord(round5(100, 20, 30, 50, 50), target = 100),
            RoundRecord(round5(50, 50, 50, 50, 50), target = 200),
        )
        val progress = GameEngine.progress(exactSetup, records, currentTarget = 200)
        assertEquals(100, progress.totals.getValue(CAMILLE))
        assertFalse(progress.isTargetReached)
    }

    @Test
    fun `inherited rounds count in the scores of a duplicated game`() {
        val records = listOf(RoundRecord(round5(20, 45, 60, 100, 25), target = 350, inherited = true))
        val progress = GameEngine.progress(baseSetup, records, currentTarget = 350)
        assertEquals(20, progress.totals.getValue(CAMILLE))
    }

    @Test
    fun `invalid setups and targets are rejected`() {
        assertFailsWith<IllegalArgumentException> { GameSetup(listOf(CAMILLE, PAUL), Variants.NONE) }
        assertFailsWith<IllegalArgumentException> { GameSetup(listOf(CAMILLE, PAUL, PAUL), Variants.NONE) }
        assertFailsWith<IllegalArgumentException> { GameEngine.progress(baseSetup, emptyList(), currentTarget = 0) }
    }
}
