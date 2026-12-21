package com.leclaude.papayooreloaded.domain.model

/**
 * Variantes retenues pour une partie. [NONE] correspond aux règles de base :
 * c'est ce qu'enregistre une partie créée avec l'interrupteur « Variantes » désactivé.
 */
data class Variants(
    /** Tous les Payoos et le Papayoo : 0 pour ce joueur, 250 pour chacun des autres. */
    val grandSlam: Boolean = false,
    /** Le Payoo 1 garde sa valeur et donne en plus un bonus de −10 à qui le ramasse. */
    val payooOneBonus: Boolean = false,
    /** Paris facultatifs sur les points de la manche ; null si la variante est désactivée. */
    val bet: BetVariant? = null,
    /** Destinataire de l'écart qui change à chaque manche ; null : toujours à gauche. */
    val passRotation: PassRotation? = null,
    /** Tomber pile sur la cible divise le score par deux (arrondi inférieur). */
    val exactScore: Boolean = false,
) {
    companion object {
        val NONE = Variants()
    }
}

/** Réglage de la variante Pari : pénalité appliquée quand l'annonce est ratée. */
data class BetVariant(val missPenalty: BetPenalty)

/** Pénalité d'un pari raté. */
sealed interface BetPenalty {
    /** Points de pénalité pour une annonce de [announced] points. */
    fun pointsFor(announced: Int): Int

    /** Pénalité égale à l'annonce. */
    data object EqualToBet : BetPenalty {
        override fun pointsFor(announced: Int): Int = announced
    }

    /** Pénalité fixe, configurable en début de partie. */
    data class Fixed(val points: Int = DEFAULT_POINTS) : BetPenalty {
        init {
            require(points >= 0) { "La pénalité ne peut pas être négative : $points" }
        }

        override fun pointsFor(announced: Int): Int = points

        companion object {
            const val DEFAULT_POINTS = 20
        }
    }
}

/** Modes de rotation de l'écart. */
sealed interface PassRotation {
    /**
     * Gauche, puis droite, puis gauche… Jamais « en face ».
     * Avec [withNoPassRound], le cycle devient gauche, droite, manche sans écart.
     */
    data class LeftRight(val withNoPassRound: Boolean = false) : PassRotation

    /** Gauche, gauche +1, gauche +2… jusqu'au voisin de droite, puis une manche sans écart. */
    data object Progressive : PassRotation
}
