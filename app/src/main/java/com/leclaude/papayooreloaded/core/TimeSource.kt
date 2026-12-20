package com.leclaude.papayooreloaded.core

import javax.inject.Inject

/** Heure courante en millisecondes ; remplaçable dans les tests. */
fun interface TimeSource {
    fun now(): Long
}

/** Horloge du système. */
class SystemTimeSource @Inject constructor() : TimeSource {
    override fun now(): Long = System.currentTimeMillis()
}
