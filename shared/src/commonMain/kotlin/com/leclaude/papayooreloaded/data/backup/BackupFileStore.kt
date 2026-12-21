package com.leclaude.papayooreloaded.data.backup

/**
 * Fichiers de sauvegarde : lecture et écriture des documents choisis par l'utilisateur (adresses `content://`
 * sous forme de texte), et copie à partager.
 */
interface BackupFileStore {
    /** Nom proposé : `papayoo-reloaded-2026-12-21.json`. */
    fun fileName(now: Long): String

    suspend fun write(uri: String, text: String)

    suspend fun read(uri: String): String

    /** Écrit une copie partageable et renvoie son adresse. */
    suspend fun shareable(text: String, name: String): String
}
