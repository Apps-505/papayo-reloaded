package com.leclaude.papayooreloaded.feature.round

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.back
import com.leclaude.papayooreloaded.resources.game_dealer
import com.leclaude.papayooreloaded.resources.ic_arrow_back
import com.leclaude.papayooreloaded.resources.ic_close
import com.leclaude.papayooreloaded.resources.pass_cards
import com.leclaude.papayooreloaded.resources.start_bet_place
import com.leclaude.papayooreloaded.resources.start_bet_points
import com.leclaude.papayooreloaded.resources.start_bet_remove
import com.leclaude.papayooreloaded.resources.start_bets
import com.leclaude.papayooreloaded.resources.start_bets_hint
import com.leclaude.papayooreloaded.resources.start_continue
import com.leclaude.papayooreloaded.resources.start_next_pass
import com.leclaude.papayooreloaded.resources.start_no_pass
import com.leclaude.papayooreloaded.resources.start_papayoo
import com.leclaude.papayooreloaded.resources.start_papayoo_optional
import com.leclaude.papayooreloaded.resources.start_papayoo_value
import com.leclaude.papayooreloaded.resources.start_pass
import com.leclaude.papayooreloaded.resources.start_roll
import com.leclaude.papayooreloaded.resources.start_title
import com.leclaude.papayooreloaded.ui.components.PlayerAvatar
import com.leclaude.papayooreloaded.ui.components.SectionTitle
import com.leclaude.papayooreloaded.ui.components.digitsOnly
import com.leclaude.papayooreloaded.ui.components.numberKeyboard
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RoundStartRoute(
    onBack: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RoundStartViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    RoundStartScreen(
        state = state,
        actions = RoundStartActions(
            onBack = onBack,
            onSuit = viewModel::selectSuit,
            onRollDie = viewModel::rollDie,
            onBet = viewModel::setBet,
            onContinue = onContinue,
        ),
        modifier = modifier,
    )
}

/** Début de manche : donneur, écart, couleur du Papayoo, paris. */
@Composable
fun RoundStartScreen(state: RoundStartUiState, actions: RoundStartActions, modifier: Modifier = Modifier) {
    val round = state.round
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        if (round == null) return@Scaffold
        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") { StartHeader(round, actions.onBack) }
            item(key = "pass") { PassCard(round) }
            item(key = "papayoo") { PapayooCard(round.papayooSuit, actions.onSuit, actions.onRollDie) }
            if (round.betsEnabled) item(key = "bets") { BetsCard(round, actions.onBet) }
            item(key = "continue") {
                Button(
                    onClick = actions.onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                ) {
                    Text(stringResource(Res.string.start_continue), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun StartHeader(round: RoundStartUi, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(painterResource(Res.drawable.ic_arrow_back), contentDescription = stringResource(Res.string.back))
        }
        Column {
            Text(
                text = stringResource(Res.string.start_title, round.roundNumber),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(Res.string.game_dealer, round.dealer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PassCard(round: RoundStartUi) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(stringResource(Res.string.start_pass), modifier = Modifier.weight(1f))
                if (round.direction != PassDirection.None) {
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = directionLabel(round.direction) + " · " +
                                pluralStringResource(Res.plurals.pass_cards, round.cardsToPass, round.cardsToPass),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        )
                    }
                }
            }
            if (round.passes.isEmpty()) {
                Text(stringResource(Res.string.start_no_pass), style = MaterialTheme.typography.bodyLarge)
            }
            round.passes.forEach { pass ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PlayerAvatar(pass.from.name, pass.from.colorIndex, size = 32.dp)
                    Text(pass.from.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text("→", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(pass.to.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    PlayerAvatar(pass.to.name, pass.to.colorIndex, size = 32.dp)
                }
            }
            Text(
                text = stringResource(Res.string.start_next_pass, directionLabel(round.nextDirection)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PapayooCard(suit: Suit?, onSuit: (Suit) -> Unit, onRollDie: () -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(stringResource(Res.string.start_papayoo), modifier = Modifier.weight(1f))
                OutlinedButton(onClick = onRollDie) { Text(stringResource(Res.string.start_roll)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Suit.entries.forEach { option ->
                    SuitButton(option, selected = option == suit, onClick = {
                        onSuit(option)
                    }, modifier = Modifier.weight(1f))
                }
            }
            Text(
                text = suit?.let { stringResource(Res.string.start_papayoo_value, suitName(it)) }
                    ?: stringResource(Res.string.start_papayoo_optional),
                style = MaterialTheme.typography.bodySmall,
                color = if (suit ==
                    null
                ) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.secondary
                },
            )
        }
    }
}

@Composable
private fun SuitButton(suit: Suit, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .height(SUIT_BUTTON_HEIGHT.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.secondaryContainer else colors.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.secondary else colors.outlineVariant),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = suitSymbol(suit), fontSize = SUIT_SYMBOL_SIZE.sp, color = colors.onSurface)
        }
    }
}

@Composable
private fun BetsCard(round: RoundStartUi, onBet: (PlayerId, Int?) -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(stringResource(Res.string.start_bets))
            Text(
                text = stringResource(Res.string.start_bets_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            round.seats.forEach { seat -> BetRow(seat, round.bets[seat.id], onBet) }
        }
    }
}

@Composable
private fun BetRow(seat: SeatUi, bet: Int?, onBet: (PlayerId, Int?) -> Unit) {
    Row(
        modifier = Modifier.heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PlayerAvatar(seat.name, seat.colorIndex, size = 36.dp)
        Text(seat.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        if (bet == null) {
            OutlinedButton(onClick = { onBet(seat.id, 0) }) { Text(stringResource(Res.string.start_bet_place)) }
        } else {
            var text by rememberSaveable(seat.id.value) { mutableStateOf(bet.toString()) }
            OutlinedTextField(
                value = text,
                onValueChange = { value ->
                    text = digitsOnly(value, MAX_POINT_DIGITS)
                    text.toIntOrNull()?.let { onBet(seat.id, it) }
                },
                label = { Text(stringResource(Res.string.start_bet_points)) },
                singleLine = true,
                keyboardOptions = numberKeyboard,
                modifier = Modifier.width(BET_FIELD_WIDTH.dp),
            )
            IconButton(onClick = { onBet(seat.id, null) }) {
                Icon(
                    painterResource(Res.drawable.ic_close),
                    contentDescription = stringResource(Res.string.start_bet_remove, seat.name),
                )
            }
        }
    }
}

private const val SUIT_BUTTON_HEIGHT = 60
private const val SUIT_SYMBOL_SIZE = 28
private const val BET_FIELD_WIDTH = 110
