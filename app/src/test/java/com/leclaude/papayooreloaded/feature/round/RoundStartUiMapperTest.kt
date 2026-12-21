package com.leclaude.papayooreloaded.feature.round

import com.leclaude.papayooreloaded.domain.model.PassRotation
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.round
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RoundStartUiMapperTest {

    @Test
    fun `second round of a progressive rotation passes two seats to the left`() {
        val game = SampleGames.game(listOf(round(20, 45, 60, 100, 25)))
        val ui = RoundStartUiMapper.map(game, SampleGames.players)
        assertEquals(2, ui.roundNumber)
        assertEquals("Sam", ui.dealer)
        assertEquals(PassDirection.LeftPlus(1), ui.direction)
        assertEquals(PassDirection.LeftPlus(2), ui.nextDirection)
        assertEquals(4, ui.cardsToPass)
        assertEquals("Julie", ui.passes.first().to.name)
        assertTrue(ui.betsEnabled)
    }

    @Test
    fun `the last round of the cycle has no pass`() {
        val game = SampleGames.game(List(4) { round(50, 50, 50, 50, 50) })
        val ui = RoundStartUiMapper.map(game, SampleGames.players)
        assertEquals(PassDirection.None, ui.direction)
        assertTrue(ui.passes.isEmpty())
        assertEquals(PassDirection.Left, ui.nextDirection)
    }

    @Test
    fun `left-right rotation names the right neighbour and the draft is shown`() {
        val base = SampleGames.game(listOf(round(50, 50, 50, 50, 50)))
        val game = base.copy(
            setup = base.setup.copy(variants = base.setup.variants.copy(passRotation = PassRotation.LeftRight())),
            draft = RoundDraft(papayooSuit = Suit.HEARTS, bets = mapOf(SampleGames.ids[0] to 15)),
        )
        val ui = RoundStartUiMapper.map(game, SampleGames.players)
        assertEquals(PassDirection.Right, ui.direction)
        assertEquals(Suit.HEARTS, ui.papayooSuit)
        assertEquals(mapOf(SampleGames.ids[0] to 15), ui.bets)
    }
}
