package com.leclaude.papayooreloaded.feature.home

import com.leclaude.papayooreloaded.data.backup.BackupContent
import com.leclaude.papayooreloaded.data.backup.BackupError
import com.leclaude.papayooreloaded.data.backup.BackupFileException
import com.leclaude.papayooreloaded.data.backup.BackupFileStore
import com.leclaude.papayooreloaded.data.backup.BackupMapper
import com.leclaude.papayooreloaded.data.backup.BackupRepository
import com.leclaude.papayooreloaded.data.backup.ImportMode
import com.leclaude.papayooreloaded.data.backup.ImportResult
import com.leclaude.papayooreloaded.data.settings.BackupSettings
import com.leclaude.papayooreloaded.data.settings.SettingsRepository
import com.leclaude.papayooreloaded.data.settings.ThemeMode
import com.leclaude.papayooreloaded.testing.FakeGameRepository
import com.leclaude.papayooreloaded.testing.MainDispatcherRule
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.round
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BackupViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val game = SampleGames.game(listOf(round(50, 50, 50, 50, 50)))
    private val fileText = BackupMapper.encode(SampleGames.players, listOf(game), exportedAt = 1)

    private class Settings : SettingsRepository {
        val backup = MutableStateFlow(BackupSettings())

        override fun observeThemeMode(): Flow<ThemeMode> = backup.map { ThemeMode.SYSTEM }

        override suspend fun setThemeMode(mode: ThemeMode) = Unit

        override fun observeBackup(): Flow<BackupSettings> = backup

        override suspend fun setLastExport(at: Long) {
            backup.value = backup.value.copy(lastExportAt = at, snoozedUntil = null)
        }

        override suspend fun snoozeBackupReminder(until: Long) {
            backup.value = backup.value.copy(snoozedUntil = until)
        }
    }

    private class Backups(var data: Boolean) : BackupRepository {
        val imports = mutableListOf<Pair<BackupContent, ImportMode>>()

        override suspend fun export(): String = "{export}"

        override suspend fun hasData(): Boolean = data

        override suspend fun import(content: BackupContent, mode: ImportMode): ImportResult {
            imports += content to mode
            return ImportResult(gamesAdded = content.games.size, gamesSkipped = 0, playersAdded = 0)
        }
    }

    private class Files(private val content: Map<String, String>) : BackupFileStore {
        val written = mutableMapOf<String, String>()

        override fun fileName(now: Long) = "papayoo.json"

        override suspend fun write(uri: String, text: String) {
            if (uri == "refused") throw BackupFileException("refusé")
            written[uri] = text
        }

        override suspend fun read(uri: String): String = content[uri] ?: throw BackupFileException("absent")

        override suspend fun shareable(text: String, name: String) = "content://share/$name"
    }

    private val settings = Settings()

    private fun viewModel(backups: Backups, files: Files = Files(mapOf("file" to fileText, "bad" to "?"))) =
        BackupViewModel(FakeGameRepository(initialGames = listOf(game)), backups, settings, files) { 42L }

    @Test
    fun `exporting writes the file and records the date`() = runTest {
        val files = Files(emptyMap())
        val vm = viewModel(Backups(data = true), files)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.exportTo("folder/file")
        assertEquals("{export}", files.written["folder/file"])
        assertEquals(42L, settings.backup.value.lastExportAt)
        assertEquals(BackupMessage.Exported, vm.uiState.value.message)

        vm.messageShown()
        vm.exportTo("refused")
        assertEquals(BackupMessage.ExportFailed, vm.uiState.value.message)
    }

    @Test
    fun `sharing prepares a copy and records the date`() = runTest {
        val vm = viewModel(Backups(data = true))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.share()
        assertEquals("content://share/papayoo.json", vm.uiState.value.shareUri)
        assertEquals(42L, settings.backup.value.lastExportAt)
        vm.onShared()
        assertNull(vm.uiState.value.shareUri)
    }

    @Test
    fun `importing into an empty app merges directly`() = runTest {
        val backups = Backups(data = false)
        val vm = viewModel(backups)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.importFrom("file")
        assertEquals(ImportMode.MERGE, backups.imports.single().second)
        assertEquals(BackupMessage.Imported(ImportResult(1, 0, 0)), vm.uiState.value.message)
    }

    @Test
    fun `importing over existing data asks to merge or replace`() = runTest {
        val backups = Backups(data = true)
        val vm = viewModel(backups)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.importFrom("file")
        assertEquals(1, vm.uiState.value.importRequest?.games)
        assertTrue(backups.imports.isEmpty())
        vm.confirmImport(ImportMode.REPLACE)
        assertEquals(ImportMode.REPLACE, backups.imports.single().second)
        assertNull(vm.uiState.value.importRequest)
    }

    @Test
    fun `unreadable or invalid files are reported`() = runTest {
        val vm = viewModel(Backups(data = true))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.importFrom("bad")
        assertEquals(BackupMessage.ImportFailed(BackupError.NOT_A_BACKUP), vm.uiState.value.message)
        vm.messageShown()
        vm.importFrom("missing")
        assertEquals(BackupMessage.ImportFailed(null), vm.uiState.value.message)
    }

    @Test
    fun `later postpones the reminder`() = runTest {
        val vm = viewModel(Backups(data = true))
        vm.snoozeReminder()
        assertEquals(42L + 7 * 86_400_000L, settings.backup.value.snoozedUntil)
    }
}
