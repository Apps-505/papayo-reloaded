package com.leclaude.papayooreloaded.feature.game

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.feature.history.ReplayButtons
import com.leclaude.papayooreloaded.feature.history.TargetDialog
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.action_cancel
import com.leclaude.papayooreloaded.resources.action_delete
import com.leclaude.papayooreloaded.resources.action_finish
import com.leclaude.papayooreloaded.resources.back
import com.leclaude.papayooreloaded.resources.edit_game
import com.leclaude.papayooreloaded.resources.game_finish_confirm_text
import com.leclaude.papayooreloaded.resources.game_finish_confirm_title
import com.leclaude.papayooreloaded.resources.game_finish_now
import com.leclaude.papayooreloaded.resources.game_finished
import com.leclaude.papayooreloaded.resources.game_next_round
import com.leclaude.papayooreloaded.resources.game_player_stats
import com.leclaude.papayooreloaded.resources.game_round_short
import com.leclaude.papayooreloaded.resources.game_rounds
import com.leclaude.papayooreloaded.resources.game_rounds_hint
import com.leclaude.papayooreloaded.resources.game_title
import com.leclaude.papayooreloaded.resources.game_undo
import com.leclaude.papayooreloaded.resources.game_undo_confirm_text
import com.leclaude.papayooreloaded.resources.history_duplicate
import com.leclaude.papayooreloaded.resources.home_target
import com.leclaude.papayooreloaded.resources.home_winners
import com.leclaude.papayooreloaded.resources.ic_arrow_back
import com.leclaude.papayooreloaded.resources.ic_edit
import com.leclaude.papayooreloaded.resources.ic_undo
import com.leclaude.papayooreloaded.resources.points_remaining
import com.leclaude.papayooreloaded.resources.rounds_count
import com.leclaude.papayooreloaded.ui.components.DealerLine
import com.leclaude.papayooreloaded.ui.components.PlayerAvatar
import com.leclaude.papayooreloaded.ui.components.SectionTitle
import com.leclaude.papayooreloaded.ui.format.Dates
import com.leclaude.papayooreloaded.ui.format.rememberDateNames
import com.leclaude.papayooreloaded.ui.theme.ScoreTextStyle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun GameRoute(
    onBack: () -> Unit,
    onNextRound: () -> Unit,
    onEditRound: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onEditGame: () -> Unit = {},
    onPlayerStats: (PlayerId, Boolean) -> Unit = { _, _ -> },
    onOpenCopy: (Long) -> Unit = {},
    viewModel: GameViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val openCopy by viewModel.openCopy.collectAsStateWithLifecycle()
    LaunchedEffect(openCopy) {
        openCopy?.let {
            viewModel.onNavigated()
            onOpenCopy(it)
        }
    }
    GameScreen(
        state = state,
        actions = GameActions(
            onBack = onBack,
            onNextRound = onNextRound,
            onEditRound = onEditRound,
            onEditGame = onEditGame,
            onFinish = viewModel::finishGame,
            onDeleteLastRound = viewModel::deleteLastRound,
            onPlayerStats = { player -> onPlayerStats(player, state.game?.finished == false) },
            onResume = viewModel::resume,
            onDuplicate = viewModel::duplicate,
            onConfirmTarget = viewModel::confirmTarget,
            onDismissTarget = viewModel::dismissTarget,
        ),
        modifier = modifier,
    )
}

/** Partie : classement, progression, manches, manche suivante ou fin de partie. */
@Composable
fun GameScreen(state: GameUiState, actions: GameActions, modifier: Modifier = Modifier) {
    var confirmFinish by rememberSaveable { mutableStateOf(false) }
    var confirmUndo by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    val game = state.game
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        if (game == null) return@Scaffold
        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") {
                Header(game, onBack = actions.onBack, onUndo = { confirmUndo = true }, onEdit = actions.onEditGame)
            }
            if (game.finished) item(key = "finished") { FinishedBanner(game.winners) }
            item(key = "ranking") { RankingCard(game.ranking, game.departed, actions.onPlayerStats) }
            if (game.finished) {
                item(key = "replay") {
                    ReplayButtons(onResume = actions.onResume, onDuplicate = actions.onDuplicate)
                }
            }
            if (game.rounds.isNotEmpty()) {
                item(key = "chart") {
                    ProgressCard(game, selected = selected, onSelect = { selected = it })
                }
                item(key = "rounds") { RoundsCard(game, onEditRound = actions.onEditRound) }
            }
            if (!game.finished) {
                item(key = "next") {
                    NextRoundButtons(
                        game = game,
                        onNextRound = actions.onNextRound,
                        onFinish = { confirmFinish = true },
                        onDuplicate = actions.onDuplicate,
                    )
                }
            }
        }
    }
    state.targetRequest?.let { request ->
        TargetDialog(request, onConfirm = actions.onConfirmTarget, onDismiss = actions.onDismissTarget)
    }
    if (confirmFinish) {
        ConfirmDialog(
            title = stringResource(Res.string.game_finish_confirm_title),
            text = stringResource(Res.string.game_finish_confirm_text),
            confirm = stringResource(Res.string.action_finish),
            onConfirm = {
                confirmFinish = false
                actions.onFinish()
            },
            onDismiss = { confirmFinish = false },
        )
    }
    if (confirmUndo && game != null) {
        ConfirmDialog(
            title = stringResource(Res.string.game_undo),
            text = stringResource(Res.string.game_undo_confirm_text, game.rounds.size),
            confirm = stringResource(Res.string.action_delete),
            onConfirm = {
                confirmUndo = false
                actions.onDeleteLastRound()
            },
            onDismiss = { confirmUndo = false },
        )
    }
}

