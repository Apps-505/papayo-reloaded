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
import kotlin.test.Test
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
    fun round_statistics_ignore_rounds_copied_into_a_duplicated_game() {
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
    fun wins_and_places_come_from_finished_games_only() {
        val stats = PlayerStats.of(CAMILLE, listOf(finishedGame, duplicatedGame))
        assertEquals(2, stats.gamesPlayed)
        assertEquals(1, stats.gamesFinished)
        assertEquals(1, stats.wins)
        assertEquals(1.0, stats.averagePlace)
        assertEquals(0.0, stats.averageFinalScore)
    }

    @Test
    fun a_player_outside_every_game_has_empty_statistics() {
        val fourPlayers = GameSetup(FOUR_PLAYERS, Variants.NONE)
        val input = RoundInput(mapOf(CAMILLE to 100, PAUL to 50, JULIE to 50, SAM to 50))
        val game = GameForStats(GameEngine.progress(fourPlayers, listOf(RoundRecord(input, 300)), 300), finished = true)
        val stats = PlayerStats.of(LEA, listOf(game))
        assertNull(stats.roundScores)
        assertEquals(0, stats.gamesPlayed)
        assertNull(stats.averagePlace)
        assertNull(stats.averageFinalScore)
    }

    @Test
    fun papayoo_share_counts_only_rounds_where_the_holder_was_entered() {
        val stats = PlayerStats.of(CAMILLE, listOf(finishedGame, duplicatedGame))
        assertEquals(1, stats.papayooTaken)
        assertEquals(3, stats.papayooKnownRounds)
    }

    @Test
    fun best_and_worst_rounds_keep_the_date_of_their_game_distribution_counts_each_bin() {
        val stats = PlayerStats.of(
            CAMILLE,
            listOf(finishedGame.copy(playedAt = 100), duplicatedGame.copy(playedAt = 200)),
        )
        assertEquals(RoundHighlight(0, 100), stats.bestRound)
        assertEquals(RoundHighlight(60, 200), stats.worstRound)
        assertEquals(listOf(2, 0, 0, 1, 0, 0, 0), stats.distribution)
    }

    @Test
    fun statistics_of_a_single_game_can_include_its_copied_rounds() {
        val stats = PlayerStats.of(CAMILLE, listOf(duplicatedGame), includeInherited = true)
        assertEquals(3, stats.roundScores!!.count)
    }

    @Test
    fun recent_places_follow_the_order_of_the_games() {
        val lost = GameForStats(
            GameEngine.progress(
                setup,
                listOf(RoundRecord(round5(100, 50, 50, 50, 0), target = 100)),
                currentTarget = 100,
            ),
            finished = true,
            playedAt = 100,
        )
        val stats = PlayerStats.of(CAMILLE, listOf(finishedGame.copy(playedAt = 200), lost))
        assertEquals(listOf(5, 1), stats.recentPlaces)
    }
}
