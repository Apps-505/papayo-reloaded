package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.model.PlayerId

/**
 * Saisie détaillée : on coche les Payoos de chaque joueur et qui a le Papayoo,
 * et l'on en déduit les points des plis.
 *
 * @property payoos Payoos ramassés par chaque joueur (valeurs de 1 à 20).
 * @property papayooHolder joueur qui a ramassé le Papayoo, null tant qu'il n'est pas désigné.
 */
data class CardTally(val payoos: Map<PlayerId, Set<Int>>, val papayooHolder: PlayerId?) {
    init {
        require(payoos.values.flatten().all { it in PapayooDeck.PAYOO_MIN..PapayooDeck.PAYOO_MAX }) {
            "Un Payoo vaut de ${PapayooDeck.PAYOO_MIN} à ${PapayooDeck.PAYOO_MAX}"
        }
    }

    /** Payoos cochés chez plusieurs joueurs à la fois. */
    val duplicatedPayoos: Set<Int>
        get() = payoos.values.flatten().groupingBy { it }.eachCount().filterValues { it > 1 }.keys

    /** Payoos qui ne sont encore attribués à personne. */
    val unassignedPayoos: Set<Int>
        get() = (PapayooDeck.PAYOO_MIN..PapayooDeck.PAYOO_MAX).toSet() - payoos.values.flatten().toSet()

    /** Vrai quand chaque Payoo a exactement un propriétaire et que le Papayoo est attribué. */
    val isComplete: Boolean
        get() = duplicatedPayoos.isEmpty() && unassignedPayoos.isEmpty() && papayooHolder != null

    val payooOneHolder: PlayerId?
        get() = payoos.entries.firstOrNull { PapayooDeck.PAYOO_ONE in it.value }?.key

    /** Points des plis de chacun des [players]. */
    fun trickPoints(players: List<PlayerId>): Map<PlayerId, Int> = players.associateWith { player ->
        val payooPoints = payoos[player].orEmpty().sum()
        val papayooPoints = if (player == papayooHolder) PapayooDeck.PAPAYOO_VALUE else 0
        payooPoints + papayooPoints
    }
}