@Composable
private fun Header(game: GameUi, onBack: () -> Unit, onUndo: () -> Unit, onEdit: () -> Unit) {
    val date = Dates.dayMonth(game.createdAt, rememberDateNames())
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(painterResource(Res.drawable.ic_arrow_back), contentDescription = stringResource(Res.string.back))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.game_title, date),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = pluralStringResource(Res.plurals.rounds_count, game.rounds.size, game.rounds.size) +
                    " · " + stringResource(Res.string.home_target, game.target),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // Une partie terminée se reprend avec le bouton « Reprendre » ; en cours, ses paramètres se modifient.
        if (!game.finished) {
            IconButton(onClick = onEdit) {
                Icon(painterResource(Res.drawable.ic_edit), contentDescription = stringResource(Res.string.edit_game))
            }
        }
        if (game.rounds.isNotEmpty()) {
            IconButton(onClick = onUndo) {
                Icon(painterResource(Res.drawable.ic_undo), contentDescription = stringResource(Res.string.game_undo))
            }
        }
    }
}

@Composable
private fun FinishedBanner(winners: List<String>) {
    Card(
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(Res.string.game_finished), style = MaterialTheme.typography.labelLarge)
            Text(
                text = pluralStringResource(Res.plurals.home_winners, winners.size, winners.joinToString(", ")),
                style = MaterialTheme.typography.headlineSmall,
            )
        }
    }
}

@Composable
private fun RankingCard(ranking: List<GameRankingRow>, departed: List<DepartedRow>, onPlayerStats: (PlayerId) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                ranking.forEachIndexed { index, row ->
                    if (index > 0) HorizontalDivider()
                    Row(
                        modifier = Modifier
                            .clickable(
                                onClickLabel = stringResource(Res.string.game_player_stats),
                                onClick = { onPlayerStats(row.playerId) },
                            )
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("${row.place}.", style = ScoreTextStyle, modifier = Modifier.width(22.dp))
                        PlayerAvatar(name = row.name, colorIndex = row.colorIndex, size = 34.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(row.name, style = MaterialTheme.typography.titleSmall)
                            if (row.remaining > 0) {
                                Text(
                                    text = pluralStringResource(
                                        Res.plurals.points_remaining,
                                        row.remaining,
                                        row.remaining,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        row.lastRound?.let {
                            Text(
                                text = signed(it),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = row.total.toString(),
                            style = ScoreTextStyle.copy(fontSize = 20.sp),
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(52.dp),
                        )
                    }
                }
            }
        }
        // Joueurs partis en cours de partie : hors classement.
        if (departed.isNotEmpty()) DepartedCard(departed)
    }
}

@Composable
private fun RoundsCard(game: GameUi, onEditRound: (Int) -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SectionTitle(stringResource(Res.string.game_rounds))
            Text(
                text = stringResource(Res.string.game_rounds_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TableRow(label = "", values = game.players.map { it.take(NAME_ABBREVIATION) }, header = true)
            game.rounds.forEach { round ->
                game.changes.firstOrNull { it.beforeRound == round.number }?.let { ChangeLine(it) }
                HorizontalDivider()
                TableRow(
                    label = stringResource(Res.string.game_round_short, round.number),
                    values = round.results.map { it?.toString() ?: "–" },
                    header = false,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clickable { onEditRound(round.number) },
                )
            }
        }
    }
}

@Composable
private fun TableRow(label: String, values: List<String>, header: Boolean, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(40.dp),
        )
        values.forEach { value ->
            Text(
                text = value,
                style = if (header) MaterialTheme.typography.labelMedium else ScoreTextStyle.copy(fontSize = 14.sp),
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun NextRoundButtons(game: GameUi, onNextRound: () -> Unit, onFinish: () -> Unit, onDuplicate: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = onNextRound,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
        ) {
            Text(
                stringResource(Res.string.game_next_round, game.nextRound),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        DealerLine(game.nextDealer, modifier = Modifier.align(Alignment.CenterHorizontally))
        if (game.rounds.isNotEmpty()) {
            OutlinedButton(
                onClick = onFinish,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(stringResource(Res.string.game_finish_now))
            }
            TextButton(onClick = onDuplicate, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(stringResource(Res.string.history_duplicate))
            }
        }
    }
}

@Composable
private fun ConfirmDialog(title: String, text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_cancel)) } },
    )
}

/** Nombre avec son signe (+12, −10, 0). */
internal fun signed(value: Int): String = when {
    value > 0 -> "+$value"
    value < 0 -> "−${-value}"
    else -> "0"
}

private const val NAME_ABBREVIATION = 4
