package com.leclaude.papayooreloaded.domain.model

/**
 * Ce qui est saisi au début d'une manche, avant de la jouer : couleur du Papayoo (facultative) et paris.
 * Enregistré pour survivre à la fermeture de l'application ; effacé quand la manche est validée.
 */
data class RoundDraft(val papayooSuit: Suit? = null, val bets: Map<PlayerId, Int> = emptyMap()) {
    val isEmpty: Boolean get() = papayooSuit == null && bets.isEmpty()

    companion object {
        val EMPTY = RoundDraft()
    }
}
