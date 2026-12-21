package com.leclaude.papayooreloaded.feature.home

import androidx.compose.runtime.Composable

/** Fichiers dans le navigateur : téléchargement, choix de fichier et partage arrivent au lot 3. */
@Composable
actual fun rememberBackupLaunchers(
    onExportTarget: (String) -> Unit,
    onImportSource: (String) -> Unit,
): BackupLaunchers = BackupLaunchers(exportTo = {}, import = {}, share = { _, _ -> })
