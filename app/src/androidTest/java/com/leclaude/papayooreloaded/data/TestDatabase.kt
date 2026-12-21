package com.leclaude.papayooreloaded.data

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.leclaude.papayooreloaded.core.TimeSource
import com.leclaude.papayooreloaded.data.db.PapayooDatabase
import java.util.UUID

/** Base temporaire et vide, propre à chaque test (fichier unique dans le cache de l'appli de test). */
fun inMemoryDatabase(): PapayooDatabase {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val file = context.cacheDir.resolve("test-${UUID.randomUUID()}.db")
    return Room.databaseBuilder<PapayooDatabase>(context, file.absolutePath)
        .setDriver(AndroidSQLiteDriver())
        .build()
}

/** Horloge manuelle : chaque lecture avance d'une milliseconde. */
class FakeTimeSource(private var current: Long = 1_000) : TimeSource {
    override fun now(): Long = current++
}
