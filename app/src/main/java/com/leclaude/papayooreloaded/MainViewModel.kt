package com.leclaude.papayooreloaded

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leclaude.papayooreloaded.data.settings.SettingsRepository
import com.leclaude.papayooreloaded.data.settings.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** État global de l'application : le thème choisi. */
@HiltViewModel
class MainViewModel @Inject constructor(settingsRepository: SettingsRepository) : ViewModel() {
    val themeMode: StateFlow<ThemeMode> = settingsRepository.observeThemeMode()
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)
}
