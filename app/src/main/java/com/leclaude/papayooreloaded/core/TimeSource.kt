package com.leclaude.papayooreloaded.core

/** Heure courante en millisecondes ; remplaçable dans les tests. */
fun interface TimeSource {
    fun now(): Long
}

/** Horloge du système. */
class SystemTimeSource : TimeSource {
    override fun now(): Long = System.currentTimeMillis()
}
