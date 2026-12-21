package com.leclaude.papayooreloaded.feature.round

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.rules.BetOutcome
import com.leclaude.papayooreloaded.domain.rules.PapayooDeck
import com.leclaude.papayooreloaded.domain.rules.RoundError
import com.leclaude.papayooreloaded.feature.game.signed
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.entry_all_assigned
import com.leclaude.papayooreloaded.resources.entry_detail_hint
import com.leclaude.papayooreloaded.resources.entry_detail_title
import com.leclaude.papayooreloaded.resources.entry_papayoo_button
import com.leclaude.papayooreloaded.resources.entry_papayoo_missing
import com.leclaude.papayooreloaded.resources.entry_payoo_item
import com.leclaude.papayooreloaded.resources.entry_unassigned
import com.leclaude.papayooreloaded.ui.components.PlayerAvatar
import com.leclaude.papayooreloaded.ui.theme.ScoreTextStyle
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Saisie détaillée : on coche les Payoos du joueur affiché et on lui attribue le Papayoo. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DetailCard(entry: RoundEntryUi, actions: RoundEntryActions) {
    val form = entry.form
    val player = form.detailPlayer ?: return
    val points = form.tally.trickPoints(entry.seats.map { it.id })
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                entry.seats.forEach { seat ->
                    FilterChip(
                        selected = seat.id == player,
                        onClick = { actions.onDetailPlayer(seat.id) },
                        label = { Text("${seat.name} · ${points[seat.id] ?: 0}") },
                    )
                }
            }
            val name = entry.seats.firstOrNull { it.id == player }?.name.orEmpty()
            Text(stringResource(Res.string.entry_detail_title, name), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(Res.string.entry_detail_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (payoo in PapayooDeck.PAYOO_MIN..PapayooDeck.PAYOO_MAX) {
                    PayooButton(
                        payoo = payoo,
                        checked = payoo in form.payoos[player].orEmpty(),
                        enabled = !RoundEntryLogic.isTakenByOther(form, player, payoo),
                        onToggle = { actions.onTogglePayoo(payoo) },
                    )
                }
            }
            PapayooToggle(entry, checked = form.detailPapayooHolder == player, onToggle = actions.onToggleDetailPapayoo)
            val unassigned = form.tally.unassignedPayoos.size
            Text(
                text = when {
                    unassigned > 0 -> pluralStringResource(Res.plurals.entry_unassigned, unassigned, unassigned)
                    form.detailPapayooHolder == null -> stringResource(Res.string.entry_papayoo_missing)
                    else -> stringResource(Res.string.entry_all_assigned)
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (form.tally.isComplete) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun PayooButton(payoo: Int, checked: Boolean, enabled: Boolean, onToggle: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val description = stringResource(Res.string.entry_payoo_item, payoo)
    Surface(
        modifier = Modifier
            .size(width = PAYOO_BUTTON_WIDTH.dp, height = PAYOO_BUTTON_HEIGHT.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = description },
        shape = RoundedCornerShape(10.dp),
        color = when {
            checked -> colors.primary
            enabled -> colors.surface
            else -> colors.surfaceContainerHighest
        },
        border = BorderStroke(1.dp, if (checked) colors.primary else colors.outlineVariant),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = payoo.toString(),
                style = ScoreTextStyle.copy(fontSize = 17.sp),
                color = when {
                    checked -> colors.onPrimary
                    enabled -> colors.onSurface
                    else -> colors.outline
                },
            )
        }
    }
}

@Composable
private fun PapayooToggle(entry: RoundEntryUi, checked: Boolean, onToggle: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val suit = entry.papayooSuit?.let { " · 7 ${suitSymbol(it)}" }.orEmpty()
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() }),
        shape = RoundedCornerShape(12.dp),
        color = if (checked) colors.secondaryContainer else colors.surface,
        border = BorderStroke(if (checked) 2.dp else 1.dp, if (checked) colors.secondary else colors.outlineVariant),
    ) {
        Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(stringResource(Res.string.entry_papayoo_button) + suit, style = MaterialTheme.typography.titleSmall)
        }
    }
}

private const val PAYOO_BUTTON_WIDTH = 56
private const val PAYOO_BUTTON_HEIGHT = 48
