package com.leclaude.papayooreloaded

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.data.settings.SettingsRepository
import com.leclaude.papayooreloaded.data.settings.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * État global de l'application : le thème choisi et l'icône de chaque joueur (par nom), affichée partout.
 * Au démarrage, les joueurs sans icône (créés avant les icônes) en reçoivent une tirée au hasard.
 */
class MainViewModel(settingsRepository: SettingsRepository, private val playerRepository: PlayerRepository) :
    ViewModel() {
    val themeMode: StateFlow<ThemeMode> = settingsRepository.observeThemeMode()
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)

    val playerIcons: StateFlow<Map<String, String>> = playerRepository.observePlayers()
        .map { players -> players.mapNotNull { player -> player.icon?.let { player.name to it } }.toMap() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    init {
        viewModelScope.launch { playerRepository.assignMissingIcons() }
    }
}
