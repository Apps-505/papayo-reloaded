package com.leclaude.papayooreloaded.feature.home

import androidx.compose.runtime.Composable

/**
 * Accès aux fichiers propres à la plateforme : choisir où enregistrer une sauvegarde, choisir un fichier à importer,
 * partager une copie.
 */
class BackupLaunchers(
    val exportTo: (suggestedName: String) -> Unit,
    val import: () -> Unit,
    val share: (uri: String, title: String) -> Unit,
)

/** [onExportTarget] et [onImportSource] reçoivent l'adresse du fichier choisi. */
@Composable
expect fun rememberBackupLaunchers(onExportTarget: (String) -> Unit, onImportSource: (String) -> Unit): BackupLaunchers
