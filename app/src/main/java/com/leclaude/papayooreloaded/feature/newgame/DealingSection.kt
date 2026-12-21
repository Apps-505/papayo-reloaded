package com.leclaude.papayooreloaded.feature.newgame

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.leclaude.papayooreloaded.R
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.ui.components.ChoiceRow
import com.leclaude.papayooreloaded.ui.components.SectionTitle

/** Choix du premier donneur : un seul joueur sélectionné (comportement de bouton radio). */
@Composable
internal fun DealerButton(name: String, selected: Boolean, onClick: () -> Unit) {
    val description = stringResource(R.string.new_game_dealer_button, name)
    IconButton(
        onClick = onClick,
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = description
            role = Role.RadioButton
            this.selected = selected
        },
    ) {
        Icon(
            painterResource(R.drawable.ic_cards),
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Premier donneur choisi et sens de rotation de la distribution. */
@Composable
internal fun DealingSection(dealerName: String?, rotation: DealerRotation, onRotation: (DealerRotation) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(R.string.new_game_dealer_title))
        Text(
            text = dealerName?.let { stringResource(R.string.new_game_dealer_first, it) }
                ?: stringResource(R.string.new_game_dealer_missing),
            style = MaterialTheme.typography.labelLarge,
            color = if (dealerName == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.new_game_dealer_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ChoiceRow(
            options = listOf(
                DealerRotation.CLOCKWISE to stringResource(R.string.rotation_clockwise),
                DealerRotation.COUNTERCLOCKWISE to stringResource(R.string.rotation_counterclockwise),
            ),
            selected = rotation,
            onSelect = onRotation,
        )
    }
}
