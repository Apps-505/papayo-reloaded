package com.leclaude.papayooreloaded.domain.stats

import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.rules.BetOutcome
import com.leclaude.papayooreloaded.domain.rules.GameProgress

/**
 * Une partie vue par les statistiques.
 *
 * @property finished terminée (cible atteinte ou arrêt manuel).
 * @property playedAt date de la partie (millisecondes) : ordre chronologique et date des manches remarquables.
 */
data class GameForStats(val progress: GameProgress, val finished: Boolean, val playedAt: Long = 0L)

/** Une manche remarquable (meilleure ou pire) : son résultat et la date de sa partie. */
data class RoundHighlight(val total: Int, val playedAt: Long)

/**
 * Statistiques d'un joueur sur un ensemble de parties.
 *
 * Les scores de manche sont les résultats de manche (après Grand Chelem, bonus et paris), sur les seules manches
 * où il était présent ; le score d'arrivée d'un joueur qui rejoint une partie n'est pas une manche.
 * Par défaut, les manches copiées depuis une autre partie (partie dupliquée) sont ignorées,
 * pour ne pas compter deux fois la même manche ; les statistiques d'une seule partie les incluent.
 *
 * @property roundScores résumé des résultats de manche, null si aucune manche jouée.
 * @property bestRound plus petit résultat de manche ; [worstRound] le plus grand.
 * @property distribution nombre de manches par tranche de [RoundBins.BINS].
 * @property roundsWithoutPoints manches où le joueur n'a ramassé aucun point dans ses plis.
 * @property papayooTaken manches où il a ramassé le Papayoo, parmi [papayooKnownRounds],
 *   manches où le détenteur du Papayoo a été saisi.
 * @property gamesPlayed parties où il figure, terminées ou non, même s'il les a quittées en cours.
 * @property gamesFinished parties terminées où il est encore présent à la fin : base des victoires et des places.
 * @property wins parties terminées où il est premier, seul ou ex æquo.
 * @property averagePlace place moyenne sur les parties terminées.
 * @property averageFinalScore score final moyen sur les parties terminées.
 * @property recentPlaces places des [RECENT_PLACES] dernières parties terminées, de la plus ancienne à la plus récente.
 */
data class PlayerStats(
    val player: PlayerId,
    val roundScores: ValueSummary?,
    val bestRound: RoundHighlight?,
    val worstRound: RoundHighlight?,
    val distribution: List<Int>,
    val roundsWithoutPoints: Int,
    val papayooTaken: Int,
    val papayooKnownRounds: Int,
    val betsPlaced: Int,
    val betsWon: Int,
    val grandSlams: Int,
    val gamesPlayed: Int,
    val gamesFinished: Int,
    val wins: Int,
    val averagePlace: Double?,
    val averageFinalScore: Double?,
    val recentPlaces: List<Int>,
) {
    companion object {
        const val RECENT_PLACES = 10

        fun of(player: PlayerId, games: List<GameForStats>, includeInherited: Boolean = false): PlayerStats {
            val played = games.filter { player in it.progress.allPlayers }.sortedBy { it.playedAt }
            val rounds = played.flatMap { game ->
                game.progress.rounds
                    .filter { player in it.rules.players && (includeInherited || !it.record.inherited) }
                    .map { game.playedAt to it }
            }
            val scores = rounds.map { (_, round) -> round.score.players.getValue(player) }
            val totals = rounds.map { (date, round) -> RoundHighlight(round.score.totalOf(player), date) }
            // Places et score final : seulement s'il est encore là à la fin (un joueur parti est hors classement).
            val finished = played.filter { it.finished && player in it.progress.totals }
            val places = finished.map { game -> game.progress.ranking.first { it.player == player }.place }
            return PlayerStats(
                player = player,
                roundScores = ValueSummary.of(totals.map { it.total }),
                bestRound = totals.minByOrNull { it.total },
                worstRound = totals.maxByOrNull { it.total },
                distribution = RoundBins.count(totals.map { it.total }),
                roundsWithoutPoints = scores.count { it.trickPoints == 0 },
                papayooTaken = rounds.count { (_, round) -> round.record.input.papayooHolder == player },
                papayooKnownRounds = rounds.count { (_, round) -> round.record.input.papayooHolder != null },
                betsPlaced = scores.count { it.bet != null },
                betsWon = scores.count { it.bet is BetOutcome.Won },
                grandSlams = rounds.count { (_, round) -> round.score.grandSlam == player },
                gamesPlayed = played.size,
                gamesFinished = finished.size,
                wins = places.count { it == 1 },
                averagePlace = places.takeIf { it.isNotEmpty() }?.average(),
                averageFinalScore = finished.map { it.progress.totals.getValue(player) }
                    .takeIf { it.isNotEmpty() }
                    ?.average(),
                recentPlaces = places.takeLast(RECENT_PLACES),
            )
        }
    }
}
