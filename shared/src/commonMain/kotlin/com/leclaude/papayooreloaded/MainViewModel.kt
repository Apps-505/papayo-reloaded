package com.leclaude.papayooreloaded

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.data.settings.SettingsRepository
import com.leclaude.papayooreloaded.data.settings.ThemeMode
import com.leclaude.papayooreloaded.platform.PlatformFeatures
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * État global de l'application : le thème choisi, l'icône de chaque joueur (par nom), affichée partout, et le
 * bandeau « Nouvelle version disponible » (version web).
 * Au démarrage, les joueurs sans icône (créés avant les icônes) en reçoivent une tirée au hasard.
 */
class MainViewModel(
    settingsRepository: SettingsRepository,
    private val playerRepository: PlayerRepository,
    private val platform: PlatformFeatures,
) : ViewModel() {
    val themeMode: StateFlow<ThemeMode> = settingsRepository.observeThemeMode()
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)

    val playerIcons: StateFlow<Map<String, String>> = playerRepository.observePlayers()
        .map { players -> players.mapNotNull { player -> player.icon?.let { player.name to it } }.toMap() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    private val updateClosed = MutableStateFlow(false)

    /** Bandeau de mise à jour affiché : nouvelle version prête et bandeau pas refermé. */
    val updateBanner: StateFlow<Boolean> = combine(platform.updateAvailable, updateClosed) { ready, closed ->
        ready && !closed
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun applyUpdate() = platform.applyUpdate()

    /** Bandeau refermé : la nouvelle version s'appliquera à la prochaine ouverture. */
    fun closeUpdateBanner() = updateClosed.update { true }

    init {
        viewModelScope.launch { playerRepository.assignMissingIcons() }
    }
}
