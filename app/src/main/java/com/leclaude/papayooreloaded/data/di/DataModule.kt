package com.leclaude.papayooreloaded.data.di

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.leclaude.papayooreloaded.core.SystemTimeSource
import com.leclaude.papayooreloaded.core.TimeSource
import com.leclaude.papayooreloaded.data.backup.BackupFileStore
import com.leclaude.papayooreloaded.data.backup.BackupFiles
import com.leclaude.papayooreloaded.data.backup.BackupRepository
import com.leclaude.papayooreloaded.data.backup.DefaultBackupRepository
import com.leclaude.papayooreloaded.data.db.PapayooDatabase
import com.leclaude.papayooreloaded.data.repository.DefaultGameRepository
import com.leclaude.papayooreloaded.data.repository.DefaultPlayerRepository
import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.data.settings.DefaultSettingsRepository
import com.leclaude.papayooreloaded.data.settings.SettingsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

/** Données : base Room (pilote SQLite d'Android), DAO, dépôts, horloge, fichiers de sauvegarde. */
val dataModule = module {
    single {
        val context = androidContext()
        Room.databaseBuilder<PapayooDatabase>(context, context.getDatabasePath(PapayooDatabase.NAME).absolutePath)
            .setDriver(AndroidSQLiteDriver())
            .build()
    }
    single { get<PapayooDatabase>().playerDao() }
    single { get<PapayooDatabase>().gameDao() }
    single { get<PapayooDatabase>().lastVariantsDao() }
    single { get<PapayooDatabase>().settingsDao() }

    singleOf(::SystemTimeSource) { bind<TimeSource>() }
    singleOf(::DefaultPlayerRepository) { bind<PlayerRepository>() }
    singleOf(::DefaultGameRepository) { bind<GameRepository>() }
    singleOf(::DefaultSettingsRepository) { bind<SettingsRepository>() }
    singleOf(::DefaultBackupRepository) { bind<BackupRepository>() }
    single<BackupFileStore> { BackupFiles(androidContext()) }
}
