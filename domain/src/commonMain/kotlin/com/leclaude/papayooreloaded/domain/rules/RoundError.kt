package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.model.PlayerId

/** Raisons pour lesquelles une saisie de manche ne peut pas être validée. */
sealed interface RoundError {
    /** Les points ne sont pas saisis pour tous les joueurs de la partie, ou pour un joueur inconnu. */
    data object PlayersMismatch : RoundError

    data class NegativePoints(val player: PlayerId) : RoundError

    /** La somme des points des plis doit faire 250. */
    data class WrongTotal(val actual: Int) : RoundError

    data object PayooOneHolderMissing : RoundError

    /** Le joueur désigné pour le Payoo 1 ou le Papayoo n'a pas assez de points pour l'avoir ramassé. */
    data class HolderWithoutPoints(val player: PlayerId) : RoundError

    data object BetsNotAllowed : RoundError

    data class InvalidBet(val player: PlayerId) : RoundError
}
