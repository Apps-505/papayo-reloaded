package com.leclaude.papayooreloaded.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leclaude.papayooreloaded.data.backup.BackupError
import com.leclaude.papayooreloaded.data.backup.BackupReminder
import com.leclaude.papayooreloaded.data.backup.ImportMode
import com.leclaude.papayooreloaded.data.settings.ThemeMode
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.action_cancel
import com.leclaude.papayooreloaded.resources.backup_export
import com.leclaude.papayooreloaded.resources.backup_export_failed
import com.leclaude.papayooreloaded.resources.backup_export_folder
import com.leclaude.papayooreloaded.resources.backup_exported
import com.leclaude.papayooreloaded.resources.backup_import
import com.leclaude.papayooreloaded.resources.backup_import_choice
import com.leclaude.papayooreloaded.resources.backup_import_invalid
import com.leclaude.papayooreloaded.resources.backup_import_newer
import com.leclaude.papayooreloaded.resources.backup_import_not_backup
import com.leclaude.papayooreloaded.resources.backup_import_title
import com.leclaude.papayooreloaded.resources.backup_import_unreadable
import com.leclaude.papayooreloaded.resources.backup_imported
import com.leclaude.papayooreloaded.resources.backup_later
import com.leclaude.papayooreloaded.resources.backup_merge
import com.leclaude.papayooreloaded.resources.backup_reminder_days
import com.leclaude.papayooreloaded.resources.backup_reminder_never
import com.leclaude.papayooreloaded.resources.backup_reminder_text
import com.leclaude.papayooreloaded.resources.backup_replace
import com.leclaude.papayooreloaded.resources.backup_share
import com.leclaude.papayooreloaded.resources.backup_skipped
import com.leclaude.papayooreloaded.resources.home_menu
import com.leclaude.papayooreloaded.resources.ic_more
import com.leclaude.papayooreloaded.resources.theme_dark
import com.leclaude.papayooreloaded.resources.theme_light
import com.leclaude.papayooreloaded.resources.theme_menu
import com.leclaude.papayooreloaded.resources.theme_system
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Menu ⋮ de l'accueil : thème, export (dossier ou partage), import. */
@Composable
internal fun HomeMenu(theme: ThemeMode, onTheme: (ThemeMode) -> Unit, busy: Boolean, actions: BackupActions) {
    var expanded by remember { mutableStateOf(false) }
    fun close(action: () -> Unit) {
        expanded = false
        action()
    }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(painterResource(Res.drawable.ic_more), contentDescription = stringResource(Res.string.home_menu))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Text(
                text = stringResource(Res.string.theme_menu),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
            listOf(
                ThemeMode.SYSTEM to Res.string.theme_system,
                ThemeMode.LIGHT to Res.string.theme_light,
                ThemeMode.DARK to Res.string.theme_dark,
            ).forEach { (mode, label) ->
                DropdownMenuItem(
                    text = { Text(stringResource(label)) },
                    leadingIcon = { RadioButton(selected = mode == theme, onClick = null) },
                    onClick = { close { onTheme(mode) } },
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.backup_export_folder)) },
                enabled = !busy,
                onClick = { close(actions.onExportToFolder) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.backup_share)) },
                enabled = !busy,
                onClick = { close(actions.onShare) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.backup_import)) },
                enabled = !busy,
                onClick = { close(actions.onImport) },
            )
        }
    }
}

/** Bandeau de rappel : exporter maintenant, ou plus tard. */
@Composable
internal fun BackupBanner(reminder: BackupReminder.Reminder, busy: Boolean, actions: BackupActions) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = reminder.daysSinceExport?.let {
                    pluralStringResource(Res.plurals.backup_reminder_days, it, it)
                } ?: stringResource(Res.string.backup_reminder_never),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(stringResource(Res.string.backup_reminder_text), style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = actions.onExportToFolder, enabled = !busy) {
                    Text(stringResource(Res.string.backup_export))
                }
                TextButton(onClick = actions.onSnooze) { Text(stringResource(Res.string.backup_later)) }
            }
        }
    }
}

/** Fichier valable et données déjà présentes : fusionner ou remplacer. */
@Composable
internal fun ImportDialog(request: ImportRequest, actions: BackupActions) {
    AlertDialog(
        onDismissRequest = actions.onDismissImport,
        title = { Text(pluralStringResource(Res.plurals.backup_import_title, request.games, request.games)) },
        text = { Text(stringResource(Res.string.backup_import_choice)) },
        confirmButton = {
            Row {
                TextButton(
                    onClick = { actions.onConfirmImport(ImportMode.REPLACE) },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(Res.string.backup_replace)) }
                TextButton(onClick = { actions.onConfirmImport(ImportMode.MERGE) }) {
                    Text(stringResource(Res.string.backup_merge))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = actions.onDismissImport) { Text(stringResource(Res.string.action_cancel)) }
        },
    )
}

/** Texte du message de fin d'export ou d'import. */
@Composable
internal fun backupMessageText(message: BackupMessage): String = when (message) {
    BackupMessage.Exported -> stringResource(Res.string.backup_exported)

    BackupMessage.ExportFailed -> stringResource(Res.string.backup_export_failed)

    is BackupMessage.Imported -> {
        val result = message.result
        buildList {
            add(pluralStringResource(Res.plurals.backup_imported, result.gamesAdded, result.gamesAdded))
            if (result.gamesSkipped > 0) {
                add(pluralStringResource(Res.plurals.backup_skipped, result.gamesSkipped, result.gamesSkipped))
            }
        }.joinToString(" · ")
    }

    is BackupMessage.ImportFailed -> stringResource(
        when (message.error) {
            null -> Res.string.backup_import_unreadable
            BackupError.NOT_A_BACKUP -> Res.string.backup_import_not_backup
            BackupError.NEWER_VERSION -> Res.string.backup_import_newer
            BackupError.INVALID_CONTENT -> Res.string.backup_import_invalid
        },
    )
}
