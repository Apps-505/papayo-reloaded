package com.leclaude.papayooreloaded.feature.newgame

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.ic_cards
import com.leclaude.papayooreloaded.resources.new_game_dealer_button
import com.leclaude.papayooreloaded.resources.new_game_dealer_first
import com.leclaude.papayooreloaded.resources.new_game_dealer_hint
import com.leclaude.papayooreloaded.resources.new_game_dealer_missing
import com.leclaude.papayooreloaded.resources.new_game_dealer_title
import com.leclaude.papayooreloaded.resources.rotation_clockwise
import com.leclaude.papayooreloaded.resources.rotation_counterclockwise
import com.leclaude.papayooreloaded.ui.components.ChoiceRow
import com.leclaude.papayooreloaded.ui.components.SectionTitle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Choix du donneur : un seul joueur sélectionné (comportement de bouton radio).
 * [description] : texte lu par TalkBack (par défaut « Premier donneur : … »).
 */
@Composable
internal fun DealerButton(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    description: String = stringResource(Res.string.new_game_dealer_button, name),
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = description
            role = Role.RadioButton
            this.selected = selected
        },
    ) {
        Icon(
            painterResource(Res.drawable.ic_cards),
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Premier donneur choisi et sens de rotation de la distribution. */
@Composable
internal fun DealingSection(dealerName: String?, rotation: DealerRotation, onRotation: (DealerRotation) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(Res.string.new_game_dealer_title))
        Text(
            text = dealerName?.let { stringResource(Res.string.new_game_dealer_first, it) }
                ?: stringResource(Res.string.new_game_dealer_missing),
            style = MaterialTheme.typography.labelLarge,
            color = if (dealerName == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(Res.string.new_game_dealer_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ChoiceRow(
            options = listOf(
                DealerRotation.CLOCKWISE to stringResource(Res.string.rotation_clockwise),
                DealerRotation.COUNTERCLOCKWISE to stringResource(Res.string.rotation_counterclockwise),
            ),
            selected = rotation,
            onSelect = onRotation,
        )
    }
}
