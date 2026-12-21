package com.leclaude.papayooreloaded.web

import androidx.room3.Room
import androidx.sqlite.driver.web.WebWorkerSQLiteDriver
import com.leclaude.papayooreloaded.data.backup.BackupFileException
import com.leclaude.papayooreloaded.data.backup.BackupFileStore
import com.leclaude.papayooreloaded.data.backup.backupFileName
import com.leclaude.papayooreloaded.data.db.PapayooDatabase
import org.koin.dsl.module
import org.w3c.dom.Worker

/**
 * Données propres au navigateur : base Room servie par un Web Worker SQLite (WASM), enregistrée dans
 * l'espace de fichiers privé du site (OPFS). Les fichiers de sauvegarde arrivent au lot 3.
 */
val webDataModule = module {
    single {
        Room.databaseBuilder<PapayooDatabase>(name = PapayooDatabase.NAME)
            .setDriver(WebWorkerSQLiteDriver(sqliteWorker()))
            .build()
    }
    single<BackupFileStore> { UnavailableBackupFiles }
}

/** Worker du module npm local web/worker ; webpack le reconnaît et l'empaquette à part. */
@OptIn(ExperimentalWasmJsInterop::class)
private fun sqliteWorker(): Worker = js("""new Worker(new URL("sqlite-wasm-worker/worker.js", import.meta.url))""")

/** Sauvegarde par fichier pas encore disponible dans le navigateur (lot 3) : chaque opération échoue proprement. */
private object UnavailableBackupFiles : BackupFileStore {
    override fun fileName(now: Long): String = backupFileName(now)

    override suspend fun write(uri: String, text: String) = unavailable()

    override suspend fun read(uri: String): String = unavailable()

    override suspend fun shareable(text: String, name: String): String = unavailable()

    private fun unavailable(): Nothing =
        throw BackupFileException("Sauvegarde par fichier pas encore disponible sur le web")
}
