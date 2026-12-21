package com.leclaude.papayooreloaded.feature.stats

import com.leclaude.papayooreloaded.domain.rules.FinishState
import com.leclaude.papayooreloaded.feature.players.PlayersUiMapper
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.ids
import com.leclaude.papayooreloaded.testing.SampleGames.round
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StatsMappersTest {

    /** Partie terminée : Camille gagne (0 avec le bonus du Payoo 1), Sam perd (210). */
    private val finished = SampleGames.game(listOf(round(10, 10, 10, 210, 10)), target = 200, id = 1)
        .copy(createdAt = 1_000, finish = FinishState(at = 1_100, manual = false))

    /** Partie en cours, copie de la précédente avec une manche de plus. */
    private val current = SampleGames.game(
        listOf(round(10, 10, 10, 210, 10), round(50, 50, 50, 50, 50)),
        target = 500,
        id = 2,
    )
        .let { game ->
            game.copy(createdAt = 2_000, records = listOf(game.records[0].copy(inherited = true), game.records[1]))
        }

    @Test
    fun `players are listed by games played, then by name`() {
        val state = PlayersUiMapper.map(listOf(finished), SampleGames.players)
        assertEquals(listOf("Camille", "Julie", "Léa", "Paul", "Sam"), state.players.map { it.name })
        assertEquals(1, state.players.first().wins)
        assertEquals(0, state.players.first { it.name == "Sam" }.wins)
    }

    @Test
    fun `without a game in progress the current game tab is disabled`() {
        val ui =
            assertNotNull(
                PlayerStatsUiMapper.map(ids[0], StatsScope.CURRENT_GAME, listOf(finished), SampleGames.players).player,
            )
        assertFalse(ui.currentGameAvailable)
        assertEquals(StatsScope.ALL_GAMES, ui.scope)
        assertNull(ui.standing)
        assertEquals(1, ui.stats.wins)
    }

    @Test
    fun `current game statistics include its copied rounds and give the standing`() {
        val games = listOf(current, finished)
        val ui =
            assertNotNull(PlayerStatsUiMapper.map(ids[3], StatsScope.CURRENT_GAME, games, SampleGames.players).player)
        assertTrue(ui.currentGameAvailable)
        assertEquals(2, ui.stats.roundScores!!.count)
        assertEquals(CurrentStanding(place = 5, playerCount = 5, total = 260), ui.standing)

        val all =
            assertNotNull(PlayerStatsUiMapper.map(ids[3], StatsScope.ALL_GAMES, games, SampleGames.players).player)
        // La manche copiée ne compte qu'une fois sur toutes les parties.
        assertEquals(2, all.stats.roundScores!!.count)
        assertEquals(2, all.stats.gamesPlayed)
        assertEquals(listOf(5), all.stats.recentPlaces)
    }

    @Test
    fun `an unknown player gives no sheet`() {
        assertNull(PlayerStatsUiMapper.map(ids[0], StatsScope.ALL_GAMES, emptyList(), emptyList()).player)
    }
}
