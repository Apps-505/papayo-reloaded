package com.leclaude.papayooreloaded.data.backup

/**
 * Fichiers de sauvegarde : lecture et écriture des documents choisis par l'utilisateur (adresses `content://`
 * sous forme de texte), et copie à partager.
 */
interface BackupFileStore {
    // Chaque opération lève une BackupFileException si le fichier est inaccessible.
    /** Nom proposé : `papayoo-reloaded-2026-12-21.json`. */
    fun fileName(now: Long): String

    suspend fun write(uri: String, text: String)

    suspend fun read(uri: String): String

    /** Écrit une copie partageable et renvoie son adresse. */
    suspend fun shareable(text: String, name: String): String
}

/** Fichier de sauvegarde inaccessible (droits retirés, stockage plein…) : levée par [BackupFileStore]. */
class BackupFileException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** Type des fichiers de sauvegarde. */
const val BACKUP_MIME_TYPE = "application/json"
