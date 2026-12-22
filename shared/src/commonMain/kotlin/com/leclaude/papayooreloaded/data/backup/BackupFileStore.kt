package com.leclaude.papayooreloaded.data.backup

import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * Fichiers de sauvegarde : lecture et écriture des documents choisis par l'utilisateur (adresses propres
 * à la plateforme, sous forme de texte : `content://` sur Android), et copie à partager.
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

/**
 * Fichier de sauvegarde inaccessible (droits retirés, stockage plein…) : levée par [BackupFileStore].
 * [permissionNeeded] : le navigateur demande d'abord l'autorisation d'écrire (un appui de l'utilisateur).
 */
class BackupFileException(message: String, cause: Throwable? = null, val permissionNeeded: Boolean = false) :
    Exception(message, cause)

/** Version web : adresse d'un téléchargement (`download:` suivi du nom du fichier), voir papayoo-web.js. */
fun downloadUri(name: String): String = "download:$name"

/** Type des fichiers de sauvegarde. */
const val BACKUP_MIME_TYPE = "application/json"

/** Nom de fichier proposé pour une sauvegarde faite à [now] : `papayoo-reloaded-2026-12-21.json` (date locale). */
@OptIn(ExperimentalTime::class)
fun backupFileName(now: Long, zone: TimeZone = TimeZoneContext.System.currentTimeZone()): String =
    "papayoo-reloaded-" + Instant.fromEpochMilliseconds(now).toLocalDateTime(zone).date + ".json"
