package com.leclaude.papayooreloaded.feature.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leclaude.papayooreloaded.R
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.ui.components.ChoiceRow
import com.leclaude.papayooreloaded.ui.components.PlayerAvatar

@Composable
fun PlayerStatsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlayerStatsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PlayerStatsScreen(
        state = state,
        onBack = onBack,
        onScope = viewModel::setScope,
        onPlayer = viewModel::selectPlayer,
        modifier = modifier,
    )
}

/** Fiche d'un joueur : partie en cours ou toutes les parties. */
@Composable
fun PlayerStatsScreen(
    state: PlayerStatsUiState,
    onBack: () -> Unit,
    onScope: (StatsScope) -> Unit,
    onPlayer: (PlayerId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val player = state.player
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        if (player == null) return@Scaffold
        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") { Header(player, onBack, onPlayer) }
            item(key = "scope") {
                ChoiceRow(
                    options = listOf(
                        StatsScope.CURRENT_GAME to stringResource(R.string.stats_scope_current),
                        StatsScope.ALL_GAMES to stringResource(R.string.stats_scope_all),
                    ),
                    selected = player.scope,
                    onSelect = onScope,
                    isEnabled = { it == StatsScope.ALL_GAMES || player.currentGameAvailable },
                )
            }
            if (player.stats.roundScores == null) {
                item(key = "empty") {
                    Text(
                        text = stringResource(R.string.stats_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                item(key = "banner") { Banner(player) }
                item(key = "tiles") { Tiles(player) }
                item(key = "distribution") { DistributionCard(player.stats.distribution) }
                if (player.scope == StatsScope.ALL_GAMES && player.stats.recentPlaces.isNotEmpty()) {
                    item(key = "places") { RecentPlacesCard(player.stats.recentPlaces) }
                }
            }
        }
    }
}

@Composable
private fun Header(player: PlayerStatsUi, onBack: () -> Unit, onPlayer: (PlayerId) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
        }
        PlayerAvatar(player.name, player.colorIndex, size = 44.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = player.name,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            val stats = player.stats
            val rounds = stats.roundScores?.count ?: 0
            Text(
                text = pluralStringResource(R.plurals.games_count, stats.gamesPlayed, stats.gamesPlayed) +
                    " · " + pluralStringResource(R.plurals.rounds_count, rounds, rounds),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(stringResource(R.string.stats_change_player)) }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                player.players.forEach { other ->
                    DropdownMenuItem(
                        text = { Text(other.name) },
                        onClick = {
                            expanded = false
                            onPlayer(other.id)
                        },
                    )
                }
            }
        }
    }
}
