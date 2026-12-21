package com.leclaude.papayooreloaded.domain.rules

/** Valeurs des cartes qui comptent des points. */
object PapayooDeck {
    /** Les Payoos vont de 1 à 20 et valent leur nombre de points. */
    const val PAYOO_MIN = 1
    const val PAYOO_MAX = 20

    /** Le 7 de la couleur tirée au dé. */
    const val PAPAYOO_VALUE = 40

    /** Somme des Payoos (210) et du Papayoo (40). Les cartes retirées à 7 ou 8 joueurs ne comptent pas. */
    const val ROUND_TOTAL = (PAYOO_MIN + PAYOO_MAX) * PAYOO_MAX / 2 + PAPAYOO_VALUE

    /** Payoo qui déclenche le bonus de la variante « Payoo 1 bonus ». */
    const val PAYOO_ONE = 1
}
