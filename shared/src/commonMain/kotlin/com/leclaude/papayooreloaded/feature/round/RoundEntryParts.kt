package com.leclaude.papayooreloaded.feature.round

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.rules.BetOutcome
import com.leclaude.papayooreloaded.domain.rules.PapayooDeck
import com.leclaude.papayooreloaded.domain.rules.RoundError
import com.leclaude.papayooreloaded.feature.game.signed
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.entry_accept_suggestion
import com.leclaude.papayooreloaded.resources.entry_bet_lost
import com.leclaude.papayooreloaded.resources.entry_bet_won
import com.leclaude.papayooreloaded.resources.entry_bets_hint
import com.leclaude.papayooreloaded.resources.entry_bets_title
import com.leclaude.papayooreloaded.resources.entry_error_bet
import com.leclaude.papayooreloaded.resources.entry_error_holder
import com.leclaude.papayooreloaded.resources.entry_error_negative
import com.leclaude.papayooreloaded.resources.entry_error_payoo_one
import com.leclaude.papayooreloaded.resources.entry_grand_slam
import com.leclaude.papayooreloaded.resources.entry_papayoo
import com.leclaude.papayooreloaded.resources.entry_payoo_one
import com.leclaude.papayooreloaded.resources.entry_payoo_one_bonus
import com.leclaude.papayooreloaded.resources.entry_points_label
import com.leclaude.papayooreloaded.resources.entry_result_label
import com.leclaude.papayooreloaded.resources.entry_who_took
import com.leclaude.papayooreloaded.ui.components.PlayerAvatar
import com.leclaude.papayooreloaded.ui.components.numberKeyboard
import com.leclaude.papayooreloaded.ui.theme.ScoreTextStyle
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Message d'une erreur de saisie, ou null si elle n'a pas à être montrée (le total l'indique déjà). */
@Composable
internal fun errorMessage(error: RoundError, names: Map<PlayerId, String>): String? = when (error) {
    RoundError.PayooOneHolderMissing -> stringResource(Res.string.entry_error_payoo_one)
    is RoundError.HolderWithoutPoints -> stringResource(Res.string.entry_error_holder, names[error.player].orEmpty())
    is RoundError.NegativePoints -> stringResource(Res.string.entry_error_negative)
    is RoundError.InvalidBet -> stringResource(Res.string.entry_error_bet, names[error.player].orEmpty())
    else -> null
}

/** Détail du résultat d'un joueur : pari, bonus du Payoo 1, Grand Chelem. */
@Composable
private fun playerNote(entry: RoundEntryUi, player: PlayerId): String {
    val score = entry.evaluation.score ?: return ""
    val result = score.players.getValue(player)
    return buildList {
        if (score.grandSlam == player) add(stringResource(Res.string.entry_grand_slam))
        when (val bet = result.bet) {
            is BetOutcome.Won -> add(stringResource(Res.string.entry_bet_won, bet.announced))
            is BetOutcome.Lost -> add(stringResource(Res.string.entry_bet_lost, bet.announced, bet.penalty))
            null -> Unit
        }
        if (result.payooOneBonus != 0) add(stringResource(Res.string.entry_payoo_one_bonus))
    }.joinToString(" · ")
}

@Composable
internal fun TotalsCard(entry: RoundEntryUi, onTotal: (PlayerId, String) -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(Res.string.entry_points_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(Res.string.entry_result_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            entry.seats.forEach { seat ->
                Row(
                    modifier = Modifier.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PlayerAvatar(seat.name, seat.colorIndex)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(seat.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = playerNote(entry, seat.id),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TotalField(
                        name = seat.name,
                        value = entry.form.totals[seat.id].orEmpty(),
                        suggestion = entry.evaluation.suggestions[seat.id],
                        onValue = { onTotal(seat.id, it) },
                    )
                    ResultText(entry, seat.id)
                }
            }
        }
    }
}

/** Points d'un joueur ; [suggestion] s'affiche en gris dans la case vide, et un appui la valide. */
@Composable
private fun TotalField(name: String, value: String, suggestion: Int?, onValue: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = value,
            onValueChange = onValue,
            singleLine = true,
            // Toujours présent, même vide : ajouté après coup, le texte gris resterait invisible.
            placeholder = { Text(suggestion?.toString().orEmpty()) },
            keyboardOptions = numberKeyboard,
            modifier = Modifier
                .width(FIELD_WIDTH.dp)
                .onFocusChanged { focused = it.isFocused }
                .semantics { contentDescription = name },
        )
        // Case en cours de saisie : on laisse taper, sans valider la proposition.
        if (suggestion != null && !focused) {
            val description = stringResource(Res.string.entry_accept_suggestion, name, suggestion)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(OutlinedTextFieldDefaults.shape)
                    .clickable(role = Role.Button) {
                        focusManager.clearFocus()
                        onValue(suggestion.toString())
                    }
                    .semantics { contentDescription = description },
            )
        }
    }
}

