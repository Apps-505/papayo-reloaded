package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.model.PlayerId

/** Points des plis qui restent à attribuer dans une manche, et ce qu'on peut en déduire. */
object MissingPoints {

    /** Points restants sur 250 ; négatif si la saisie dépasse. */
    fun remaining(entered: Map<PlayerId, Int>): Int = PapayooDeck.ROUND_TOTAL - entered.values.sum()

    /**
     * Points à proposer aux joueurs de [players] absents de [entered] : le reste s'il n'en manque qu'un,
     * 0 à chacun si les 250 points sont déjà atteints. Vide si on ne peut rien déduire.
     */
    fun suggest(entered: Map<PlayerId, Int>, players: List<PlayerId>): Map<PlayerId, Int> {
        val missing = players.filterNot { it in entered }
        val remaining = remaining(entered)
        return when {
            remaining < 0 -> emptyMap()
            missing.size == 1 || remaining == 0 -> missing.associateWith { remaining }
            else -> emptyMap()
        }
    }
}
