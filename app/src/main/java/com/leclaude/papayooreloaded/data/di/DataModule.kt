package com.leclaude.papayooreloaded.data.di

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.leclaude.papayooreloaded.data.backup.BackupFileStore
import com.leclaude.papayooreloaded.data.backup.BackupFiles
import com.leclaude.papayooreloaded.data.db.PapayooDatabase
import com.leclaude.papayooreloaded.platform.AndroidPlatformFeatures
import com.leclaude.papayooreloaded.platform.PlatformFeatures
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

/** Propre à Android : base Room (pilote SQLite d'Android), fichiers de sauvegarde, fonctions de la plateforme. */
val dataModule = module {
    single {
        val context = androidContext()
        Room.databaseBuilder<PapayooDatabase>(context, context.getDatabasePath(PapayooDatabase.NAME).absolutePath)
            .setDriver(AndroidSQLiteDriver())
            .build()
    }
    factory<CoroutineDispatcher>(named<IoDispatcher>()) { Dispatchers.IO }
    single { BackupFiles(androidContext(), get(named<IoDispatcher>())) } bind BackupFileStore::class
    single<PlatformFeatures> { AndroidPlatformFeatures() }
}
