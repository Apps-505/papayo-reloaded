package com.leclaude.papayooreloaded.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leclaude.papayooreloaded.R
import com.leclaude.papayooreloaded.ui.theme.ScoreTextStyle

@Composable
fun HistoryRoute(
    onOpenGame: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val openGame by viewModel.openGame.collectAsStateWithLifecycle()
    LaunchedEffect(openGame) {
        openGame?.let {
            viewModel.onNavigated()
            onOpenGame(it)
        }
    }
    HistoryScreen(
        state = state,
        actions = HistoryActions(
            onQuery = viewModel::setQuery,
            onFilter = viewModel::setFilter,
            onOpen = onOpenGame,
            onResume = viewModel::resume,
            onDuplicate = viewModel::duplicate,
            onConfirmTarget = viewModel::confirmTarget,
            onDismissTarget = viewModel::dismissTarget,
            onAskDelete = viewModel::askDelete,
            onConfirmDelete = viewModel::confirmDelete,
            onDismissDelete = viewModel::dismissDelete,
        ),
        modifier = modifier,
    )
}

/** Historique : recherche, filtre, reprise, duplication et suppression des parties. */
@Composable
fun HistoryScreen(state: HistoryUiState, actions: HistoryActions, modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = innerPadding.calculateTopPadding() + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "title") {
                Text(
                    text = stringResource(R.string.history_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.semantics { heading() },
                )
            }
            item(key = "search") {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = actions.onQuery,
                    placeholder = { Text(stringResource(R.string.history_search)) },
                    label = { Text(stringResource(R.string.history_search_label)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item(key = "filters") { Filters(state.filter, actions.onFilter) }
            if (state.games.isEmpty() && !state.loading) {
                item(key = "empty") {
                    Text(
                        text = stringResource(
                            if (state.query.isBlank() && state.filter == HistoryFilter.ALL) {
                                R.string.history_empty
                            } else {
                                R.string.history_no_match
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(state.games, key = { it.gameId }) { game -> HistoryCard(game, actions) }
        }
    }
    HistoryDialogs(state, actions)
}

@Composable
private fun HistoryDialogs(state: HistoryUiState, actions: HistoryActions) {
    state.targetRequest?.let { request ->
        TargetDialog(request, onConfirm = actions.onConfirmTarget, onDismiss = actions.onDismissTarget)
    }
    if (state.deleteRequest != null) {
        AlertDialog(
            onDismissRequest = actions.onDismissDelete,
            title = { Text(stringResource(R.string.history_delete)) },
            text = { Text(stringResource(R.string.history_delete_text)) },
            confirmButton = {
                TextButton(onClick = actions.onConfirmDelete) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = actions.onDismissDelete) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun Filters(selected: HistoryFilter, onFilter: (HistoryFilter) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            HistoryFilter.ALL to R.string.history_filter_all,
            HistoryFilter.IN_PROGRESS to R.string.history_filter_in_progress,
            HistoryFilter.FINISHED to R.string.history_filter_finished,
        ).forEach { (filter, label) ->
            FilterChip(
                selected = filter == selected,
                onClick = { onFilter(filter) },
                label = { Text(stringResource(label)) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoryCard(game: HistoryGameUi, actions: HistoryActions) {
    val locale = LocalConfiguration.current.locales[0]
    Card(shape = RoundedCornerShape(16.dp), onClick = {
        actions.onOpen(game.gameId)
    }, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    val date = HistoryDates.format(game.createdAt, locale)
                    Text(
                        text = if (game.finished) date else stringResource(R.string.history_date_in_progress, date),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = meta(game),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                CardMenu(onDelete = { actions.onAskDelete(game.gameId) })
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(end = 10.dp),
            ) {
                game.players.forEach { player -> PlayerChip(player, leader = player.place == 1) }
            }
            tags(game).takeIf { it.isNotEmpty() }?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 10.dp),
                )
            }
            HorizontalDivider(modifier = Modifier.padding(end = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(end = 10.dp)) {
                Button(
                    onClick = { actions.onResume(game) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp),
                ) { Text(stringResource(R.string.history_resume)) }
                OutlinedButton(
                    onClick = { actions.onDuplicate(game) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp),
                ) { Text(stringResource(R.string.history_duplicate)) }
            }
        }
    }
}

@Composable
private fun meta(game: HistoryGameUi): String = buildList {
    add(pluralStringResource(R.plurals.rounds_count, game.roundsPlayed, game.roundsPlayed))
    add(stringResource(R.string.home_target, game.target))
    if (game.finishedEarly) add(stringResource(R.string.home_finished_early))
}.joinToString(" · ")

@Composable
private fun tags(game: HistoryGameUi): String = buildList {
    game.variants.forEach { tag ->
        add(
            stringResource(
                when (tag) {
                    VariantTag.GRAND_SLAM -> R.string.variant_grand_slam
                    VariantTag.PAYOO_ONE -> R.string.variant_payoo_one
                    VariantTag.BET -> R.string.variant_bet
                    VariantTag.ROTATION -> R.string.variant_rotation
                    VariantTag.EXACT_SCORE -> R.string.variant_exact_score
                },
            ),
        )
    }
    if (game.grandSlams.isNotEmpty()) {
        add(
            stringResource(R.string.history_grand_slams, game.grandSlams.joinToString(", ")),
        )
    }
}.joinToString(" · ")

@Composable
private fun PlayerChip(player: HistoryPlayerUi, leader: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (leader) colors.primary else colors.surfaceContainerHighest,
        contentColor = if (leader) colors.onPrimary else colors.onSurface,
    ) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            Text(player.name, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.width(4.dp))
            Text(
                player.total.toString(),
                style = ScoreTextStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
            )
        }
    }
}

@Composable
private fun CardMenu(onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(painterResource(R.drawable.ic_more), contentDescription = stringResource(R.string.history_more))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.history_delete)) },
                onClick = {
                    expanded = false
                    onDelete()
                },
            )
        }
    }
}
