package com.leclaude.papayooreloaded.di

import com.leclaude.papayooreloaded.core.SystemTimeSource
import com.leclaude.papayooreloaded.core.TimeSource
import com.leclaude.papayooreloaded.data.backup.BackupRepository
import com.leclaude.papayooreloaded.data.backup.DefaultBackupRepository
import com.leclaude.papayooreloaded.data.db.PapayooDatabase
import com.leclaude.papayooreloaded.data.repository.DefaultGameRepository
import com.leclaude.papayooreloaded.data.repository.DefaultPlayerRepository
import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.data.settings.DefaultSettingsRepository
import com.leclaude.papayooreloaded.data.settings.SettingsRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

/**
 * DAO, dépôts et horloge, communs aux deux plateformes. Chaque plateforme fournit en plus
 * la base [PapayooDatabase] (avec son pilote SQLite) et les fichiers de sauvegarde (BackupFileStore).
 */
val repositoryModule = module {
    single { get<PapayooDatabase>().playerDao() }
    single { get<PapayooDatabase>().gameDao() }
    single { get<PapayooDatabase>().lastVariantsDao() }
    single { get<PapayooDatabase>().settingsDao() }

    singleOf(::SystemTimeSource) { bind<TimeSource>() }
    singleOf(::DefaultPlayerRepository) { bind<PlayerRepository>() }
    singleOf(::DefaultGameRepository) { bind<GameRepository>() }
    singleOf(::DefaultSettingsRepository) { bind<SettingsRepository>() }
    singleOf(::DefaultBackupRepository) { bind<BackupRepository>() }
}
