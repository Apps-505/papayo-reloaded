package com.leclaude.papayooreloaded.screenshots

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.domain.rules.FinishState
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import com.leclaude.papayooreloaded.feature.history.HistoryActions
import com.leclaude.papayooreloaded.feature.history.HistoryDates
import com.leclaude.papayooreloaded.feature.history.HistoryFilter
import com.leclaude.papayooreloaded.feature.history.HistoryScreen
import com.leclaude.papayooreloaded.feature.history.HistoryUiMapper
import com.leclaude.papayooreloaded.feature.history.HistoryUiState
import com.leclaude.papayooreloaded.feature.players.PlayersScreen
import com.leclaude.papayooreloaded.feature.players.PlayersUiMapper
import com.leclaude.papayooreloaded.feature.stats.PlayerStatsScreen
import com.leclaude.papayooreloaded.feature.stats.PlayerStatsUiMapper
import com.leclaude.papayooreloaded.feature.stats.StatsScope
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.ids
import com.leclaude.papayooreloaded.testing.SampleGames.round
import com.leclaude.papayooreloaded.testing.TestDateNames
import kotlinx.datetime.TimeZone
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class HistoryStatsScreenshotTest : ScreenshotTest() {

    private val day = 86_400_000L
    private val start = 1_765_000_000_000L

    private fun finished(id: Long, daysAgo: Int, target: Int, vararg rounds: IntArray): SavedGame = SampleGames.game(
        rounds.map {
            round(*it, papayoo = it.indexOfFirst { p -> p >= 40 }.coerceAtLeast(0))
        },
        target,
        id,
    )
        .copy(createdAt = start - daysAgo * day, finish = FinishState(start - daysAgo * day + 1, manual = false))

    private val games = listOf(
        SampleGames.game(
            listOf(round(15, 52, 6, 169, 8, payooOne = 4, papayoo = 3), round(40, 60, 70, 40, 40, papayoo = 2)),
        ).copy(id = 9, createdAt = start),
        finished(
            8,
            7,
            250,
            intArrayOf(60, 50, 40, 50, 50),
            intArrayOf(10, 90, 50, 60, 40),
            intArrayOf(80, 60, 50, 40, 20),
        ),
        finished(7, 14, 200, intArrayOf(10, 10, 10, 210, 10)),
        finished(
            6,
            21,
            250,
            intArrayOf(50, 50, 50, 50, 50),
            intArrayOf(5, 45, 100, 60, 40),
            intArrayOf(120, 40, 50, 20, 20),
        ),
        finished(5, 28, 150, intArrayOf(30, 120, 40, 40, 20), intArrayOf(40, 50, 60, 50, 50)),
    )

    @Test
    fun history() = capture("history") {
        val cards = HistoryUiMapper.map(games, SampleGames.players, HistoryFilter.ALL, "") {
            HistoryDates.format(it, TestDateNames.ENGLISH, TimeZone.UTC)
        }
        HistoryScreen(HistoryUiState(loading = false, games = cards), HistoryActions())
    }

    @Test
    @Config(qualifiers = "+fr")
    fun deleteGame() = capture("history_delete_fr", screen = true) {
        HistoryScreen(HistoryUiState(loading = false, deleteRequest = 1), HistoryActions())
    }

    @Test
    fun players() = capture("players") {
        PlayersScreen(PlayersUiMapper.map(games, SampleGames.players), onOpenPlayer = {})
    }

    @Test
    fun statsAllGames() = capture("stats_all_games") {
        PlayerStatsScreen(
            PlayerStatsUiMapper.map(ids[2], StatsScope.ALL_GAMES, games, SampleGames.players),
            onBack = {},
            onScope = {},
            onPlayer = {},
        )
    }

    @Test
    fun statsCurrentGame() = capture("stats_current_game", darkTheme = true) {
        PlayerStatsScreen(
            PlayerStatsUiMapper.map(ids[2], StatsScope.CURRENT_GAME, games, SampleGames.players),
            onBack = {},
            onScope = {},
            onPlayer = {},
        )
    }
}
