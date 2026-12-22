@file:OptIn(ExperimentalWasmJsInterop::class)

package com.leclaude.papayooreloaded.platform

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.await
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Version web : sauvegarde automatique si le navigateur sait réécrire un fichier, installation, mise à jour. */
class WebPlatformFeatures(private val scope: CoroutineScope = MainScope()) : PlatformFeatures {

    override val backupMode: BackupMode = if (papayooWeb.canAutoSave()) BackupMode.AUTO else BackupMode.PROPOSE

    private val install = MutableStateFlow(option(papayooWeb.installOption()))
    override val installOption: StateFlow<InstallOption> = install.asStateFlow()

    private val protected = MutableStateFlow<Boolean?>(null)
    override val storageProtected: StateFlow<Boolean?> = protected.asStateFlow()

    private val update = MutableStateFlow(false)
    override val updateAvailable: StateFlow<Boolean> = update.asStateFlow()

    init {
        scope.launch {
            while (true) install.value = option(papayooWeb.nextInstallOption().await<JsString>().toString())
        }
        scope.launch { update.value = papayooWeb.waitForUpdate().await<JsBoolean>().toBoolean() }
        scope.launch {
            protected.value = when (papayooWeb.persist().await<JsString>().toString()) {
                "yes" -> true
                "no" -> false
                else -> null
            }
        }
    }

    override fun install() {
        scope.launch { papayooWeb.install().await<JsAny?>() }
    }

    override fun applyUpdate() = papayooWeb.applyUpdate()

    private fun option(value: String): InstallOption = when (value) {
        "prompt" -> InstallOption.PROMPT
        "ios" -> InstallOption.IOS_INSTRUCTIONS
        else -> InstallOption.NONE
    }
}
