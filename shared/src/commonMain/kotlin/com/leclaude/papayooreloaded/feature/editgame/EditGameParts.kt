package com.leclaude.papayooreloaded.feature.editgame

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.rules.DealRules
import com.leclaude.papayooreloaded.feature.newgame.DealerButton
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.cards_each
import com.leclaude.papayooreloaded.resources.edit_game_arrival
import com.leclaude.papayooreloaded.resources.edit_game_arrival_error
import com.leclaude.papayooreloaded.resources.edit_game_arrival_label
import com.leclaude.papayooreloaded.resources.edit_game_dealer_button
import com.leclaude.papayooreloaded.resources.edit_game_dealer_hint
import com.leclaude.papayooreloaded.resources.edit_game_dealer_missing
import com.leclaude.papayooreloaded.resources.edit_game_dealer_next
import com.leclaude.papayooreloaded.resources.edit_game_players_hint
import com.leclaude.papayooreloaded.resources.edit_game_target_min
import com.leclaude.papayooreloaded.resources.ic_add
import com.leclaude.papayooreloaded.resources.ic_close
import com.leclaude.papayooreloaded.resources.ic_drag_handle
import com.leclaude.papayooreloaded.resources.new_game_dealer_title
import com.leclaude.papayooreloaded.resources.new_game_move_down
import com.leclaude.papayooreloaded.resources.new_game_move_player
import com.leclaude.papayooreloaded.resources.new_game_move_up
import com.leclaude.papayooreloaded.resources.new_game_new_player
import com.leclaude.papayooreloaded.resources.new_game_player_count_error
import com.leclaude.papayooreloaded.resources.new_game_players_title
import com.leclaude.papayooreloaded.resources.new_game_remove_player
import com.leclaude.papayooreloaded.resources.new_game_seat_player
import com.leclaude.papayooreloaded.resources.new_game_target
import com.leclaude.papayooreloaded.resources.new_game_target_points
import com.leclaude.papayooreloaded.resources.pass_cards
import com.leclaude.papayooreloaded.resources.players_count
import com.leclaude.papayooreloaded.resources.rotation_clockwise
import com.leclaude.papayooreloaded.resources.rotation_counterclockwise
import com.leclaude.papayooreloaded.ui.components.ChoiceRow
import com.leclaude.papayooreloaded.ui.components.PlayerAvatar
import com.leclaude.papayooreloaded.ui.components.SectionTitle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.ReorderableLazyListState

