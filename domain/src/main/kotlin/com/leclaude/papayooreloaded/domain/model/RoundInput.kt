package com.leclaude.papayooreloaded.domain.model

/**
 * Ce qui a été saisi à la fin d'une manche.
 *
 * @property trickPoints points des plis de chaque joueur (Payoos et Papayoo ramassés), avant bonus et paris.
 * @property papayooSuit couleur tirée au dé, si elle a été saisie.
 * @property papayooHolder joueur qui a ramassé le Papayoo, si connu (sert aux statistiques).
 * @property payooOneHolder joueur qui a ramassé le Payoo 1 ; obligatoire avec la variante « Payoo 1 bonus ».
 * @property bets annonces des joueurs qui ont parié, en points.
 */
data class RoundInput(
    val trickPoints: Map<PlayerId, Int>,
    val papayooSuit: Suit? = null,
    val papayooHolder: PlayerId? = null,
    val payooOneHolder: PlayerId? = null,
    val bets: Map<PlayerId, Int> = emptyMap(),
)
