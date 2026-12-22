package com.leclaude.papayooreloaded.testing

import com.leclaude.papayooreloaded.platform.BackupMode
import com.leclaude.papayooreloaded.platform.InstallOption
import com.leclaude.papayooreloaded.platform.PlatformFeatures
import kotlinx.coroutines.flow.MutableStateFlow

/** Plateforme simulée : mode de sauvegarde au choix, états modifiables par le test. */
class FakePlatformFeatures(override val backupMode: BackupMode = BackupMode.AUTO) : PlatformFeatures {
    override val installOption = MutableStateFlow(InstallOption.NONE)
    override val storageProtected = MutableStateFlow<Boolean?>(null)
    override val updateAvailable = MutableStateFlow(false)
    var installs = 0
    var updates = 0

    override fun install() {
        installs++
    }

    override fun applyUpdate() {
        updates++
    }
}
