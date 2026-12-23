package com.leclaude.papayooreloaded.feature.history

import com.leclaude.papayooreloaded.domain.rules.FinishState
import com.leclaude.papayooreloaded.testing.FakeGameRepository
import com.leclaude.papayooreloaded.testing.FakePlayerRepository
import com.leclaude.papayooreloaded.testing.MainDispatcherRule
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.round
import com.leclaude.papayooreloaded.testing.TestDateNames
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val inProgress = SampleGames.game(listOf(round(50, 50, 50, 50, 50)), id = 3)

    /** Sam atteint la cible de 200 : plus haut score 210. */
    private val reached = SampleGames.game(listOf(round(10, 10, 10, 210, 10)), target = 200, id = 2)
        .copy(createdAt = 2_000, finish = FinishState(at = 2_100, manual = false))

    /** Arrêtée avant la cible. */
    private val stoppedEarly = SampleGames.game(listOf(round(10, 10, 10, 210, 10)), target = 350, id = 1)
        .copy(createdAt = 1_000, finish = FinishState(at = 1_100, manual = true))

    private val games = listOf(inProgress, reached, stoppedEarly)

    private fun map(filter: HistoryFilter = HistoryFilter.ALL, query: String = "") =
        HistoryUiMapper.map(games, SampleGames.players, filter, query) { if (it == 2_000L) "lun. 14 déc. 2026" else "" }

    @Test
    fun `filters keep games in progress or finished`() {
        assertEquals(listOf(3L, 2L, 1L), map().map { it.gameId })
        assertEquals(listOf(3L), map(HistoryFilter.IN_PROGRESS).map { it.gameId })
        assertEquals(listOf(2L, 1L), map(HistoryFilter.FINISHED).map { it.gameId })
    }

    @Test
    fun `search matches every word in player names or date`() {
        assertEquals(3, map(query = "léa").size)
        assertEquals(listOf(2L), map(query = "14 DÉC").map { it.gameId })
        assertEquals(listOf(2L), map(query = "sam déc").map { it.gameId })
        assertTrue(map(query = "hugo").isEmpty())
    }

    @Test
    fun `cards show ranking, variants and what resuming needs`() {
        val card = map().first { it.gameId == 2L }
        assertEquals("Sam", card.players.last().name)
        assertEquals(1, card.players.first().place)
        assertEquals(
            listOf(VariantTag.GRAND_SLAM, VariantTag.PAYOO_ONE, VariantTag.BET, VariantTag.ROTATION),
            card.variants,
        )
        assertTrue(card.targetReached)
        assertEquals(211, card.minimumTarget)
        assertTrue(map().first { it.gameId == 1L }.finishedEarly)
    }

    @Test
    fun `target choices start from the current target and skip values under the minimum`() {
        val request = TargetRequest(gameId = 2, action = TargetAction.RESUME, currentTarget = 200, minimumTarget = 211)
        assertEquals(listOf(false, true, true, true), TargetChoices.of(request).map { it.valid })
        assertEquals(listOf(200, 250, 300, 450), TargetChoices.of(request).map { it.target })
        assertEquals(250, TargetChoices.default(request))
        assertEquals(211, TargetChoices.parse("211", request))
        assertNull(TargetChoices.parse("210", request))
        assertNull(TargetChoices.parse("", request))
    }

    @Test
    fun `resuming opens a game in progress and reopens a game stopped early`() = runTest {
        val repository = FakeGameRepository(initialGames = games)
        val viewModel =
            HistoryViewModel(FakePlayerRepository(SampleGames.players), repository) { TestDateNames.ENGLISH }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        val cards = viewModel.uiState.value.games

        viewModel.resume(cards.first { it.gameId == 3L })
        assertEquals(3L, viewModel.openGame.value)
        // Reprise d'une partie en cours : elle devient la partie de l'accueil.
        assertEquals(3L, repository.games.value.maxBy { it.lastActivityAt }.id)
        viewModel.onNavigated()

        viewModel.resume(cards.first { it.gameId == 1L })
        assertEquals(1L, viewModel.openGame.value)
        assertNull(repository.games.value.first { it.id == 1L }.finish)
    }

    @Test
    fun `resuming a game whose target is reached asks for a new target`() = runTest {
        val repository = FakeGameRepository(initialGames = games)
        val viewModel =
            HistoryViewModel(FakePlayerRepository(SampleGames.players), repository) { TestDateNames.ENGLISH }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.resume(viewModel.uiState.value.games.first { it.gameId == 2L })
        val request = assertNotNull(viewModel.uiState.value.targetRequest)
        assertEquals(TargetAction.RESUME, request.action)
        viewModel.confirmTarget(300)

        assertNull(viewModel.uiState.value.targetRequest)
        val resumed = repository.games.value.first { it.id == 2L }
        assertEquals(300, resumed.target)
        assertNull(resumed.finish)
        assertEquals(2L, viewModel.openGame.value)
    }

    @Test
    fun `duplicating always asks for the target and opens the copy`() = runTest {
        val repository = FakeGameRepository(initialGames = games)
        val viewModel =
            HistoryViewModel(FakePlayerRepository(SampleGames.players), repository) { TestDateNames.ENGLISH }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.duplicate(viewModel.uiState.value.games.first { it.gameId == 1L })
        assertEquals(TargetAction.DUPLICATE, viewModel.uiState.value.targetRequest?.action)
        viewModel.confirmTarget(350)

        val copy = repository.games.value.first()
        assertEquals(4L, copy.id)
        assertEquals(350, copy.target)
        assertEquals(4L, viewModel.openGame.value)
    }

    @Test
    fun `deleting needs a confirmation`() = runTest {
        val repository = FakeGameRepository(initialGames = games)
        val viewModel =
            HistoryViewModel(FakePlayerRepository(SampleGames.players), repository) { TestDateNames.ENGLISH }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.askDelete(2L)
        assertEquals(2L, viewModel.uiState.value.deleteRequest)
        viewModel.dismissDelete()
        assertEquals(3, repository.games.value.size)

        viewModel.askDelete(2L)
        viewModel.confirmDelete()
        assertEquals(listOf(3L, 1L), repository.games.value.map { it.id })
        assertNull(viewModel.uiState.value.deleteRequest)
    }
}
