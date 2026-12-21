package com.leclaude.papayooreloaded.data

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.leclaude.papayooreloaded.core.TimeSource
import com.leclaude.papayooreloaded.data.db.PapayooDatabase

/** Base en mémoire, vidée à chaque test. */
fun inMemoryDatabase(): PapayooDatabase =
    Room.inMemoryDatabaseBuilder<PapayooDatabase>(ApplicationProvider.getApplicationContext())
        .setDriver(AndroidSQLiteDriver())
        .build()

/** Horloge manuelle : chaque lecture avance d'une milliseconde. */
class FakeTimeSource(private var current: Long = 1_000) : TimeSource {
    override fun now(): Long = current++
}
