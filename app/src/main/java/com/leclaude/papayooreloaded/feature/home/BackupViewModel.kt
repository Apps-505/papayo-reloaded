package com.leclaude.papayooreloaded.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leclaude.papayooreloaded.core.TimeSource
import com.leclaude.papayooreloaded.data.backup.BackupContent
import com.leclaude.papayooreloaded.data.backup.BackupError
import com.leclaude.papayooreloaded.data.backup.BackupException
import com.leclaude.papayooreloaded.data.backup.BackupFileStore
import com.leclaude.papayooreloaded.data.backup.BackupMapper
import com.leclaude.papayooreloaded.data.backup.BackupReminder
import com.leclaude.papayooreloaded.data.backup.BackupRepository
import com.leclaude.papayooreloaded.data.backup.ImportMode
import com.leclaude.papayooreloaded.data.backup.ImportResult
import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

/** Message affiché après un export ou un import. */
sealed interface BackupMessage {
    data object Exported : BackupMessage

    data object ExportFailed : BackupMessage

    data class Imported(val result: ImportResult) : BackupMessage

    /** [error] : null si le fichier n'a pas pu être lu. */
    data class ImportFailed(val error: BackupError?) : BackupMessage
}

/** Fichier lu et vérifié, en attente du choix fusionner / remplacer. */
data class ImportRequest(val content: BackupContent) {
    val games: Int get() = content.games.size
    val players: Int get() = content.players.size
}

/**
 * État de la sauvegarde sur l'accueil.
 *
 * @property shareUri copie prête à partager : l'écran ouvre la feuille de partage, puis appelle `onShared`.
 */
data class BackupUiState(
    val reminder: BackupReminder.Reminder? = null,
    val busy: Boolean = false,
    val importRequest: ImportRequest? = null,
    val message: BackupMessage? = null,
    val shareUri: String? = null,
)

@HiltViewModel
class BackupViewModel @Inject constructor(
    gameRepository: GameRepository,
    private val backupRepository: BackupRepository,
    private val settingsRepository: SettingsRepository,
    private val files: BackupFileStore,
    private val timeSource: TimeSource,
) : ViewModel() {

    private val local = MutableStateFlow(BackupUiState())

    val uiState: StateFlow<BackupUiState> =
        combine(settingsRepository.observeBackup(), gameRepository.observeGames(), local) { settings, games, state ->
            state.copy(reminder = BackupReminder.check(timeSource.now(), settings, games))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), BackupUiState())

    /** Nom proposé au sélecteur de fichier. */
    fun suggestedFileName(): String = files.fileName(timeSource.now())

    // Les erreurs d'accès au fichier sont montrées à l'utilisateur (message), sans autre suite.
    @Suppress("SwallowedException")
    fun exportTo(uri: String) = work {
        val message = try {
            files.write(uri, backupRepository.export())
            settingsRepository.setLastExport(timeSource.now())
            BackupMessage.Exported
        } catch (e: IOException) {
            BackupMessage.ExportFailed
        }
        local.update { it.copy(message = message) }
    }

    @Suppress("SwallowedException")
    fun share() = work {
        try {
            val uri = files.shareable(backupRepository.export(), suggestedFileName())
            settingsRepository.setLastExport(timeSource.now())
            local.update { it.copy(shareUri = uri) }
        } catch (e: IOException) {
            local.update { it.copy(message = BackupMessage.ExportFailed) }
        }
    }

    fun onShared() = local.update { it.copy(shareUri = null) }

    /** Lit et vérifie le fichier ; s'il y a déjà des données, demande s'il faut fusionner ou remplacer. */
    @Suppress("SwallowedException")
    fun importFrom(uri: String) = work {
        val content = try {
            BackupMapper.decode(files.read(uri))
        } catch (e: BackupException) {
            local.update { it.copy(message = BackupMessage.ImportFailed(e.error)) }
            return@work
        } catch (e: IOException) {
            local.update { it.copy(message = BackupMessage.ImportFailed(null)) }
            return@work
        }
        if (backupRepository.hasData()) {
            local.update { it.copy(importRequest = ImportRequest(content)) }
        } else {
            runImport(content, ImportMode.MERGE)
        }
    }

    fun confirmImport(mode: ImportMode) {
        val request = local.value.importRequest ?: return
        local.update { it.copy(importRequest = null) }
        work { runImport(request.content, mode) }
    }

    fun dismissImport() = local.update { it.copy(importRequest = null) }

    fun snoozeReminder() {
        viewModelScope.launch { settingsRepository.snoozeBackupReminder(BackupReminder.snoozeUntil(timeSource.now())) }
    }

    fun messageShown() = local.update { it.copy(message = null) }

    private suspend fun runImport(content: BackupContent, mode: ImportMode) {
        val result = backupRepository.import(content, mode)
        local.update { it.copy(message = BackupMessage.Imported(result)) }
    }

    /** Une opération à la fois ; [busy] pendant qu'elle tourne. */
    private fun work(block: suspend () -> Unit) {
        if (local.value.busy) return
        local.update { it.copy(busy = true) }
        viewModelScope.launch {
            try {
                block()
            } finally {
                local.update { it.copy(busy = false) }
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
