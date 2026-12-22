package com.leclaude.papayooreloaded.screenshots

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.feature.backup.EndOfGamePrompt
import com.leclaude.papayooreloaded.feature.backup.EndOfGamePromptDialog
import com.leclaude.papayooreloaded.feature.home.AboutDialog
import com.leclaude.papayooreloaded.feature.home.BackupUiState
import com.leclaude.papayooreloaded.feature.home.HomeScreen
import com.leclaude.papayooreloaded.feature.home.HomeUiState
import com.leclaude.papayooreloaded.feature.home.IosInstallDialog
import com.leclaude.papayooreloaded.ui.components.UpdateBanner
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Lot 3 : restauration, stockage, sauvegarde de fin de partie, installation, mise à jour, À propos. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h891dp-xxhdpi")
class BackupScreenshotTest : ScreenshotTest() {

    @Test
    fun restoreOfferAndStorageWarning() = capture("home_restore") {
        HomeScreen(
            HomeUiState(loading = false),
            onNewGame = {},
            onThemeMode = {},
            backup = BackupUiState(restoreOffer = true, storageWarning = true),
        )
    }

    @Test
    fun chooseAutomaticFile() = capture("end_backup_choose", screen = true) {
        EndOfGamePromptDialog(EndOfGamePrompt.CHOOSE_FILE)
    }

    @Test
    fun permission() = capture("end_backup_permission", screen = true) {
        EndOfGamePromptDialog(EndOfGamePrompt.PERMISSION)
    }

    @Test
    fun failed() = capture("end_backup_failed", screen = true, darkTheme = true) {
        EndOfGamePromptDialog(EndOfGamePrompt.FAILED)
    }

    @Test
    fun propose() = capture("end_backup_propose", screen = true) {
        EndOfGamePromptDialog(EndOfGamePrompt.PROPOSE)
    }

    @Test
    fun about() = capture("about", screen = true) { AboutDialog(onDismiss = {}) }

    @Test
    fun iosInstall() = capture("install_ios", screen = true) { IosInstallDialog(onDismiss = {}) }

    @Test
    fun updateBanner() = capture("update_banner") { UpdateBanner(onReload = {}, onClose = {}) }
}
