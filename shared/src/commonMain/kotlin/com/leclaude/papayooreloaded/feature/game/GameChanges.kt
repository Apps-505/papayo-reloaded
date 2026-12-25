package com.leclaude.papayooreloaded.feature.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.feature.history.variantLabel
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.change_arrival
import com.leclaude.papayooreloaded.resources.change_before_round
import com.leclaude.papayooreloaded.resources.change_dealer
import com.leclaude.papayooreloaded.resources.change_departure
import com.leclaude.papayooreloaded.resources.change_seating
import com.leclaude.papayooreloaded.resources.change_target
import com.leclaude.papayooreloaded.resources.change_variants
import com.leclaude.papayooreloaded.resources.change_variants_none
import com.leclaude.papayooreloaded.resources.game_departed
import com.leclaude.papayooreloaded.resources.game_departed_row
import com.leclaude.papayooreloaded.resources.rotation_clockwise
import com.leclaude.papayooreloaded.resources.rotation_counterclockwise
import com.leclaude.papayooreloaded.ui.components.PlayerAvatar
import org.jetbrains.compose.resources.stringResource

/** Changement de paramètres, affiché dans le tableau avant sa manche. */
@Composable
internal fun ChangeLine(change: ChangeRow) {
    HorizontalDivider()
    Text(
        text = stringResource(Res.string.change_before_round, change.beforeRound) + " : " +
            change.items.map { changeText(it) }.joinToString(" ; "),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(vertical = 6.dp),
    )
}

@Composable
private fun changeText(item: ChangeItem): String = when (item) {
    is ChangeItem.Target -> stringResource(Res.string.change_target, item.from, item.to)

    is ChangeItem.Arrival -> stringResource(Res.string.change_arrival, item.name, item.score)

    is ChangeItem.Departure -> stringResource(Res.string.change_departure, item.name)

    ChangeItem.Seating -> stringResource(Res.string.change_seating)

    is ChangeItem.Variants -> if (item.tags.isEmpty()) {
        stringResource(Res.string.change_variants_none)
    } else {
        stringResource(Res.string.change_variants, item.tags.map { variantLabel(it) }.joinToString(", "))
    }

    is ChangeItem.Dealer -> stringResource(Res.string.change_dealer, item.name)

    is ChangeItem.Rotation -> stringResource(
        when (item.rotation) {
            DealerRotation.CLOCKWISE -> Res.string.rotation_clockwise
            DealerRotation.COUNTERCLOCKWISE -> Res.string.rotation_counterclockwise
        },
    )
}

/** Joueurs partis en cours de partie : hors classement, avec leur score au départ. */
@Composable
internal fun DepartedCard(departed: List<DepartedRow>) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(Res.string.game_departed), style = MaterialTheme.typography.labelLarge)
            departed.forEach { row ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PlayerAvatar(row.name, row.colorIndex, size = 32.dp)
                    Text(
                        text = stringResource(Res.string.game_departed_row, row.name, row.total),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
