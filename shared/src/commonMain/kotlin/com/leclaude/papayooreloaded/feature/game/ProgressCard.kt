package com.leclaude.papayooreloaded.feature.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.game_progression
import com.leclaude.papayooreloaded.resources.game_round_short
import com.leclaude.papayooreloaded.resources.game_series_detail
import com.leclaude.papayooreloaded.resources.game_tap_hint
import com.leclaude.papayooreloaded.ui.components.SectionTitle
import com.leclaude.papayooreloaded.ui.components.playerColor
import com.leclaude.papayooreloaded.ui.theme.ScoreTextStyle
import org.jetbrains.compose.resources.stringResource

/** Graphe de progression, légende cliquable et détail du joueur sélectionné. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressCard(game: GameUi, selected: Int?, onSelect: (Int?) -> Unit) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle(stringResource(Res.string.game_progression))
            ScoreChart(series = game.series, target = game.target, selected = selected, onSelect = onSelect)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                game.series.forEachIndexed { index, series ->
                    FilterChip(
                        selected = selected == index,
                        onClick = { onSelect(if (selected == index) null else index) },
                        label = { Text(series.name) },
                        leadingIcon = {
                            Box(
                                Modifier
                                    .size(width = 14.dp, height = 4.dp)
                                    .background(playerColor(series.colorIndex), RoundedCornerShape(2.dp)),
                            )
                        },
                    )
                }
            }
            val current = selected?.let { game.series.getOrNull(it) }
            if (current == null) {
                Text(
                    text = stringResource(Res.string.game_tap_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                SeriesDetail(current)
            }
        }
    }
}

/** Score cumulé après chaque manche (en grand) et résultat de la manche (en petit). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeriesDetail(series: ScoreSeries) {
    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerHighest) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(Res.string.game_series_detail, series.name),
                style = MaterialTheme.typography.labelLarge,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                series.rounds.forEachIndexed { index, result ->
                    val total = series.points[index + 1]
                    // Manche jouée sans ce joueur : pas de case.
                    if (result == null || total == null) return@forEachIndexed
                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surface) {
                        Column(
                            modifier = Modifier
                                .width(DETAIL_CELL_WIDTH.dp)
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = stringResource(Res.string.game_round_short, index + 1),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(total.toString(), style = ScoreTextStyle)
                            Text(
                                text = signed(result),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private const val DETAIL_CELL_WIDTH = 48
