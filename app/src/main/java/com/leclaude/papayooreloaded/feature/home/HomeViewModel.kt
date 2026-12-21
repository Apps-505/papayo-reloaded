package com.leclaude.papayooreloaded.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.data.settings.SettingsRepository
import com.leclaude.papayooreloaded.data.settings.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    gameRepository: GameRepository,
    playerRepository: PlayerRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> =
        combine(
            gameRepository.observeGames(),
            playerRepository.observePlayers(),
            settingsRepository.observeThemeMode(),
            HomeUiMapper::map,
        ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), HomeUiState())

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
