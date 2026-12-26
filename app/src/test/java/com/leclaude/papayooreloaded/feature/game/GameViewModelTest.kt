package com.leclaude.papayooreloaded.feature.game

import androidx.lifecycle.SavedStateHandle
import com.leclaude.papayooreloaded.domain.rules.FinishState
import com.leclaude.papayooreloaded.feature.history.TargetAction
import com.leclaude.papayooreloaded.testing.FakeGameRepository
import com.leclaude.papayooreloaded.testing.FakePlayerRepository
import com.leclaude.papayooreloaded.testing.MainDispatcherRule
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.round
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val records = listOf(round(10, 10, 10, 210, 10))

    private fun repository(target: Int, finish: FinishState?) = FakeGameRepository(
        initialGames = listOf(SampleGames.game(records, target = target, id = 1).copy(finish = finish)),
    )

    private fun TestScope.viewModel(repository: FakeGameRepository): GameViewModel {
        val handle = SavedStateHandle(mapOf(GameViewModel.GAME_ID to 1L))
        val viewModel = GameViewModel(handle, FakePlayerRepository(SampleGames.players), repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    @Test
    fun `a game stopped early is resumed at once`() = runTest {
        val repository = repository(target = 350, finish = FinishState(at = 2, manual = true))
        val viewModel = viewModel(repository)
        viewModel.resume()
        assertNull(viewModel.uiState.value.targetRequest)
        assertNull(repository.games.value.single().finish)
    }

    @Test
    fun `resuming a game whose target is reached asks for a new target`() = runTest {
        val repository = repository(target = 200, finish = FinishState(at = 2, manual = false))
        val viewModel = viewModel(repository)
        viewModel.resume()
        val request = assertNotNull(viewModel.uiState.value.targetRequest)
        assertEquals(TargetAction.RESUME, request.action)
        assertEquals(211, request.minimumTarget)
        viewModel.dismissTarget()
        assertNotNull(repository.games.value.single().finish)

        viewModel.resume()
        viewModel.confirmTarget(300)
        assertNull(viewModel.uiState.value.targetRequest)
        assertNull(repository.games.value.single().finish)
        assertEquals(300, repository.games.value.single().target)
        assertNull(viewModel.openCopy.value)
    }

    @Test
    fun `duplicating asks for the target, keeps the original and opens the copy`() = runTest {
        val repository = repository(target = 350, finish = null)
        val viewModel = viewModel(repository)
        viewModel.duplicate()
        assertEquals(TargetAction.DUPLICATE, viewModel.uiState.value.targetRequest?.action)
        viewModel.confirmTarget(400)
        val copyId = assertNotNull(viewModel.openCopy.value)
        assertEquals(400, repository.games.value.first { it.id == copyId }.target)
        assertEquals(350, repository.games.value.first { it.id == 1L }.target)
        viewModel.onNavigated()
        assertNull(viewModel.openCopy.value)
    }
}
