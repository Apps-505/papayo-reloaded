package com.leclaude.papayooreloaded.feature.newgame

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.action_add
import com.leclaude.papayooreloaded.resources.action_cancel
import com.leclaude.papayooreloaded.resources.new_game_name_blank
import com.leclaude.papayooreloaded.resources.new_game_name_taken
import com.leclaude.papayooreloaded.resources.new_game_new_player
import com.leclaude.papayooreloaded.resources.new_game_player_name
import org.jetbrains.compose.resources.stringResource

/** Fenêtre de création d'un joueur ; le joueur créé est placé à la table. */
@Composable
fun NewPlayerDialog(error: NameError?, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    val message = when (error) {
        null -> null
        NameError.Blank -> stringResource(Res.string.new_game_name_blank)
        is NameError.Taken -> stringResource(Res.string.new_game_name_taken, error.name)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.new_game_new_player)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(Res.string.new_game_player_name)) },
                isError = message != null,
                supportingText = message?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }) { Text(stringResource(Res.string.action_add)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_cancel)) }
        },
    )
}
