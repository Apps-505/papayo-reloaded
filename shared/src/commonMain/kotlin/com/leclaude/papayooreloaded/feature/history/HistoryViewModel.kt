package com.leclaude.papayooreloaded.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.ui.format.DateNamesProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HistoryViewModel(
    playerRepository: PlayerRepository,
    private val gameRepository: GameRepository,
    dateNames: DateNamesProvider,
) : ViewModel() {

    private val controls = MutableStateFlow(Controls())

    /** Partie à ouvrir après une reprise ou une duplication ; remis à null par [onNavigated]. */
    private val _openGame = MutableStateFlow<Long?>(null)
    val openGame: StateFlow<Long?> = _openGame.asStateFlow()

    val uiState: StateFlow<HistoryUiState> =
        combine(
            gameRepository.observeGames(),
            playerRepository.observePlayers(),
            controls,
            flow { emit(dateNames.load()) },
        ) { games, players, c, names ->
            HistoryUiState(
                loading = false,
                query = c.query,
                filter = c.filter,
                games = HistoryUiMapper.map(games, players, c.filter, c.query) { HistoryDates.format(it, names) },
                targetRequest = c.targetRequest,
                deleteRequest = c.deleteRequest,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), HistoryUiState())

    fun setQuery(query: String) = controls.update { it.copy(query = query) }

    fun setFilter(filter: HistoryFilter) = controls.update { it.copy(filter = filter) }

    /**
     * Reprendre : une partie en cours s'ouvre ; une partie terminée sans cible atteinte est rouverte ;
     * sinon, choix de la cible.
     */
    fun resume(game: HistoryGameUi) {
        when {
            !game.finished -> run(game.gameId) { gameRepository.touchGame(game.gameId) }
            !game.targetReached -> run(game.gameId) { gameRepository.resumeGame(game.gameId) }
            else -> controls.update { it.copy(targetRequest = request(game, TargetAction.RESUME)) }
        }
    }

    /** Dupliquer : la cible est toujours demandée. */
    fun duplicate(game: HistoryGameUi) =
        controls.update { it.copy(targetRequest = request(game, TargetAction.DUPLICATE)) }

    fun confirmTarget(target: Int) {
        val request = controls.value.targetRequest ?: return
        controls.update { it.copy(targetRequest = null) }
        when (request.action) {
            TargetAction.RESUME -> run(request.gameId) { gameRepository.resumeGame(request.gameId, target) }

            TargetAction.DUPLICATE -> viewModelScope.launch {
                _openGame.value = gameRepository.duplicateGame(request.gameId, target)
            }
        }
    }

    fun dismissTarget() = controls.update { it.copy(targetRequest = null) }

    fun askDelete(gameId: Long) = controls.update { it.copy(deleteRequest = gameId) }

    fun dismissDelete() = controls.update { it.copy(deleteRequest = null) }

    fun confirmDelete() {
        val gameId = controls.value.deleteRequest ?: return
        controls.update { it.copy(deleteRequest = null) }
        viewModelScope.launch { gameRepository.deleteGame(gameId) }
    }

    fun onNavigated() {
        _openGame.value = null
    }

    private fun run(gameId: Long, action: suspend () -> Unit) {
        viewModelScope.launch {
            action()
            _openGame.value = gameId
        }
    }

    private fun request(game: HistoryGameUi, action: TargetAction) =
        TargetRequest(game.gameId, action, game.target, game.minimumTarget)

    private data class Controls(
        val query: String = "",
        val filter: HistoryFilter = HistoryFilter.ALL,
        val targetRequest: TargetRequest? = null,
        val deleteRequest: Long? = null,
    )

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
