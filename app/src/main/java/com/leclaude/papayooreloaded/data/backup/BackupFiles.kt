package com.leclaude.papayooreloaded.data.backup

import android.content.Context
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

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

@Singleton
class BackupFiles @Inject constructor(@ApplicationContext private val context: Context) : BackupFileStore {

    override fun fileName(now: Long): String = "papayoo-reloaded-" +
        DateTimeFormatter.ISO_LOCAL_DATE.format(Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault())) +
        ".json"

    override suspend fun write(uri: String, text: String) = withContext(Dispatchers.IO) {
        val stream =
            context.contentResolver.openOutputStream(uri.toUri(), "wt") ?: throw IOException("Fichier inaccessible")
        stream.bufferedWriter().use { it.write(text) }
    }

    override suspend fun read(uri: String): String = withContext(Dispatchers.IO) {
        val stream =
            context.contentResolver.openInputStream(uri.toUri()) ?: throw IOException("Fichier inaccessible")
        stream.bufferedReader().use { it.readText() }
    }

    /** Copie dans le cache de l'application, partagée par le FileProvider. */
    override suspend fun shareable(text: String, name: String): String = withContext(Dispatchers.IO) {
        val folder = File(context.cacheDir, SHARE_FOLDER).apply { mkdirs() }
        folder.listFiles()?.forEach { it.delete() }
        val file = File(folder, name).apply { writeText(text) }
        FileProvider.getUriForFile(context, context.packageName + AUTHORITY_SUFFIX, file).toString()
    }

    companion object {
        const val SHARE_FOLDER = "backups"
        const val AUTHORITY_SUFFIX = ".files"
        const val MIME_TYPE = "application/json"
    }
}
