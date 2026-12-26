package com.leclaude.papayooreloaded.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.history_duplicate
import com.leclaude.papayooreloaded.resources.history_resume
import com.leclaude.papayooreloaded.ui.components.ActionButton
import com.leclaude.papayooreloaded.ui.components.SecondaryButton
import org.jetbrains.compose.resources.stringResource

/** « Reprendre » et « Dupliquer », sur une carte de l'historique et sur l'écran d'une partie terminée. */
@Composable
internal fun ReplayButtons(onResume: () -> Unit, onDuplicate: () -> Unit, modifier: Modifier = Modifier) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        ActionButton(stringResource(Res.string.history_resume), onClick = onResume, modifier = Modifier.weight(1f))
        SecondaryButton(
            stringResource(Res.string.history_duplicate),
            onClick = onDuplicate,
            modifier = Modifier.weight(1f),
        )
    }
}
