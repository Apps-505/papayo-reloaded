package com.leclaude.papayooreloaded.feature.game

import com.leclaude.papayooreloaded.domain.rules.FinishState
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.round
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameUiMapperTest {

    private val records = listOf(round(20, 45, 60, 100, 25), round(12, 30, 48, 40, 120, payooOne = 4))

    @Test
    fun `series are cumulative in seating order`() {
        val ui = GameUiMapper.map(SampleGames.game(records), SampleGames.players)
        assertEquals(listOf("Camille", "Paul", "Julie", "Sam", "Léa"), ui.players)
        // Camille a le Payoo 1 à la première manche : 20 − 10.
        assertEquals(listOf(10, 22), ui.series[0].cumulative)
        assertEquals(listOf(25, 135), ui.series[4].cumulative)
        assertEquals(listOf(25, 110), ui.series[4].rounds)
        assertEquals(listOf(12, 30, 48, 40, 110), ui.rounds[1].results)
    }

    @Test
    fun `ranking shows last round and remaining points`() {
        val ui = GameUiMapper.map(SampleGames.game(records), SampleGames.players)
        val first = ui.ranking.first()
        assertEquals("Camille", first.name)
        assertEquals(22, first.total)
        assertEquals(12, first.lastRound)
        assertEquals(328, first.remaining)
        assertFalse(ui.finished)
    }

    @Test
    fun `next round and dealer follow the game`() {
        val ui = GameUiMapper.map(SampleGames.game(records), SampleGames.players)
        assertEquals(3, ui.nextRound)
        assertEquals("Léa", ui.nextDealer)
    }

    @Test
    fun `a finished game shows its winners`() {
        val game = SampleGames.game(records).copy(finish = FinishState(at = 1, manual = true))
        val ui = GameUiMapper.map(game, SampleGames.players)
        assertTrue(ui.finished)
        assertEquals(listOf("Camille"), ui.winners)
    }
}
