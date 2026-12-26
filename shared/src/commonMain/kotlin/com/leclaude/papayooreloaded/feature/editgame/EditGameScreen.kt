package com.leclaude.papayooreloaded.feature.editgame

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.feature.newgame.NewPlayerDialog
import com.leclaude.papayooreloaded.feature.newgame.VariantsSection
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.action_cancel
import com.leclaude.papayooreloaded.resources.back
import com.leclaude.papayooreloaded.resources.edit_game
import com.leclaude.papayooreloaded.resources.edit_game_dealer_hint
import com.leclaude.papayooreloaded.resources.edit_game_erase_title
import com.leclaude.papayooreloaded.resources.edit_game_erases_draft
import com.leclaude.papayooreloaded.resources.edit_game_from_round
import com.leclaude.papayooreloaded.resources.edit_game_round_started
import com.leclaude.papayooreloaded.resources.edit_game_save
import com.leclaude.papayooreloaded.resources.ic_arrow_back
import com.leclaude.papayooreloaded.ui.components.DealerHint
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun EditGameRoute(onBack: () -> Unit, modifier: Modifier = Modifier, viewModel: EditGameViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) {
        if (state.saved) onBack()
    }
    EditGameScreen(
        state = state,
        actions = EditGameActions(
            onBack = onBack,
            onSeat = viewModel::seat,
            onUnseat = viewModel::unseat,
            onMoveSeat = viewModel::moveSeat,
            onShiftSeat = viewModel::shiftSeat,
            onArrival = viewModel::setArrival,
            onDealer = viewModel::setDealer,
            onRotation = viewModel::setRotation,
            onTarget = viewModel::setTarget,
            onVariantsEnabled = viewModel::setVariantsEnabled,
            onVariants = viewModel::setVariants,
            onShowNewPlayerDialog = viewModel::showNewPlayerDialog,
            onAddNewPlayer = { name, icon -> viewModel.addNewPlayer(name, icon) },
            onSave = viewModel::save,
        ),
        modifier = modifier,
    )
}

/** Modification d'une partie en cours, valable à partir de la prochaine manche. */
@Composable
fun EditGameScreen(state: EditGameUiState, actions: EditGameActions, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    val reorderState = rememberReorderableLazyListState(listState) { from, to ->
        val fromId = from.key as? Long
        val toId = to.key as? Long
        if (fromId != null && toId != null) actions.onMoveSeat(PlayerId(fromId), PlayerId(toId))
    }
    var confirmErase by rememberSaveable { mutableStateOf(false) }
    val edit = state.edit
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "header") { Header(edit?.nextRound, onBack = actions.onBack) }
            if (edit == null) return@LazyColumn
            if (edit.roundStarted) item(key = "started") { StartedBanner(edit) }
            item(key = "playersTitle") { PlayersIntro(edit.defaultArrival) }
            seatItems(edit, reorderState, actions)
            if (edit.seats.isNotEmpty()) {
                item(key = "dealerHint") { DealerHint(stringResource(Res.string.edit_game_dealer_hint)) }
            }
            item(key = "playersFooter") { PlayersFooter(edit, actions) }
            item(key = "dealing") { DealingCard(edit, actions) }
            item(key = "target") { TargetCard(edit, actions.onTarget) }
            item(key = "variants") {
                VariantsSection(edit.variantChoice, edit.seats.size, actions.onVariantsEnabled, actions.onVariants)
            }
            item(key = "save") {
                SaveButton(enabled = edit.canSave && !state.saving) {
                    if (edit.erasesDraft) confirmErase = true else actions.onSave()
                }
            }
        }
    }
    if (confirmErase && edit != null) {
        EraseDialog(
            nextRound = edit.nextRound,
            onConfirm = {
                confirmErase = false
                actions.onSave()
            },
            onDismiss = { confirmErase = false },
        )
    }
    if (state.newPlayerDialog) {
        NewPlayerDialog(
            error = state.nameError,
            onConfirm = actions.onAddNewPlayer,
            onDismiss = { actions.onShowNewPlayerDialog(false) },
        )
    }
}

@Composable
private fun Header(nextRound: Int?, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(painterResource(Res.drawable.ic_arrow_back), contentDescription = stringResource(Res.string.back))
        }
        Column {
            Text(
                text = stringResource(Res.string.edit_game),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            if (nextRound != null) {
                Text(
                    text = stringResource(Res.string.edit_game_from_round, nextRound),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Manche commencée : ne changer que les variantes garde son début ; sinon il sera effacé. */
@Composable
private fun StartedBanner(edit: EditGameUi) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (edit.erasesDraft) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
    ) {
        Text(
            text = stringResource(
                if (edit.erasesDraft) Res.string.edit_game_erases_draft else Res.string.edit_game_round_started,
                edit.nextRound,
            ),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(14.dp),
        )
    }
}

@Composable
private fun SaveButton(enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
    ) {
        Text(stringResource(Res.string.edit_game_save), style = MaterialTheme.typography.labelLarge)
    }
}

/** Confirmation avant d'effacer le début de la manche commencée. */
@Composable
private fun EraseDialog(nextRound: Int, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.edit_game_erase_title)) },
        text = { Text(stringResource(Res.string.edit_game_erases_draft, nextRound)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(Res.string.edit_game_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_cancel)) } },
    )
}
