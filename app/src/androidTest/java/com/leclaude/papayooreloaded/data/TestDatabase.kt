package com.leclaude.papayooreloaded.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.leclaude.papayooreloaded.core.TimeSource
import com.leclaude.papayooreloaded.data.db.PapayooDatabase

/** Base en mémoire, vidée à chaque test. */
fun inMemoryDatabase(): PapayooDatabase =
    Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), PapayooDatabase::class.java).build()

/** Horloge manuelle : chaque lecture avance d'une milliseconde. */
class FakeTimeSource(private var current: Long = 1_000) : TimeSource {
    override fun now(): Long = current++
}
