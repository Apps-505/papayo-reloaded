package com.leclaude.papayooreloaded.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.dealer
import com.leclaude.papayooreloaded.resources.game_dealer
import com.leclaude.papayooreloaded.resources.ic_dealer
import com.leclaude.papayooreloaded.resources.ic_dealer_outline
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Cartes en éventail : pleines et orange pour le donneur, en contour pour les autres. */
@Composable
fun DealerIcon(selected: Boolean, modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(if (selected) Res.drawable.ic_dealer else Res.drawable.ic_dealer_outline),
        contentDescription = null,
        tint = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

/** « Donneur : Paul », précédé de l'icône du donneur. */
@Composable
fun DealerLine(name: String, modifier: Modifier = Modifier) {
    DealerText(stringResource(Res.string.game_dealer, name), selected = true, modifier = modifier)
}

/** Mode d'emploi du choix du donneur, précédé de l'icône à toucher. */
@Composable
fun DealerHint(text: String, modifier: Modifier = Modifier) {
    DealerText(text, selected = false, modifier = modifier)
}

@Composable
private fun DealerText(text: String, selected: Boolean, modifier: Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        DealerIcon(selected, Modifier.size(20.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Nom d'un joueur à table, avec la mention « Donneur » s'il distribue. */
@Composable
fun SeatName(name: String, isDealer: Boolean, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = name, style = MaterialTheme.typography.bodyLarge)
        if (isDealer) {
            Text(
                text = stringResource(Res.string.dealer),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}
