package com.leclaude.papayooreloaded.data.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.leclaude.papayooreloaded.core.SystemTimeSource
import com.leclaude.papayooreloaded.core.TimeSource
import com.leclaude.papayooreloaded.data.backup.BackupFileStore
import com.leclaude.papayooreloaded.data.backup.BackupFiles
import com.leclaude.papayooreloaded.data.backup.BackupRepository
import com.leclaude.papayooreloaded.data.backup.DefaultBackupRepository
import com.leclaude.papayooreloaded.data.db.GameDao
import com.leclaude.papayooreloaded.data.db.LastVariantsDao
import com.leclaude.papayooreloaded.data.db.PapayooDatabase
import com.leclaude.papayooreloaded.data.db.PlayerDao
import com.leclaude.papayooreloaded.data.db.SettingsDao
import com.leclaude.papayooreloaded.data.repository.DefaultGameRepository
import com.leclaude.papayooreloaded.data.repository.DefaultPlayerRepository
import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.data.settings.DefaultSettingsRepository
import com.leclaude.papayooreloaded.data.settings.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PapayooDatabase =
        Room.databaseBuilder<PapayooDatabase>(context, context.getDatabasePath(PapayooDatabase.NAME).absolutePath)
            .setDriver(AndroidSQLiteDriver())
            .build()

    @Provides
    fun providePlayerDao(database: PapayooDatabase): PlayerDao = database.playerDao()

    @Provides
    fun provideGameDao(database: PapayooDatabase): GameDao = database.gameDao()

    @Provides
    fun provideLastVariantsDao(database: PapayooDatabase): LastVariantsDao = database.lastVariantsDao()

    @Provides
    fun provideSettingsDao(database: PapayooDatabase): SettingsDao = database.settingsDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPlayerRepository(repository: DefaultPlayerRepository): PlayerRepository

    @Binds
    @Singleton
    abstract fun bindGameRepository(repository: DefaultGameRepository): GameRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(repository: DefaultSettingsRepository): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindBackupRepository(repository: DefaultBackupRepository): BackupRepository

    @Binds
    abstract fun bindBackupFileStore(files: BackupFiles): BackupFileStore

    @Binds
    abstract fun bindTimeSource(timeSource: SystemTimeSource): TimeSource
}
