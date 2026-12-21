package com.leclaude.papayooreloaded.feature.editgame

import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.model.VariantChoice
import com.leclaude.papayooreloaded.domain.rules.EditError
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.round
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EditGameLogicTest {

    private val max = Player(PlayerId(6), "Max")
    private val players = SampleGames.players + max
    private val ids = SampleGames.ids

    /** Camille 35, Paul 45, Julie 60, Sam 75, Léa 25 : moyenne 48. */
    private val game = SampleGames.game(listOf(round(45, 45, 60, 75, 25, payooOne = 0)))

    @Test
    fun `the form starts from the game as it is and saving it unchanged changes nothing`() {
        val form = EditGameLogic.initialForm(game)
        assertEquals(ids, form.seated)
        assertEquals("350", form.target)
        val ui = EditGameLogic.map(form, game, players)
        assertEquals(2, ui.nextRound)
        assertEquals(listOf(max), ui.available)
        assertTrue(ui.canSave)
        assertFalse(ui.roundStarted)
        assertEquals(EditGameLogic.toEdit(form, game)?.players, ids)
    }

    @Test
    fun `an arriving player gets the average by default and the minimum target follows`() {
        val form = EditGameLogic.initialForm(game).let { it.copy(seated = it.seated + max.id) }
        val ui = EditGameLogic.map(form, game, players)
        val seat = ui.seats.last()
        assertTrue(seat.arriving)
        assertEquals("48", seat.arrivalText)
        assertEquals(mapOf(max.id to 48), assertNotNull(EditGameLogic.toEdit(form, game)).arrivals)
        val high = form.copy(arrivals = mapOf(max.id to "400"))
        assertEquals(401, EditGameLogic.map(high, game, players).minimumTarget)
        assertEquals(listOf(EditError.TargetTooLow(401)), EditGameLogic.map(high, game, players).errors)
    }

    @Test
    fun `removing the dealer asks for a new one and a started round is erased unless only variants or target change`() {
        val started = game.copy(draft = RoundDraft(Suit.SPADES))
        val form = EditGameLogic.initialForm(started)
        val withoutDealer = form.copy(seated = form.seated - form.dealer!!, dealer = null)
        assertNull(EditGameLogic.toEdit(withoutDealer, started))
        assertTrue(EditError.DealerAbsent in EditGameLogic.map(withoutDealer, started, players).errors)

        val variants = form.copy(variantChoice = VariantChoice(enabled = false, variants = form.variantChoice.variants))
        assertFalse(EditGameLogic.map(variants, started, players).erasesDraft)
        assertFalse(EditGameLogic.map(form.copy(target = "500"), started, players).erasesDraft)
        val reordered = form.copy(seated = form.seated.reversed())
        assertTrue(EditGameLogic.map(reordered, started, players).erasesDraft)
    }
}
