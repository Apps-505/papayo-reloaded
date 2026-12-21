package com.leclaude.papayooreloaded

import android.app.Application
import com.leclaude.papayooreloaded.data.di.dataModule
import com.leclaude.papayooreloaded.di.repositoryModule
import com.leclaude.papayooreloaded.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin

/** Démarre l'injection de dépendances (Koin). */
class PapayooApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Robolectric recrée l'Application à chaque test dans le même processus : Koin n'est démarré qu'une fois.
        if (GlobalContext.getOrNull() == null) {
            startKoin {
                androidContext(this@PapayooApplication)
                modules(dataModule, repositoryModule, viewModelModule)
            }
        }
    }
}
