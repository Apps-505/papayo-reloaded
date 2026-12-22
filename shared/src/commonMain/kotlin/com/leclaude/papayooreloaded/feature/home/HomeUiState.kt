package com.leclaude.papayooreloaded.feature.home

import com.leclaude.papayooreloaded.data.settings.ThemeMode
import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.rules.GameLifecycle
import com.leclaude.papayooreloaded.domain.rules.SavedGame

/** État de l'écran d'accueil. */
data class HomeUiState(
    val loading: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val currentGame: CurrentGameUi? = null,
    val recentGames: List<RecentGameUi> = emptyList(),
)

/** Partie en cours : classement du moment. */
data class CurrentGameUi(val gameId: Long, val roundsPlayed: Int, val target: Int, val ranking: List<RankingRowUi>)

/** [progress] : part de la cible déjà atteinte, entre 0 et 1. [colorIndex] : place autour de la table. */
data class RankingRowUi(val name: String, val total: Int, val place: Int, val progress: Float, val colorIndex: Int)

/** Partie terminée récente. */
data class RecentGameUi(
    val gameId: Long,
    val winners: List<String>,
    val playerCount: Int,
    val roundsPlayed: Int,
    val finishedAt: Long,
    val grandSlam: Boolean,
    val finishedEarly: Boolean,
)

/** Construit l'état de l'accueil à partir des parties et des joueurs. */
object HomeUiMapper {
    const val RECENT_GAMES = 3

    fun map(games: List<SavedGame>, players: List<Player>, themeMode: ThemeMode = ThemeMode.SYSTEM): HomeUiState {
        val names = players.associate { it.id to it.name }
        return HomeUiState(
            loading = false,
            themeMode = themeMode,
            currentGame = GameLifecycle.current(games)?.let { currentGame(it, names) },
            recentGames = games
                .filter { it.isFinished }
                .sortedByDescending { it.finish?.at }
                .take(RECENT_GAMES)
                .map { recentGame(it, names) },
        )
    }

    private fun currentGame(game: SavedGame, names: Map<PlayerId, String>): CurrentGameUi {
        val progress = game.progress
        return CurrentGameUi(
            gameId = game.id,
            roundsPlayed = progress.rounds.size,
            target = game.target,
            ranking = progress.ranking.map { ranked ->
                RankingRowUi(
                    name = names[ranked.player].orEmpty(),
                    total = ranked.total,
                    place = ranked.place,
                    progress = (ranked.total.toFloat() / game.target).coerceIn(0f, 1f),
                    colorIndex = progress.allPlayers.indexOf(ranked.player),
                )
            },
        )
    }

    private fun recentGame(game: SavedGame, names: Map<PlayerId, String>): RecentGameUi {
        val progress = game.progress
        return RecentGameUi(
            gameId = game.id,
            winners = progress.allPlayers.filter { it in progress.winners }.map { names[it].orEmpty() },
            playerCount = progress.setup.players.size,
            roundsPlayed = progress.rounds.size,
            finishedAt = game.finish?.at ?: game.createdAt,
            grandSlam = progress.rounds.any { it.score.grandSlam != null },
            finishedEarly = !progress.isTargetReached,
        )
    }
}

/** Fenêtres ouvertes depuis le menu ⋮. */
internal enum class HomeDialog { ABOUT, IOS_INSTALL }
