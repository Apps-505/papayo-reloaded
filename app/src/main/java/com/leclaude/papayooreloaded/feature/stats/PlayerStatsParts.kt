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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leclaude.papayooreloaded.R
import com.leclaude.papayooreloaded.domain.stats.PlayerStats
import com.leclaude.papayooreloaded.domain.stats.RoundBins
import com.leclaude.papayooreloaded.domain.stats.RoundHighlight
import com.leclaude.papayooreloaded.ui.theme.ScoreTextStyle
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private fun decimal(value: Double, locale: Locale): String = String.format(locale, "%.1f", value)

private fun percent(part: Int, whole: Int): Int = if (whole ==
    0
) {
    0
} else {
    (part * PERCENT.toDouble() / whole).roundToInt()
}

/** Victoires (toutes les parties) ou place actuelle (partie en cours). */
@Composable
internal fun Banner(player: PlayerStatsUi) {
    val locale = LocalConfiguration.current.locales[0]
    val stats = player.stats
    val standing = player.standing
    val (label, main, side, sub) = if (standing != null) {
        listOf(
            stringResource(R.string.stats_current_place),
            "${standing.place} / ${standing.playerCount}",
            standing.total.toString(),
            stringResource(R.string.stats_current_score),
        )
    } else {
        listOf(
            stringResource(R.string.stats_wins),
            "${stats.wins} / ${stats.gamesFinished}",
            stringResource(R.string.stats_percent, percent(stats.wins, stats.gamesFinished)),
            stats.averagePlace?.let { stringResource(R.string.stats_average_place, decimal(it, locale)) }.orEmpty(),
        )
    }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodyMedium)
                Text(main, style = ScoreTextStyle.copy(fontSize = 32.sp))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(side, style = ScoreTextStyle.copy(fontSize = 22.sp))
                Text(sub, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private data class Tile(val label: String, val value: String, val sub: String)

@Composable
internal fun Tiles(player: PlayerStatsUi) {
    val locale = LocalConfiguration.current.locales[0]
    val stats = player.stats
    val scores = stats.roundScores ?: return
    val rounds = scores.count
    val none = stringResource(R.string.stats_none)
    val points = stringResource(R.string.stats_points)
    val tiles = buildList {
        add(Tile(stringResource(R.string.stats_mean), decimal(scores.mean, locale), points))
        add(Tile(stringResource(R.string.stats_median), decimal(scores.median, locale), points))
        add(Tile(stringResource(R.string.stats_worst), stats.worstRound.value(), stats.worstRound.date(locale)))
        add(Tile(stringResource(R.string.stats_best), stats.bestRound.value(), stats.bestRound.date(locale)))
        add(
            Tile(
                stringResource(R.string.stats_deviation),
                decimal(scores.standardDeviation, locale),
                stringResource(R.string.stats_regularity),
            ),
        )
        if (player.scope == StatsScope.ALL_GAMES) {
            add(
                Tile(
                    stringResource(R.string.stats_final_score),
                    stats.averageFinalScore?.roundToInt()?.toString() ?: none,
                    stringResource(R.string.stats_per_game),
                ),
            )
        }
        add(
            Tile(
                stringResource(R.string.stats_papayoo),
                if (stats.papayooKnownRounds ==
                    0
                ) {
                    none
                } else {
                    stringResource(R.string.stats_percent, percent(stats.papayooTaken, stats.papayooKnownRounds))
                },
                stringResource(R.string.stats_papayoo_sub, stats.papayooTaken, stats.papayooKnownRounds),
            ),
        )
        add(
            Tile(
                stringResource(R.string.stats_bets),
                if (stats.betsPlaced == 0) none else "${stats.betsWon} / ${stats.betsPlaced}",
                if (stats.betsPlaced ==
                    0
                ) {
                    ""
                } else {
                    stringResource(R.string.stats_percent, percent(stats.betsWon, stats.betsPlaced))
                },
            ),
        )
        add(
            Tile(
                stringResource(R.string.stats_grand_slams),
                stats.grandSlams.toString(),
                stringResource(R.string.stats_grand_slams_sub),
            ),
        )
        add(
            Tile(
                stringResource(R.string.stats_zero_rounds),
                stats.roundsWithoutPoints.toString(),
                stringResource(R.string.stats_percent, percent(stats.roundsWithoutPoints, rounds)),
            ),
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        tiles.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { TileCard(it, Modifier.weight(1f)) }
                if (pair.size == 1) Box(Modifier.weight(1f))
            }
        }
    }
}

private fun RoundHighlight?.value(): String = this?.total?.toString() ?: "—"

private fun RoundHighlight?.date(locale: Locale): String = this?.let {
    DateTimeFormatter.ofPattern(
        "d MMM yyyy",
        locale,
    ).format(Instant.ofEpochMilli(it.playedAt).atZone(ZoneId.systemDefault()))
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

/** Libellé d'une tranche : « ≤0 », « 1–20 », « 121+ ». */
private fun binLabel(bin: Pair<Int?, Int?>): String = when {
    bin.first == null -> "≤${bin.second}"
    bin.second == null -> "${bin.first}+"
    else -> "${bin.first}–${bin.second}"
}

@Composable
internal fun DistributionCard(distribution: List<Int>) {
    val max = distribution.maxOrNull()?.takeIf { it > 0 } ?: 1
    val labels = RoundBins.BINS.map(::binLabel)
    val description = labels.zip(distribution).joinToString(", ") { (label, count) -> "$label : $count" }
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.stats_distribution), style = MaterialTheme.typography.titleMedium)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BAR_AREA.dp)
                    .semantics { contentDescription = description },
            ) {
                distribution.forEach { count ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clearAndSetSemantics {},
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(count.toString(), style = MaterialTheme.typography.labelSmall)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((BAR_HEIGHT * count / max).dp)
                                .background(
                                    if (count ==
                                        max
                                    ) {
                                        MaterialTheme.colorScheme.tertiary
                                    } else {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    },
                                    RoundedCornerShape(
                                        topStart = 6.dp,
                                        topEnd = 6.dp,
                                        bottomStart = 2.dp,
                                        bottomEnd = 2.dp,
                                    ),
                                ),
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.clearAndSetSemantics {}) {
                labels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
internal fun RecentPlacesCard(places: List<Int>) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                stringResource(R.string.stats_recent_places, places.size),
                style = MaterialTheme.typography.titleMedium,
            )
            val colors = MaterialTheme.colorScheme
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                places.forEach { place ->
                    val first = place == 1
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (first) colors.primary else colors.surfaceContainerHighest,
                        contentColor = if (first) colors.onPrimary else colors.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(place.toString(), style = ScoreTextStyle.copy(fontSize = 15.sp))
                        }
                    }
                }
                repeat(PlayerStats.RECENT_PLACES - places.size) { Box(Modifier.weight(1f)) }
            }
            Text(
                stringResource(R.string.stats_recent_places_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private const val PERCENT = 100
private const val BAR_AREA = 130
private const val BAR_HEIGHT = 100
