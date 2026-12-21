package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.model.PlayerId

/** Issue d'un pari. */
sealed interface BetOutcome {
    val announced: Int

    /** Points ajoutés au score de la manche (négatifs si le pari est réussi). */
    val adjustment: Int

    data class Won(override val announced: Int) : BetOutcome {
        override val adjustment: Int get() = -announced
    }

    data class Lost(override val announced: Int, val penalty: Int) : BetOutcome {
        override val adjustment: Int get() = penalty
    }
}

/**
 * Détail du score d'un joueur pour une manche.
 *
 * @property trickPoints points des plis saisis.
 * @property basePoints points comptés après un éventuel Grand Chelem (0 pour son auteur, 250 pour les autres).
 * @property payooOneBonus −10 avec la variante « Payoo 1 bonus » pour qui a ramassé le 1, sinon 0.
 */
data class PlayerRoundScore(val trickPoints: Int, val basePoints: Int, val payooOneBonus: Int, val bet: BetOutcome?) {
    val total: Int get() = basePoints + payooOneBonus + (bet?.adjustment ?: 0)
}

/** Résultat d'une manche. [grandSlam] désigne l'auteur d'un Grand Chelem, s'il y en a un. */
data class RoundScore(val players: Map<PlayerId, PlayerRoundScore>, val grandSlam: PlayerId?) {
    fun totalOf(player: PlayerId): Int = players.getValue(player).total
}
