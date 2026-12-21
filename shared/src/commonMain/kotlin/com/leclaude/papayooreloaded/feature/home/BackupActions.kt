package com.leclaude.papayooreloaded.feature.home

import com.leclaude.papayooreloaded.data.backup.ImportMode

/** Actions de sauvegarde de l'accueil. */
data class BackupActions(
    val onExportToFolder: () -> Unit = {},
    val onShare: () -> Unit = {},
    val onImport: () -> Unit = {},
    val onSnooze: () -> Unit = {},
    val onConfirmImport: (ImportMode) -> Unit = {},
    val onDismissImport: () -> Unit = {},
    val onMessageShown: () -> Unit = {},
)