@Composable
private fun ResultText(entry: RoundEntryUi, player: PlayerId) {
    Text(
        text = entry.evaluation.score?.totalOf(player)?.let(::signedResult).orEmpty(),
        style = ScoreTextStyle.copy(fontSize = 17.sp),
        textAlign = TextAlign.End,
        modifier = Modifier.width(RESULT_WIDTH.dp),
    )
}

private fun signedResult(value: Int): String = if (value < 0) signed(value) else value.toString()

/** Qui a ramassé le Papayoo (facultatif) et le Payoo 1 (variante « Payoo 1 bonus »). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HoldersCard(entry: RoundEntryUi, actions: RoundEntryActions) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(Res.string.entry_who_took), style = MaterialTheme.typography.titleSmall)
            val papayooLabel = stringResource(Res.string.entry_papayoo) +
                (entry.papayooSuit?.let { " (7 ${suitSymbol(it)})" } ?: "")
            HolderChoice(papayooLabel, entry.seats, entry.form.papayooHolder, actions.onPapayooHolder)
            if (entry.variants.payooOneBonus) {
                HolderChoice(
                    stringResource(Res.string.entry_payoo_one),
                    entry.seats,
                    entry.form.payooOneHolder,
                    actions.onPayooOneHolder,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HolderChoice(label: String, seats: List<SeatUi>, selected: PlayerId?, onSelect: (PlayerId) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            seats.forEach { seat ->
                FilterChip(selected = seat.id == selected, onClick = { onSelect(seat.id) }, label = { Text(seat.name) })
            }
        }
    }
}

/** Résultat de chaque joueur en saisie détaillée. */
@Composable
internal fun ResultsCard(entry: RoundEntryUi) {
    if (entry.evaluation.score == null) return
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(Res.string.entry_result_label), style = MaterialTheme.typography.titleSmall)
            entry.seats.forEach { seat ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PlayerAvatar(seat.name, seat.colorIndex, size = 26.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(seat.name, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = playerNote(entry, seat.id),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ResultText(entry, seat.id)
                }
            }
        }
    }
}

private const val FIELD_WIDTH = 76
private const val RESULT_WIDTH = 48

/** Correction des paris d'une manche enregistrée : un champ par joueur, vide = pas de pari. */
@Composable
internal fun BetsCard(entry: RoundEntryUi, onBet: (PlayerId, String) -> Unit) {
    val bets = entry.form.bets.orEmpty()
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            Text(text = stringResource(Res.string.entry_bets_title), style = MaterialTheme.typography.titleSmall)
            Text(
                text = stringResource(Res.string.entry_bets_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            entry.seats.forEach { seat ->
                Row(
                    modifier = Modifier.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PlayerAvatar(seat.name, seat.colorIndex)
                    Text(seat.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    OutlinedTextField(
                        value = bets[seat.id].orEmpty(),
                        onValueChange = { onBet(seat.id, it) },
                        singleLine = true,
                        placeholder = { Text("–") },
                        keyboardOptions = numberKeyboard,
                        modifier = Modifier
                            .width(FIELD_WIDTH.dp)
                            .semantics { contentDescription = seat.name },
                    )
                }
            }
        }
    }
}
