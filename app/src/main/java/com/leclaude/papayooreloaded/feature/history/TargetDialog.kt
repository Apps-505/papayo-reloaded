package com.leclaude.papayooreloaded.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.leclaude.papayooreloaded.R

/** Choix de la cible pour reprendre ou dupliquer : actuelle (si valable), +50, +100, +250 ou libre. */
@Composable
fun TargetDialog(request: TargetRequest, onConfirm: (Int) -> Unit, onDismiss: () -> Unit) {
    val choices = TargetChoices.of(request)
    var selected by rememberSaveable(request) { mutableStateOf(TargetChoices.default(request)) }
    var other by rememberSaveable(request) { mutableStateOf("") }
    val target = if (selected == null) TargetChoices.parse(other, request) else selected
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (request.action ==
                        TargetAction.RESUME
                    ) {
                        R.string.target_resume_title
                    } else {
                        R.string.target_duplicate_title
                    },
                ),
            )
        },
        text = {
            TargetChoicesContent(request, choices, selected, other, target, onSelect = { selected = it }, onOther = {
                other =
                    it
            })
        },
        confirmButton = {
            TextButton(onClick = { target?.let(onConfirm) }, enabled = target != null) {
                Text(
                    stringResource(
                        if (request.action ==
                            TargetAction.RESUME
                        ) {
                            R.string.history_resume
                        } else {
                            R.string.history_duplicate
                        },
                    ),
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Suppress("LongParameterList")
@Composable
private fun TargetChoicesContent(
    request: TargetRequest,
    choices: List<TargetChoices.Choice>,
    selected: Int?,
    other: String,
    target: Int?,
    onSelect: (Int?) -> Unit,
    onOther: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.selectableGroup()) {
        Text(
            text = stringResource(R.string.target_minimum, request.minimumTarget),
            style = MaterialTheme.typography.bodyMedium,
        )
        choices.forEach { choice ->
            val label = if (choice.step == 0) {
                stringResource(R.string.target_keep, choice.target)
            } else {
                stringResource(R.string.target_step, choice.target, choice.step)
            }
            ChoiceLine(label, selected = selected == choice.target, enabled = choice.valid) { onSelect(choice.target) }
        }
        ChoiceLine(stringResource(R.string.target_other), selected = selected == null, enabled = true) {
            onSelect(null)
        }
        if (selected == null) {
            OutlinedTextField(
                value = other,
                onValueChange = { onOther(it.filter(Char::isDigit).take(TARGET_DIGITS)) },
                label = { Text(stringResource(R.string.target_other_label)) },
                isError = other.isNotEmpty() && target == null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ChoiceLine(label: String, selected: Boolean, enabled: Boolean, onSelect: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect),
    ) {
        RadioButton(selected = selected, onClick = null, enabled = enabled)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private const val TARGET_DIGITS = 4
