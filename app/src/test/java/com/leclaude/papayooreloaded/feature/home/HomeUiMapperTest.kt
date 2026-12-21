package com.leclaude.papayooreloaded.feature.home

import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.rules.FinishState
import com.leclaude.papayooreloaded.domain.rules.GameSetup
import com.leclaude.papayooreloaded.domain.rules.RoundRecord
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HomeUiMapperTest {

    private val camille = Player(PlayerId(1), "Camille")
    private val paul = Player(PlayerId(2), "Paul")
    private val julie = Player(PlayerId(3), "Julie")
    private val players = listOf(camille, paul, julie)
    private val setup = GameSetup(players.map { it.id }, Variants(grandSlam = true))

    private fun round(a: Int, b: Int, c: Int, target: Int) =
        RoundRecord(RoundInput(mapOf(camille.id to a, paul.id to b, julie.id to c)), target)

    private fun game(id: Long, records: List<RoundRecord>, target: Int, finishedAt: Long?) = SavedGame(
        id = id,
        createdAt = id,
        setup = setup,
        records = records,
        target = target,
        finish = finishedAt?.let { FinishState(at = it, manual = false) },
    )

    @Test
    fun `the unfinished game is shown with its ranking`() {
        val current = game(1, listOf(round(50, 150, 50, 300)), target = 300, finishedAt = null)
        val state = HomeUiMapper.map(listOf(current), players)
        val shown = state.currentGame!!
        assertEquals(1, shown.roundsPlayed)
        assertEquals(listOf("Camille", "Julie", "Paul"), shown.ranking.map { it.name })
        assertEquals(listOf(1, 1, 3), shown.ranking.map { it.place })
        assertEquals(0.5f, shown.ranking.last().progress)
        assertEquals(listOf(0, 2, 1), shown.ranking.map { it.colorIndex })
        assertTrue(state.recentGames.isEmpty())
    }

    @Test
    fun `recent games are the last finished ones with their winners`() {
        val games = (1L..4L).map { id ->
            game(id, listOf(round(0, 0, 250, 200)), target = 200, finishedAt = 100 + id)
        } + game(9, listOf(round(50, 50, 150, 300)), target = 300, finishedAt = 50)
        val state = HomeUiMapper.map(games, players)
        assertNull(state.currentGame)
        assertEquals(listOf(4L, 3L, 2L), state.recentGames.map { it.gameId })
        val last = state.recentGames.first()
        assertEquals(listOf("Julie"), last.winners)
        assertTrue(last.grandSlam)
        assertEquals(false, last.finishedEarly)
    }

    @Test
    fun `a game stopped before the target is flagged and ties list every winner`() {
        val early = game(5, listOf(round(50, 50, 150, 300)), target = 300, finishedAt = 10)
        val shown = HomeUiMapper.map(listOf(early), players).recentGames.single()
        assertTrue(shown.finishedEarly)
        assertEquals(listOf("Camille", "Paul"), shown.winners)
    }

    @Test
    fun `the current game is the unfinished game used last`() {
        val older = game(1, emptyList(), target = 300, finishedAt = null).copy(lastActivityAt = 50)
        val newer = game(2, emptyList(), target = 300, finishedAt = null).copy(lastActivityAt = 10)
        assertEquals(1L, HomeUiMapper.map(listOf(newer, older), players).currentGame?.gameId)
    }
}
