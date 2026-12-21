package com.leclaude.papayooreloaded

import android.app.Application
import com.leclaude.papayooreloaded.data.di.dataModule
import com.leclaude.papayooreloaded.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/** Démarre l'injection de dépendances (Koin). */
class PapayooApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@PapayooApplication)
            modules(dataModule, viewModelModule)
        }
    }
}
