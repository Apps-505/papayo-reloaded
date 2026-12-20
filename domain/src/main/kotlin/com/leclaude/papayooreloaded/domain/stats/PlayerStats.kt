package com.leclaude.papayooreloaded.domain.stats

import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.rules.BetOutcome
import com.leclaude.papayooreloaded.domain.rules.GameProgress

/** Une partie vue par les statistiques. [finished] : terminée (cible atteinte ou arrêt manuel). */
data class GameForStats(val progress: GameProgress, val finished: Boolean)

/**
 * Statistiques d'un joueur sur un ensemble de parties.
 *
 * Les scores de manche sont les résultats de manche (après Grand Chelem, bonus et paris).
 * Les manches copiées depuis une autre partie (partie dupliquée) sont ignorées,
 * pour ne pas compter deux fois la même manche.
 *
 * @property roundScores résumé des résultats de manche, null si aucune manche jouée.
 * @property roundsWithoutPoints manches où le joueur n'a ramassé aucun point dans ses plis.
 * @property papayooTaken manches où il a ramassé le Papayoo (si le détenteur a été saisi).
 * @property gamesPlayed parties où il figure, terminées ou non.
 * @property gamesFinished parties terminées où il figure : base des victoires et des places.
 * @property wins parties terminées où il est premier, seul ou ex æquo.
 * @property averagePlace place moyenne sur les parties terminées.
 * @property averageFinalScore score final moyen sur les parties terminées.
 */
data class PlayerStats(
    val player: PlayerId,
    val roundScores: ValueSummary?,
    val roundsWithoutPoints: Int,
    val papayooTaken: Int,
    val betsPlaced: Int,
    val betsWon: Int,
    val grandSlams: Int,
    val gamesPlayed: Int,
    val gamesFinished: Int,
    val wins: Int,
    val averagePlace: Double?,
    val averageFinalScore: Double?,
) {
    companion object {
        fun of(player: PlayerId, games: List<GameForStats>): PlayerStats {
            val played = games.filter { player in it.progress.setup.players }
            val rounds = played.flatMap { it.progress.rounds }.filterNot { it.record.inherited }
            val scores = rounds.map { it.score.players.getValue(player) }
            val finished = played.filter { it.finished }
            val places = finished.map { game -> game.progress.ranking.first { it.player == player }.place }
            return PlayerStats(
                player = player,
                roundScores = ValueSummary.of(scores.map { it.total }),
                roundsWithoutPoints = scores.count { it.trickPoints == 0 },
                papayooTaken = rounds.count { it.record.input.papayooHolder == player },
                betsPlaced = scores.count { it.bet != null },
                betsWon = scores.count { it.bet is BetOutcome.Won },
                grandSlams = rounds.count { it.score.grandSlam == player },
                gamesPlayed = played.size,
                gamesFinished = finished.size,
                wins = places.count { it == 1 },
                averagePlace = places.takeIf { it.isNotEmpty() }?.average(),
                averageFinalScore = finished.map { it.progress.totals.getValue(player) }
                    .takeIf { it.isNotEmpty() }
                    ?.average(),
            )
        }
    }
}
