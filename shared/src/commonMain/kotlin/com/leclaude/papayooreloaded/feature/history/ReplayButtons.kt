package com.leclaude.papayooreloaded.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.history_duplicate
import com.leclaude.papayooreloaded.resources.history_resume
import org.jetbrains.compose.resources.stringResource

/** « Reprendre » et « Dupliquer », sur une carte de l'historique et sur l'écran d'une partie terminée. */
@Composable
internal fun ReplayButtons(onResume: () -> Unit, onDuplicate: () -> Unit, modifier: Modifier = Modifier) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        Button(
            onClick = onResume,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 44.dp),
        ) { Text(stringResource(Res.string.history_resume)) }
        OutlinedButton(
            onClick = onDuplicate,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 44.dp),
        ) { Text(stringResource(Res.string.history_duplicate)) }
    }
}
