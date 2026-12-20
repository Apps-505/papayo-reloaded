package com.leclaude.papayooreloaded.domain.stats

import com.leclaude.papayooreloaded.domain.fixtures.CAMILLE
import com.leclaude.papayooreloaded.domain.fixtures.FIVE_PLAYERS
import com.leclaude.papayooreloaded.domain.fixtures.FOUR_PLAYERS
import com.leclaude.papayooreloaded.domain.fixtures.JULIE
import com.leclaude.papayooreloaded.domain.fixtures.LEA
import com.leclaude.papayooreloaded.domain.fixtures.PAUL
import com.leclaude.papayooreloaded.domain.fixtures.SAM
import com.leclaude.papayooreloaded.domain.fixtures.round5
import com.leclaude.papayooreloaded.domain.model.BetPenalty
import com.leclaude.papayooreloaded.domain.model.BetVariant
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.rules.GameEngine
import com.leclaude.papayooreloaded.domain.rules.GameSetup
import com.leclaude.papayooreloaded.domain.rules.RoundRecord
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PlayerStatsTest {

    private val variants = Variants(grandSlam = true, bet = BetVariant(BetPenalty.Fixed()))
    private val setup = GameSetup(FIVE_PLAYERS, variants)

    private val original = listOf(
        RoundRecord(round5(0, 50, 50, 100, 50, papayooHolder = SAM, bets = mapOf(CAMILLE to 0)), target = 300),
        RoundRecord(round5(250, 0, 0, 0, 0, papayooHolder = CAMILLE), target = 300),
    )

    private val finishedGame = GameForStats(GameEngine.progress(setup, original, currentTarget = 300), finished = true)

    /** Copie de la partie terminée, cible relevée, avec une manche de plus. */
    private val duplicatedGame = GameForStats(
        GameEngine.progress(
            setup,
            original.map { it.copy(inherited = true) } +
                RoundRecord(round5(40, 50, 60, 50, 50, papayooHolder = SAM, bets = mapOf(CAMILLE to 10)), target = 500),
            currentTarget = 500,
        ),
        finished = false,
    )

    @Test
    fun `round statistics ignore rounds copied into a duplicated game`() {
        val stats = PlayerStats.of(CAMILLE, listOf(finishedGame, duplicatedGame))
        // Manches comptées : 0 (pari réussi), 0 (Grand Chelem), puis 40 + 20 (pari raté).
        assertEquals(listOf(0, 0, 60).average(), stats.roundScores!!.mean, 0.0)
        assertEquals(3, stats.roundScores!!.count)
        assertEquals(1, stats.roundsWithoutPoints)
        assertEquals(1, stats.papayooTaken)
        assertEquals(2, stats.betsPlaced)
        assertEquals(1, stats.betsWon)
        assertEquals(1, stats.grandSlams)
    }

    @Test
    fun `wins and places come from finished games only`() {
        val stats = PlayerStats.of(CAMILLE, listOf(finishedGame, duplicatedGame))
        assertEquals(2, stats.gamesPlayed)
        assertEquals(1, stats.gamesFinished)
        assertEquals(1, stats.wins)
        assertEquals(1.0, stats.averagePlace)
        assertEquals(0.0, stats.averageFinalScore)
    }

    @Test
    fun `a player outside every game has empty statistics`() {
        val fourPlayers = GameSetup(FOUR_PLAYERS, Variants.NONE)
        val input = RoundInput(mapOf(CAMILLE to 100, PAUL to 50, JULIE to 50, SAM to 50))
        val game = GameForStats(GameEngine.progress(fourPlayers, listOf(RoundRecord(input, 300)), 300), finished = true)
        val stats = PlayerStats.of(LEA, listOf(game))
        assertNull(stats.roundScores)
        assertEquals(0, stats.gamesPlayed)
        assertNull(stats.averagePlace)
        assertNull(stats.averageFinalScore)
    }
}
