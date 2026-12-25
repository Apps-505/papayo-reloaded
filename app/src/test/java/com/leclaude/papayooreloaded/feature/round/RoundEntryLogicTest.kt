package com.leclaude.papayooreloaded.feature.round

import com.leclaude.papayooreloaded.domain.rules.RoundError
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.ids
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class RoundEntryLogicTest {

    private val variants = SampleGames.variants

    private fun totals(vararg points: Int) = ids.zip(points.map(Int::toString)).toMap()

    @Test
    fun `total mode needs every total`() {
        val form = RoundEntryForm(totals = totals(15, 52, 6, 169).toMap())
        val evaluation = RoundEntryLogic.evaluate(form, ids, variants, null, emptyMap())
        assertNull(evaluation.input)
        assertEquals(8, evaluation.remaining)
        assertEquals(mapOf(ids[4] to 8), evaluation.suggestions)
    }

    @Test
    fun `total mode scores the round with bets and payoo one`() {
        val form = RoundEntryForm(totals = totals(15, 52, 6, 169, 8), payooOneHolder = ids[4], papayooHolder = ids[3])
        val bets = mapOf(ids[0] to 15, ids[2] to 0, ids[4] to 8)
        val evaluation = RoundEntryLogic.evaluate(form, ids, variants, null, bets)
        val score = assertNotNull(evaluation.score)
        assertEquals(listOf(0, 52, 26, 169, -10), ids.map { score.totalOf(it) })
    }

    @Test
    fun `missing payoo one holder is reported`() {
        val form = RoundEntryForm(totals = totals(50, 50, 50, 50, 50))
        val evaluation = RoundEntryLogic.evaluate(form, ids, variants, null, emptyMap())
        assertEquals(listOf<RoundError>(RoundError.PayooOneHolderMissing), evaluation.errors)
        assertNull(evaluation.score)
    }

    @Test
    fun `detail mode counts ticked payoos and the papayoo`() {
        var form = RoundEntryForm(mode = EntryMode.DETAIL)
        val owners = mapOf(
            0 to listOf(15),
            1 to listOf(4, 6, 8, 10, 13, 17),
            3 to listOf(2, 3, 5, 9, 11, 12, 14, 16, 18, 19, 20),
            4 to listOf(1, 7),
        )
        owners.forEach { (seat, cards) -> cards.forEach { form = RoundEntryLogic.togglePayoo(form, ids[seat], it) } }
        val incomplete = RoundEntryLogic.evaluate(form, ids, variants, null, emptyMap())
        assertNull(incomplete.input)
        assertEquals(40, incomplete.remaining)
        assertEquals(emptyMap(), incomplete.suggestions)
        form = form.copy(detailPapayooHolder = ids[3])
        val evaluation = RoundEntryLogic.evaluate(form, ids, variants, null, emptyMap())
        val input = assertNotNull(evaluation.input)
        assertEquals(listOf(15, 58, 0, 169, 8), ids.map { input.trickPoints.getValue(it) })
        assertEquals(ids[4], input.payooOneHolder)
        assertEquals(ids[3], input.papayooHolder)
    }

    @Test
    fun `a payoo taken by another player cannot be ticked`() {
        val form = RoundEntryLogic.togglePayoo(RoundEntryForm(mode = EntryMode.DETAIL), ids[0], 7)
        assertEquals(form, RoundEntryLogic.togglePayoo(form, ids[1], 7))
        assertEquals(emptySet(), RoundEntryLogic.togglePayoo(form, ids[0], 7).payoos.getValue(ids[0]))
        assertEquals(form, RoundEntryLogic.togglePayoo(form, ids[0], 21))
    }

    @Test
    fun `corrected bets replace the bets of the round start`() {
        val form = RoundEntryForm(
            totals = totals(15, 52, 6, 169, 8),
            payooOneHolder = ids[4],
            bets = mapOf(ids[0] to "", ids[1] to "52"),
        )
        val evaluation = RoundEntryLogic.evaluate(form, ids, variants, null, mapOf(ids[0] to 15))
        assertEquals(mapOf(ids[1] to 52), evaluation.input?.bets)
    }

    @Test
    fun `a bet over 250 is reported`() {
        val form =
            RoundEntryForm(totals = totals(15, 52, 6, 169, 8), payooOneHolder = ids[4], bets = mapOf(ids[0] to "300"))
        val evaluation = RoundEntryLogic.evaluate(form, ids, variants, null, emptyMap())
        assertEquals(listOf<RoundError>(RoundError.InvalidBet(ids[0])), evaluation.errors)
    }
}