@Composable
internal fun PlayersIntro(defaultArrival: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(stringResource(Res.string.new_game_players_title))
        Text(
            text = stringResource(Res.string.edit_game_players_hint, defaultArrival),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Joueurs présents ensuite, réordonnables par glisser-déposer. */
internal fun LazyListScope.seatItems(
    edit: EditGameUi,
    reorderState: ReorderableLazyListState,
    actions: EditGameActions,
) {
    items(edit.seats, key = { it.player.id.value }) { seat ->
        ReorderableItem(reorderState, key = seat.player.id.value) { isDragging ->
            SeatRow(
                seat = seat,
                index = edit.seats.indexOf(seat),
                isDealer = seat.player.id == edit.dealer?.id,
                isDragging = isDragging,
                actions = actions,
                dragHandle = {
                    IconButton(onClick = {}, modifier = Modifier.draggableHandle().clearAndSetSemantics {}) {
                        Icon(
                            painterResource(Res.drawable.ic_drag_handle),
                            contentDescription = stringResource(Res.string.new_game_move_player, seat.player.name),
                        )
                    }
                },
            )
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun SeatRow(
    seat: EditSeatUi,
    index: Int,
    isDealer: Boolean,
    isDragging: Boolean,
    actions: EditGameActions,
    dragHandle: @Composable () -> Unit,
) {
    val player = seat.player
    val moveUp = stringResource(Res.string.new_game_move_up)
    val moveDown = stringResource(Res.string.new_game_move_down)
    Card(
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDragging) 6.dp else 0.dp),
        modifier = Modifier.semantics {
            customActions = listOf(
                CustomAccessibilityAction(moveUp) {
                    actions.onShiftSeat(player.id, -1)
                    true
                },
                CustomAccessibilityAction(moveDown) {
                    actions.onShiftSeat(player.id, 1)
                    true
                },
            )
        },
    ) {
        Column {
            Row(
                modifier = Modifier.padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = (index + 1).toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(16.dp),
                )
                PlayerAvatar(name = player.name, colorIndex = seat.colorIndex)
                Text(text = player.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                DealerButton(
                    name = player.name,
                    selected = isDealer,
                    onClick = { actions.onDealer(player.id) },
                    description = stringResource(Res.string.edit_game_dealer_button, player.name),
                )
                IconButton(onClick = { actions.onUnseat(player.id) }) {
                    Icon(
                        painterResource(Res.drawable.ic_close),
                        contentDescription = stringResource(Res.string.new_game_remove_player, player.name),
                    )
                }
                dragHandle()
            }
            if (seat.arriving) ArrivalField(seat, actions.onArrival)
        }
    }
}

/** Score de départ d'un joueur qui arrive ou revient. */
@Composable
private fun ArrivalField(seat: EditSeatUi, onArrival: (PlayerId, String) -> Unit) {
    val description = stringResource(Res.string.edit_game_arrival_label, seat.player.name)
    OutlinedTextField(
        value = seat.arrivalText,
        onValueChange = { onArrival(seat.player.id, it) },
        label = { Text(stringResource(Res.string.edit_game_arrival)) },
        isError = !seat.arrivalValid,
        supportingText = if (seat.arrivalValid) {
            null
        } else {
            { Text(stringResource(Res.string.edit_game_arrival_error)) }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
            .semantics { contentDescription = description },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PlayersFooter(edit: EditGameUi, actions: EditGameActions) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val count = edit.seats.size
        if (edit.playerCountValid) {
            Text(
                text = listOf(
                    pluralStringResource(Res.plurals.players_count, count, count),
                    DealRules.cardsPerPlayer(count).let { pluralStringResource(Res.plurals.cards_each, it, it) },
                    DealRules.cardsToPass(count).let { pluralStringResource(Res.plurals.pass_cards, it, it) },
                ).joinToString(" · "),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        } else {
            Text(
                text = stringResource(Res.string.new_game_player_count_error),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            edit.available.forEach { player ->
                val description = stringResource(Res.string.new_game_seat_player, player.name)
                AssistChip(
                    onClick = { actions.onSeat(player.id) },
                    label = { Text(player.name) },
                    leadingIcon = { Icon(painterResource(Res.drawable.ic_add), contentDescription = null) },
                    modifier = Modifier.semantics { contentDescription = description },
                )
            }
            OutlinedButton(onClick = { actions.onShowNewPlayerDialog(true) }) {
                Text(stringResource(Res.string.new_game_new_player))
            }
        }
    }
}

/** Donneur de la prochaine manche et sens de rotation. */
@Composable
internal fun DealingCard(edit: EditGameUi, actions: EditGameActions) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(Res.string.new_game_dealer_title))
        val dealer = edit.dealer
        Text(
            text = if (dealer != null) {
                stringResource(Res.string.edit_game_dealer_next, dealer.name, edit.nextRound)
            } else {
                stringResource(Res.string.edit_game_dealer_missing, edit.nextRound)
            },
            style = MaterialTheme.typography.labelLarge,
            color = if (dealer == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(Res.string.edit_game_dealer_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ChoiceRow(
            options = listOf(
                DealerRotation.CLOCKWISE to stringResource(Res.string.rotation_clockwise),
                DealerRotation.COUNTERCLOCKWISE to stringResource(Res.string.rotation_counterclockwise),
            ),
            selected = edit.rotation,
            onSelect = actions.onRotation,
        )
    }
}

@Composable
internal fun TargetCard(edit: EditGameUi, onTarget: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(Res.string.new_game_target))
        OutlinedTextField(
            value = edit.target,
            onValueChange = onTarget,
            label = { Text(stringResource(Res.string.new_game_target_points)) },
            isError = !edit.targetValid,
            supportingText = { Text(stringResource(Res.string.edit_game_target_min, edit.minimumTarget)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
