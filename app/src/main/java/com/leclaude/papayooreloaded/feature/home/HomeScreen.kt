package com.leclaude.papayooreloaded.feature.home

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leclaude.papayooreloaded.R
import com.leclaude.papayooreloaded.data.backup.BackupFiles
import com.leclaude.papayooreloaded.data.settings.ThemeMode
import com.leclaude.papayooreloaded.ui.components.PlayerAvatar
import com.leclaude.papayooreloaded.ui.components.SectionTitle
import com.leclaude.papayooreloaded.ui.components.playerColor
import com.leclaude.papayooreloaded.ui.theme.ScoreTextStyle
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HomeRoute(
    onNewGame: () -> Unit,
    onOpenGame: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
    backupViewModel: BackupViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val backup by backupViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(BackupFiles.MIME_TYPE),
    ) { uri -> uri?.let { backupViewModel.exportTo(it.toString()) } }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { backupViewModel.importFrom(it.toString()) }
    }
    val shareTitle = stringResource(R.string.backup_share)
    LaunchedEffect(backup.shareUri) {
        backup.shareUri?.let { uri ->
            val send = Intent(Intent.ACTION_SEND)
                .setType(BackupFiles.MIME_TYPE)
                .putExtra(Intent.EXTRA_STREAM, uri.toUri())
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.startActivity(Intent.createChooser(send, shareTitle))
            backupViewModel.onShared()
        }
    }
    HomeScreen(
        state = state,
        onNewGame = onNewGame,
        onThemeMode = viewModel::setThemeMode,
        modifier = modifier,
        onOpenGame = onOpenGame,
        backup = backup,
        backupActions = BackupActions(
            onExportToFolder = { exportLauncher.launch(backupViewModel.suggestedFileName()) },
            onShare = backupViewModel::share,
            // Certains gestionnaires de fichiers ne reconnaissent pas le type JSON : tous les fichiers sont proposés.
            onImport = { importLauncher.launch(arrayOf(BackupFiles.MIME_TYPE, "*/*")) },
            onSnooze = backupViewModel::snoozeReminder,
            onConfirmImport = backupViewModel::confirmImport,
            onDismissImport = backupViewModel::dismissImport,
            onMessageShown = backupViewModel::messageShown,
        ),
    )
}

/** Accueil : partie en cours, nouvelle partie, dernières parties terminées. */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onNewGame: () -> Unit,
    onThemeMode: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
    onOpenGame: (Long) -> Unit = {},
    backup: BackupUiState = BackupUiState(),
    backupActions: BackupActions = BackupActions(),
) {
    val snackbar = remember { SnackbarHostState() }
    backup.message?.let { message ->
        val text = backupMessageText(message)
        LaunchedEffect(message) {
            snackbar.showSnackbar(text)
            backupActions.onMessageShown()
        }
    }
    Scaffold(modifier = modifier.fillMaxSize(), snackbarHost = { SnackbarHost(snackbar) }) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = innerPadding.calculateTopPadding() + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "title") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() },
                    )
                    HomeMenu(
                        theme = state.themeMode,
                        onTheme = onThemeMode,
                        busy = backup.busy,
                        actions = backupActions,
                    )
                }
            }
            backup.reminder?.let { reminder ->
                item(key = "backup") { BackupBanner(reminder, backup.busy, backupActions) }
            }
            state.currentGame?.let { game ->
                item(key = "current") { CurrentGameCard(game, onOpen = { onOpenGame(game.gameId) }) }
            }
            item(key = "new") { NewGameButton(onNewGame) }
            item(key = "recentTitle") { SectionTitle(stringResource(R.string.home_recent_games)) }
            if (state.recentGames.isEmpty() && !state.loading) {
                item(key = "empty") {
                    Text(
                        text = stringResource(R.string.home_no_games),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(state.recentGames, key = { it.gameId }) { RecentGameRow(it, onOpen = { onOpenGame(it.gameId) }) }
        }
    }
    backup.importRequest?.let { ImportDialog(it, backupActions) }
}

@Composable
private fun NewGameButton(onNewGame: () -> Unit) {
    Button(
        onClick = onNewGame,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
    ) {
        Icon(painterResource(R.drawable.ic_add), contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.home_new_game), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun CurrentGameCard(game: CurrentGameUi, onOpen: () -> Unit) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.home_current_game),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                )
                Text(
                    text = pluralStringResource(R.plurals.rounds_count, game.roundsPlayed, game.roundsPlayed) +
                        " · " + stringResource(R.string.home_target, game.target),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            game.ranking.forEach { row -> RankingRow(row) }
            Button(
                onClick = onOpen,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(stringResource(R.string.home_resume), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun RankingRow(row: RankingRowUi) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = "${row.place}.", style = ScoreTextStyle, modifier = Modifier.width(24.dp))
        PlayerAvatar(name = row.name, colorIndex = row.colorIndex, size = 24.dp)
        Text(text = row.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        LinearProgressIndicator(
            progress = { row.progress },
            modifier = Modifier.width(80.dp),
            color = playerColor(row.colorIndex),
            trackColor = MaterialTheme.colorScheme.surface,
        )
        Text(
            text = row.total.toString(),
            style = ScoreTextStyle.copy(fontSize = 18.sp),
            textAlign = TextAlign.End,
            modifier = Modifier.width(48.dp),
        )
    }
}

@Composable
private fun RecentGameRow(game: RecentGameUi, onOpen: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val date = DateTimeFormatter.ofPattern("d MMM", locale)
        .format(Instant.ofEpochMilli(game.finishedAt).atZone(ZoneId.systemDefault()))
    val details = buildList {
        add(pluralStringResource(R.plurals.players_count, game.playerCount, game.playerCount))
        add(pluralStringResource(R.plurals.rounds_count, game.roundsPlayed, game.roundsPlayed))
        if (game.grandSlam) add(stringResource(R.string.variant_grand_slam))
        if (game.finishedEarly) add(stringResource(R.string.home_finished_early))
    }.joinToString(" · ")
    Card(shape = RoundedCornerShape(14.dp), onClick = onOpen) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PlayerAvatar(name = game.winners.firstOrNull().orEmpty(), colorIndex = 0, size = 40.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pluralStringResource(
                        R.plurals.home_winners,
                        game.winners.size,
                        game.winners.joinToString(", "),
                    ),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = details,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = date,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
