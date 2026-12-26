package com.leclaude.papayooreloaded.feature.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.feature.history.TargetAction
import com.leclaude.papayooreloaded.feature.history.TargetRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(
    savedStateHandle: SavedStateHandle,
    playerRepository: PlayerRepository,
    private val gameRepository: GameRepository,
) : ViewModel() {

    private val gameId: Long = requireNotNull(savedStateHandle.get<Long>(GAME_ID)) { "gameId manquant" }

    private val targetRequest = MutableStateFlow<TargetRequest?>(null)

    /** Copie à ouvrir après une duplication ; remise à null par [onNavigated]. */
    private val _openCopy = MutableStateFlow<Long?>(null)
    val openCopy: StateFlow<Long?> = _openCopy.asStateFlow()

    val uiState: StateFlow<GameUiState> =
        combine(
            gameRepository.observeGame(gameId),
            playerRepository.observePlayers(),
            targetRequest,
        ) { game, players, request ->
            GameUiState(loading = false, game = game?.let { GameUiMapper.map(it, players) }, targetRequest = request)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), GameUiState())

    fun finishGame() {
        viewModelScope.launch { gameRepository.finishGame(gameId) }
    }

    fun deleteLastRound() {
        viewModelScope.launch { gameRepository.deleteLastRound(gameId) }
    }

    /** Rouvre la partie terminée, qui reste affichée ; cible atteinte : il faut d'abord en choisir une autre. */
    fun resume() {
        val game = uiState.value.game?.takeIf { it.finished } ?: return
        if (game.targetReached) {
            targetRequest.value = request(game, TargetAction.RESUME)
        } else {
            viewModelScope.launch { gameRepository.resumeGame(gameId) }
        }
    }

    /** La cible de la copie est toujours demandée. */
    fun duplicate() {
        targetRequest.value = uiState.value.game?.let { request(it, TargetAction.DUPLICATE) }
    }

    fun confirmTarget(target: Int) {
        val request = targetRequest.value ?: return
        targetRequest.value = null
        viewModelScope.launch {
            when (request.action) {
                TargetAction.RESUME -> gameRepository.resumeGame(gameId, target)
                TargetAction.DUPLICATE -> _openCopy.value = gameRepository.duplicateGame(gameId, target)
            }
        }
    }

    fun dismissTarget() {
        targetRequest.value = null
    }

    fun onNavigated() {
        _openCopy.value = null
    }

    private fun request(game: GameUi, action: TargetAction) =
        TargetRequest(gameId, action, game.target, game.minimumTarget)

    companion object {
        /** Nom de l'argument de navigation (propriété de la destination). */
        const val GAME_ID = "gameId"
        private const val STOP_TIMEOUT_MS = 5_000L
    }
}
