package com.leclaude.papayooreloaded.feature.players

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class PlayersViewModel @Inject constructor(gameRepository: GameRepository, playerRepository: PlayerRepository) :
    ViewModel() {

    val uiState: StateFlow<PlayersUiState> =
        combine(gameRepository.observeGames(), playerRepository.observePlayers(), PlayersUiMapper::map)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), PlayersUiState())

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
