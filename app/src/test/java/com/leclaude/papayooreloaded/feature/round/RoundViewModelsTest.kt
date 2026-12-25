package com.leclaude.papayooreloaded.feature.round

import androidx.lifecycle.SavedStateHandle
import com.leclaude.papayooreloaded.domain.model.EntryDraft
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.testing.FakeGameRepository
import com.leclaude.papayooreloaded.testing.FakePlayerRepository
import com.leclaude.papayooreloaded.testing.MainDispatcherRule
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.ids
import com.leclaude.papayooreloaded.testing.SampleGames.round
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RoundViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val players = FakePlayerRepository(SampleGames.players)
    private val games = FakeGameRepository(initialGames = listOf(SampleGames.game(listOf(round(50, 50, 50, 50, 50)))))

    private fun handle(vararg args: Pair<String, Any>) = SavedStateHandle(mapOf("gameId" to 1L, *args))

    @Test
    fun `round start saves the suit and the bets as a draft`() {
        val viewModel = RoundStartViewModel(handle(), players, games)
        viewModel.selectSuit(Suit.CLUBS)
        assertEquals(Suit.CLUBS, games.drafts.getValue(1).papayooSuit)
        viewModel.selectSuit(Suit.CLUBS)
        assertNull(games.drafts.getValue(1).papayooSuit)
        viewModel.setBet(ids[1], 30)
        viewModel.setBet(ids[2], 251)
        assertEquals(mapOf(ids[1] to 30), games.drafts.getValue(1).bets)
        viewModel.setBet(ids[1], null)
        assertTrue(games.drafts.getValue(1).bets.isEmpty())
    }

    @Test
    fun `rolling the die picks a suit`() {
        val viewModel = RoundStartViewModel(handle(), players, games)
        viewModel.random = Random(seed = 3)
        viewModel.rollDie()
        assertNotNull(games.drafts.getValue(1).papayooSuit)
    }

    @Test
    fun `a new round is saved with the draft bets`() {
        RoundStartViewModel(handle(), players, games).setBet(ids[0], 15)
        val viewModel = RoundEntryViewModel(handle(), players, games)
        listOf(15, 52, 6, 169, 8).forEachIndexed { index, points -> viewModel.setTotal(ids[index], points.toString()) }
        viewModel.setPayooOneHolder(ids[4])
        val entry = assertNotNull(viewModel.uiState.value.entry)
        assertEquals(2, entry.roundNumber)
        assertEquals(0, entry.evaluation.score?.totalOf(ids[0]))
        viewModel.save()
        val saved = games.games.value.single().records
        assertEquals(2, saved.size)
        assertEquals(mapOf(ids[0] to 15), saved.last().input.bets)
        assertTrue(viewModel.uiState.value.entry!!.saved)
    }

    @Test
    fun `a round being entered is found again after leaving the screen`() {
        val viewModel = RoundEntryViewModel(handle(), players, games)
        viewModel.setTotal(ids[0], "100")
        viewModel.setTotal(ids[1], "9")
        viewModel.setTotal(ids[1], "")
        viewModel.setPapayooHolder(ids[0])
        viewModel.setPayooOneHolder(ids[2])
        val quick = assertNotNull(RoundEntryViewModel(handle(), players, games).uiState.value.entry).form
        assertEquals(EntryMode.TOTAL, quick.mode)
        assertEquals(mapOf(ids[0] to "100"), quick.totals)
        assertEquals(ids[0] to ids[2], quick.papayooHolder to quick.payooOneHolder)

        viewModel.setMode(EntryMode.DETAIL)
        viewModel.selectDetailPlayer(ids[3])
        viewModel.togglePayoo(20)
        viewModel.toggleDetailPapayoo()
        val detail = assertNotNull(RoundEntryViewModel(handle(), players, games).uiState.value.entry).form
        assertEquals(EntryMode.DETAIL, detail.mode)
        assertEquals(mapOf(ids[3] to setOf(20)), detail.payoos)
        assertEquals(ids[3] to ids[3], detail.detailPapayooHolder to detail.detailPlayer)
        assertEquals(mapOf(ids[0] to "100"), detail.totals)
    }

    @Test
    fun `opening the entry screen saves nothing and a saved round leaves nothing behind`() {
        val viewModel = RoundEntryViewModel(handle(), players, games)
        assertEquals(EntryDraft.EMPTY, games.games.value.single().entry)
        listOf(15, 52, 6, 169, 8).forEachIndexed { index, points -> viewModel.setTotal(ids[index], points.toString()) }
        viewModel.setPayooOneHolder(ids[4])
        assertFalse(games.games.value.single().entry.isEmpty)
        viewModel.save()
        assertEquals(2, games.games.value.single().records.size)
        viewModel.setTotal(ids[0], "99")
        assertEquals(EntryDraft.EMPTY, games.games.value.single().entry)
    }

    @Test
    fun `an unsaved correction is not kept`() {
        val viewModel = RoundEntryViewModel(handle("roundNumber" to 1), players, games)
        viewModel.setTotal(ids[0], "40")
        assertEquals(EntryDraft.EMPTY, games.games.value.single().entry)
        assertEquals(50, games.games.value.single().records.single().input.trickPoints[ids[0]])
    }

    @Test
    fun `correcting a round starts from its saved values`() {
        val viewModel = RoundEntryViewModel(handle("roundNumber" to 1), players, games)
        val entry = assertNotNull(viewModel.uiState.value.entry)
        assertTrue(entry.editing)
        assertEquals("50", entry.form.totals[ids[3]])
        viewModel.setTotal(ids[0], "40")
        viewModel.setTotal(ids[1], "-60,")
        viewModel.save()
        assertEquals(40, games.games.value.single().records.single().input.trickPoints[ids[0]])
    }

    @Test
    fun `correcting a round lets the bets be changed`() {
        val viewModel = RoundEntryViewModel(handle("roundNumber" to 1), players, games)
        assertEquals(emptyMap(), viewModel.uiState.value.entry!!.form.bets)
        viewModel.setBet(ids[2], "5a0")
        assertEquals("50", viewModel.uiState.value.entry!!.form.bets!![ids[2]])
        viewModel.save()
        assertEquals(mapOf(ids[2] to 50), games.games.value.single().records.single().input.bets)
    }

    @Test
    fun `bets cannot be typed when entering a new round`() {
        val viewModel = RoundEntryViewModel(handle(), players, games)
        viewModel.setBet(ids[2], "50")
        assertNull(viewModel.uiState.value.entry!!.form.bets)
    }
}
