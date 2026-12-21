package com.leclaude.papayooreloaded.feature.game

import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.rules.SavedGame

/** État de l'écran d'une partie. */
data class GameUiState(val loading: Boolean = true, val game: GameUi? = null)

/**
 * Une partie affichée.
 *
 * @property players noms dans l'ordre autour de la table ; l'index sert de couleur.
 * @property series scores cumulés de chaque joueur après chaque manche, dans l'ordre de [players].
 * @property rounds résultats de chaque manche (dans l'ordre de [players]).
 */
data class GameUi(
    val gameId: Long,
    val createdAt: Long,
    val target: Int,
    val finished: Boolean,
    val players: List<String>,
    val ranking: List<GameRankingRow>,
    val series: List<ScoreSeries>,
    val rounds: List<RoundRow>,
    val winners: List<String>,
    val nextRound: Int,
    val nextDealer: String,
)

data class GameRankingRow(
    val playerId: PlayerId,
    val name: String,
    val colorIndex: Int,
    val total: Int,
    val place: Int,
    val lastRound: Int?,
    val remaining: Int,
)

/** [cumulative] : score après chaque manche ; [rounds] : résultat de chaque manche. */
data class ScoreSeries(val name: String, val colorIndex: Int, val cumulative: List<Int>, val rounds: List<Int>)

data class RoundRow(val number: Int, val results: List<Int>, val inherited: Boolean)

/** Construit l'état de l'écran d'une partie à partir de la partie enregistrée. */
object GameUiMapper {

    fun map(game: SavedGame, players: List<Player>): GameUi {
        val names: Map<PlayerId, String> = players.associate { it.id to it.name }
        val seating = game.setup.players
        val progress = game.progress
        val lastRound = progress.rounds.lastOrNull()
        return GameUi(
            gameId = game.id,
            createdAt = game.createdAt,
            target = game.target,
            finished = game.isFinished,
            players = seating.map { names[it].orEmpty() },
            ranking = progress.ranking.map { ranked ->
                GameRankingRow(
                    playerId = ranked.player,
                    name = names[ranked.player].orEmpty(),
                    colorIndex = seating.indexOf(ranked.player),
                    total = ranked.total,
                    place = ranked.place,
                    lastRound = lastRound?.score?.totalOf(ranked.player),
                    remaining = progress.remainingBeforeTarget(ranked.player),
                )
            },
            series = seating.mapIndexed { index, player ->
                ScoreSeries(
                    name = names[player].orEmpty(),
                    colorIndex = index,
                    cumulative = progress.rounds.map { it.totalsAfter.getValue(player) },
                    rounds = progress.rounds.map { it.score.totalOf(player) },
                )
            },
            rounds = progress.rounds.map { round ->
                RoundRow(
                    number = round.number,
                    results = seating.map { round.score.totalOf(it) },
                    inherited = round.record.inherited,
                )
            },
            winners = if (game.isFinished) {
                seating.filter {
                    it in progress.winners
                }.map { names[it].orEmpty() }
            } else {
                emptyList()
            },
            nextRound = progress.nextRoundNumber,
            nextDealer = names[game.setup.dealer(progress.nextRoundNumber)].orEmpty(),
        )
    }
}
