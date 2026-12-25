package com.leclaude.papayooreloaded.feature.newgame

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.action_cancel
import com.leclaude.papayooreloaded.resources.action_ok
import com.leclaude.papayooreloaded.resources.new_game_target
import com.leclaude.papayooreloaded.resources.new_game_target_error
import com.leclaude.papayooreloaded.resources.new_game_target_hint
import com.leclaude.papayooreloaded.resources.new_game_target_other
import com.leclaude.papayooreloaded.resources.new_game_target_points
import com.leclaude.papayooreloaded.ui.components.SectionTitle
import com.leclaude.papayooreloaded.ui.components.digitsOnly
import com.leclaude.papayooreloaded.ui.components.numberKeyboard
import org.jetbrains.compose.resources.stringResource

/** Score cible : valeurs courantes ou valeur libre. */
@Composable
fun TargetSection(target: Int, onTarget: (Int) -> Unit, modifier: Modifier = Modifier) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    val isCustom = target !in NewGameUiState.TARGET_PRESETS
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(Res.string.new_game_target))
        Row(modifier = Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NewGameUiState.TARGET_PRESETS.forEach { preset ->
                TargetOption(
                    label = preset.toString(),
                    selected = preset == target,
                    onClick = { onTarget(preset) },
                    modifier = Modifier.weight(1f),
                )
            }
            TargetOption(
                label = if (isCustom) target.toString() else stringResource(Res.string.new_game_target_other),
                selected = isCustom,
                onClick = { showDialog = true },
                modifier = Modifier.weight(1f),
            )
        }
        Text(
            text = stringResource(Res.string.new_game_target_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    if (showDialog) {
        TargetDialog(
            initial = target,
            onConfirm = {
                onTarget(it)
                showDialog = false
            },
            onDismiss = { showDialog = false },
        )
    }
}

@Composable
private fun TargetOption(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = label, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun TargetDialog(initial: Int, onConfirm: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(initial.toString()) }
    val parsed = NewGameUiState.parseTarget(text)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.new_game_target)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = digitsOnly(it, MAX_TARGET_DIGITS) },
                label = { Text(stringResource(Res.string.new_game_target_points)) },
                isError = parsed == null,
                supportingText = if (parsed == null) {
                    { Text(stringResource(Res.string.new_game_target_error)) }
                } else {
                    null
                },
                singleLine = true,
                keyboardOptions = numberKeyboard,
            )
        },
        confirmButton = {
            TextButton(onClick = { parsed?.let(onConfirm) }, enabled = parsed != null) {
                Text(stringResource(Res.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_cancel)) }
        },
    )
}

private const val MAX_TARGET_DIGITS = 4
