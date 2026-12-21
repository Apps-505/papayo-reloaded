package com.leclaude.papayooreloaded.data.settings

import com.leclaude.papayooreloaded.data.db.AppSettingsEntity
import com.leclaude.papayooreloaded.data.db.SettingsDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Réglages de l'application. */
interface SettingsRepository {
    fun observeThemeMode(): Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)
}

class DefaultSettingsRepository @Inject constructor(private val settingsDao: SettingsDao) : SettingsRepository {

    override fun observeThemeMode(): Flow<ThemeMode> = settingsDao.observe().map { settings ->
        settings?.themeMode?.let { stored -> ThemeMode.entries.firstOrNull { it.name == stored } } ?: ThemeMode.SYSTEM
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        settingsDao.save(AppSettingsEntity(themeMode = mode.name))
    }
}
