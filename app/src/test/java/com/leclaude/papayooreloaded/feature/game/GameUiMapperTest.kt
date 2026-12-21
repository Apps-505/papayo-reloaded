package com.leclaude.papayooreloaded.feature.game

import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.rules.FinishState
import com.leclaude.papayooreloaded.domain.rules.GameSetup
import com.leclaude.papayooreloaded.domain.rules.RoundRecord
import com.leclaude.papayooreloaded.domain.rules.SetupChange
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
        assertEquals(listOf(0, 10, 22), ui.series[0].points)
        assertEquals(listOf(0, 25, 135), ui.series[4].points)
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

    @Test
    fun `changes show in the table and a player who left is out of the ranking`() {
        val ids = SampleGames.ids
        val change = SetupChange(
            beforeRound = 3,
            setup = GameSetup(ids.take(4), Variants.NONE, firstDealer = ids[0]),
            previousTarget = 350,
            target = 400,
        )
        val next = RoundInput(trickPoints = ids.take(4).zip(listOf(50, 50, 50, 100)).toMap())
        val game = SampleGames.game(records).let {
            it.copy(target = 400, changes = listOf(change), records = it.records + RoundRecord(next, 400))
        }
        val ui = GameUiMapper.map(game, SampleGames.players)
        assertEquals(
            listOf(
                ChangeItem.Target(350, 400),
                ChangeItem.Departure("Léa"),
                ChangeItem.Variants(emptyList()),
                ChangeItem.Dealer("Camille"),
            ),
            ui.changes.single().items,
        )
        assertEquals(4, ui.ranking.size)
        assertEquals(listOf(DepartedRow(ids[4], "Léa", 4, 135)), ui.departed)
        assertEquals(listOf(0, 25, 135, null), ui.series[4].points)
        assertEquals(listOf(50, 50, 50, 100, null), ui.rounds[2].results)
        assertEquals(null, ui.series[4].rounds[2])
    }
}
