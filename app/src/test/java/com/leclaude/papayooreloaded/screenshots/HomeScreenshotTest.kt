package com.leclaude.papayooreloaded.screenshots

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.data.backup.BackupReminder
import com.leclaude.papayooreloaded.feature.home.BackupUiState
import com.leclaude.papayooreloaded.feature.home.CurrentGameUi
import com.leclaude.papayooreloaded.feature.home.HomeScreen
import com.leclaude.papayooreloaded.feature.home.HomeUiState
import com.leclaude.papayooreloaded.feature.home.RankingRowUi
import com.leclaude.papayooreloaded.feature.home.RecentGameUi
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class HomeScreenshotTest : ScreenshotTest() {

    private val withGames = HomeUiState(
        loading = false,
        currentGame = CurrentGameUi(
            gameId = 1,
            roundsPlayed = 6,
            target = 350,
            ranking = listOf(
                RankingRowUi("Léa", 96, 1, 96 / 350f, 4),
                RankingRowUi("Camille", 118, 2, 118 / 350f, 0),
                RankingRowUi("Paul", 164, 3, 164 / 350f, 1),
                RankingRowUi("Julie", 201, 4, 201 / 350f, 2),
                RankingRowUi("Sam", 287, 5, 287 / 350f, 3),
            ),
        ),
        recentGames = listOf(
            RecentGameUi(2, listOf("Julie"), 5, 9, 1_765_700_000_000, grandSlam = true, finishedEarly = false),
            RecentGameUi(
                3,
                listOf("Camille", "Paul"),
                4,
                11,
                1_765_000_000_000,
                grandSlam = false,
                finishedEarly = true,
            ),
        ),
    )

    @Test
    fun withCurrentAndRecentGames() = capture("home_games") { HomeScreen(withGames, onNewGame = {}, onThemeMode = {}) }

    @Test
    fun withCurrentAndRecentGamesDark() = capture("home_games_dark", darkTheme = true) {
        HomeScreen(withGames, onNewGame = {}, onThemeMode = {})
    }

    @Test
    fun firstLaunch() = capture("home_empty") {
        HomeScreen(HomeUiState(loading = false), onNewGame = {}, onThemeMode = {})
    }

    @Test
    @Config(qualifiers = "+fr")
    fun firstLaunchFrenchDark() = capture("home_empty_fr_dark", darkTheme = true) {
        HomeScreen(HomeUiState(loading = false), onNewGame = {}, onThemeMode = {})
    }

    @Test
    @Config(qualifiers = "+fr")
    fun withCurrentAndRecentGamesFrench() = capture("home_games_fr") {
        HomeScreen(withGames, onNewGame = {}, onThemeMode = {})
    }

    @Test
    fun backupReminder() = capture("home_backup_reminder") {
        HomeScreen(
            withGames,
            onNewGame = {},
            onThemeMode = {},
            backup = BackupUiState(reminder = BackupReminder.Reminder(daysSinceExport = 34)),
        )
    }
}
