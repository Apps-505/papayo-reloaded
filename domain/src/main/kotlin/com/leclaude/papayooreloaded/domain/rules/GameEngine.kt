package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.Variants

/**
 * Joueurs (dans l'ordre autour de la table), variantes et distribution d'une partie.
 *
 * @property firstDealer joueur qui distribue la première manche.
 * @property dealerRotation sens dans lequel la distribution tourne ensuite.
 */
data class GameSetup(
    val players: List<PlayerId>,
    val variants: Variants,
    val firstDealer: PlayerId = players.first(),
    val dealerRotation: DealerRotation = DealerRotation.CLOCKWISE,
) {
    init {
        require(DealRules.isValidPlayerCount(players.size)) { "Nombre de joueurs invalide : ${players.size}" }
        require(players.distinct().size == players.size) { "Un joueur figure deux fois" }
        require(firstDealer in players) { "Le premier donneur doit être un joueur de la partie" }
    }

    /** Joueur qui distribue la manche [roundNumber] (à partir de 1). */
    fun dealer(roundNumber: Int): PlayerId {
        require(roundNumber >= 1) { "Les manches sont numérotées à partir de 1 : $roundNumber" }
        val step = when (dealerRotation) {
            DealerRotation.CLOCKWISE -> 1
            DealerRotation.COUNTERCLOCKWISE -> -1
        }
        val index = players.indexOf(firstDealer) + step * (roundNumber - 1)
        return players[index.mod(players.size)]
    }
}

/**
 * Une manche enregistrée.
 *
 * @property target score cible en vigueur quand la manche a été jouée. La cible peut être relevée
 * pour reprendre une partie terminée ; garder la cible de chaque manche évite de réécrire
 * l'historique de la variante « Score exact ».
 * @property inherited vrai pour une manche copiée depuis une autre partie (partie dupliquée) :
 * elle compte dans les scores mais pas dans les statistiques.
 */
data class RoundRecord(val input: RoundInput, val target: Int, val inherited: Boolean = false)

/**
 * Une manche calculée.
 *
 * @property halved joueurs dont le score a été divisé par deux (variante « Score exact »).
 * @property totalsAfter scores cumulés après cette manche.
 */
data class ProgressRound(
    val number: Int,
    val record: RoundRecord,
    val score: RoundScore,
    val halved: Set<PlayerId>,
    val totalsAfter: Map<PlayerId, Int>,
)

/** État d'une partie après ses manches. */
data class GameProgress(
    val setup: GameSetup,
    val rounds: List<ProgressRound>,
    val totals: Map<PlayerId, Int>,
    val target: Int,
) {
    /** Vrai dès qu'un joueur atteint ou dépasse la cible : la partie est alors terminée. */
    val isTargetReached: Boolean get() = totals.values.any { it >= target }

    val ranking: List<RankedPlayer> get() = Ranking.of(totals)

    val winners: Set<PlayerId> get() = Ranking.winners(totals)

    /** Numéro de la prochaine manche à jouer. */
    val nextRoundNumber: Int get() = rounds.size + 1

    /** Points restants avant la cible pour [player] (négatif si elle est dépassée). */
    fun remainingBeforeTarget(player: PlayerId): Int = target - totals.getValue(player)
}

/** Rejoue les manches d'une partie pour obtenir scores cumulés, classement et fin de partie. */
object GameEngine {

    private const val HALF = 2

    fun progress(setup: GameSetup, records: List<RoundRecord>, currentTarget: Int): GameProgress {
        require(currentTarget > 0) { "La cible doit être positive : $currentTarget" }
        val totals = setup.players.associateWith { 0 }.toMutableMap()
        val rounds = records.mapIndexed { index, record ->
            val score = RoundScorer.score(record.input, setup.players, setup.variants)
            setup.players.forEach { totals[it] = totals.getValue(it) + score.totalOf(it) }
            val halved = applyExactScore(totals, record.target, setup.variants)
            ProgressRound(
                number = index + 1,
                record = record,
                score = score,
                halved = halved,
                totalsAfter = totals.toMap(),
            )
        }
        return GameProgress(setup = setup, rounds = rounds, totals = totals.toMap(), target = currentTarget)
    }

    /** Divise par deux (arrondi inférieur) le score de qui tombe pile sur la cible. */
    private fun applyExactScore(totals: MutableMap<PlayerId, Int>, target: Int, variants: Variants): Set<PlayerId> {
        if (!variants.exactScore) return emptySet()
        val halved = totals.filterValues { it == target }.keys
        halved.forEach { totals[it] = Math.floorDiv(target, HALF) }
        return halved
    }
}
