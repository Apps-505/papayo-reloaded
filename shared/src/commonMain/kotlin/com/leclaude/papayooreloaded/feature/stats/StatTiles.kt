package com.leclaude.papayooreloaded.feature.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leclaude.papayooreloaded.domain.stats.PlayerStats
import com.leclaude.papayooreloaded.domain.stats.RoundBins
import com.leclaude.papayooreloaded.domain.stats.RoundHighlight
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.stats_best
import com.leclaude.papayooreloaded.resources.stats_bets
import com.leclaude.papayooreloaded.resources.stats_deviation
import com.leclaude.papayooreloaded.resources.stats_final_score
import com.leclaude.papayooreloaded.resources.stats_grand_slams
import com.leclaude.papayooreloaded.resources.stats_grand_slams_sub
import com.leclaude.papayooreloaded.resources.stats_mean
import com.leclaude.papayooreloaded.resources.stats_median
import com.leclaude.papayooreloaded.resources.stats_none
import com.leclaude.papayooreloaded.resources.stats_papayoo
import com.leclaude.papayooreloaded.resources.stats_papayoo_sub
import com.leclaude.papayooreloaded.resources.stats_per_game
import com.leclaude.papayooreloaded.resources.stats_percent
import com.leclaude.papayooreloaded.resources.stats_points
import com.leclaude.papayooreloaded.resources.stats_regularity
import com.leclaude.papayooreloaded.resources.stats_worst
import com.leclaude.papayooreloaded.resources.stats_zero_rounds
import com.leclaude.papayooreloaded.ui.format.DateNames
import com.leclaude.papayooreloaded.ui.format.Dates
import com.leclaude.papayooreloaded.ui.format.decimal
import com.leclaude.papayooreloaded.ui.format.decimalSeparator
import com.leclaude.papayooreloaded.ui.format.rememberDateNames
import com.leclaude.papayooreloaded.ui.theme.ScoreTextStyle
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private data class Tile(val label: String, val value: String, val sub: String)

@Composable
internal fun Tiles(player: PlayerStatsUi) {
    val tiles = statTiles(player)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        tiles.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { TileCard(it, Modifier.weight(1f)) }
                if (pair.size == 1) Box(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun statTiles(player: PlayerStatsUi): List<Tile> {
    val separator = decimalSeparator()
    val names = rememberDateNames()
    val stats = player.stats
    val scores = stats.roundScores ?: return emptyList()
    val rounds = scores.count
    val none = stringResource(Res.string.stats_none)
    val points = stringResource(Res.string.stats_points)
    return buildList {
        add(Tile(stringResource(Res.string.stats_mean), decimal(scores.mean, separator), points))
        add(Tile(stringResource(Res.string.stats_median), decimal(scores.median, separator), points))
        add(Tile(stringResource(Res.string.stats_worst), stats.worstRound.value(), stats.worstRound.date(names)))
        add(Tile(stringResource(Res.string.stats_best), stats.bestRound.value(), stats.bestRound.date(names)))
    } + otherTiles(player, rounds)
}

@Composable
private fun otherTiles(player: PlayerStatsUi, rounds: Int): List<Tile> {
    val separator = decimalSeparator()
    val stats = player.stats
    val scores = stats.roundScores ?: return emptyList()
    val none = stringResource(Res.string.stats_none)
    return buildList {
        add(
            Tile(
                stringResource(Res.string.stats_deviation),
                decimal(scores.standardDeviation, separator),
                stringResource(Res.string.stats_regularity),
            ),
        )
        if (player.scope == StatsScope.ALL_GAMES) {
            add(
                Tile(
                    stringResource(Res.string.stats_final_score),
                    stats.averageFinalScore?.roundToInt()?.toString() ?: none,
                    stringResource(Res.string.stats_per_game),
                ),
            )
        }
    } + countTiles(player, rounds)
}

@Composable
private fun countTiles(player: PlayerStatsUi, rounds: Int): List<Tile> {
    val stats = player.stats
    val none = stringResource(Res.string.stats_none)
    return buildList {
        add(
            Tile(
                stringResource(Res.string.stats_papayoo),
                if (stats.papayooKnownRounds ==
                    0
                ) {
                    none
                } else {
                    stringResource(Res.string.stats_percent, percent(stats.papayooTaken, stats.papayooKnownRounds))
                },
                pluralStringResource(
                    Res.plurals.stats_papayoo_sub,
                    stats.papayooKnownRounds,
                    stats.papayooTaken,
                    stats.papayooKnownRounds,
                ),
            ),
        )
        add(
            Tile(
                stringResource(Res.string.stats_bets),
                if (stats.betsPlaced == 0) none else "${stats.betsWon} / ${stats.betsPlaced}",
                if (stats.betsPlaced ==
                    0
                ) {
                    ""
                } else {
                    stringResource(Res.string.stats_percent, percent(stats.betsWon, stats.betsPlaced))
                },
            ),
        )
        add(
            Tile(
                stringResource(Res.string.stats_grand_slams),
                stats.grandSlams.toString(),
                stringResource(Res.string.stats_grand_slams_sub),
            ),
        )
        add(
            Tile(
                stringResource(Res.string.stats_zero_rounds),
                stats.roundsWithoutPoints.toString(),
                stringResource(Res.string.stats_percent, percent(stats.roundsWithoutPoints, rounds)),
            ),
        )
    }
}

private fun RoundHighlight?.value(): String = this?.total?.toString() ?: "—"

private fun RoundHighlight?.date(names: DateNames): String = this?.let {
    Dates.dayMonthYear(it.playedAt, names)
}.orEmpty()

@Composable
private fun TileCard(tile: Tile, modifier: Modifier = Modifier) {
    Card(shape = RoundedCornerShape(16.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                tile.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(tile.value, style = ScoreTextStyle.copy(fontSize = 22.sp))
            Text(
                tile.sub,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
