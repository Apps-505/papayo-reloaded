package com.leclaude.papayooreloaded.domain.rules

/**
 * Distribution selon le nombre de joueurs, d'après la règle officielle :
 *
 * | Joueurs | Cartes retirées | Cartes par joueur | Écart |
 * |---|---|---|---|
 * | 3 | aucune | 20 | 5 |
 * | 4 | aucune | 15 | 5 |
 * | 5 | aucune | 12 | 4 |
 * | 6 | aucune | 10 | 3 |
 * | 7 | les quatre « 1 » des couleurs | 8 | 3 |
 * | 8 | les quatre « 1 » des couleurs | 7 | 3 |
 */
object DealRules {
    const val MIN_PLAYERS = 3
    const val MAX_PLAYERS = 8

    private const val DECK_SIZE = 60
    private const val SUIT_ONES = 4
    private const val FIRST_PLAYER_COUNT_WITHOUT_ONES = 7

    private val cardsToPassByPlayers = mapOf(3 to 5, 4 to 5, 5 to 4, 6 to 3, 7 to 3, 8 to 3)

    /** Vrai si l'on retire les quatre cartes « 1 » des couleurs (pas le Payoo 1). */
    fun removesSuitOnes(playerCount: Int): Boolean {
        requireValid(playerCount)
        return playerCount >= FIRST_PLAYER_COUNT_WITHOUT_ONES
    }

    fun cardsPerPlayer(playerCount: Int): Int {
        val deck = if (removesSuitOnes(playerCount)) DECK_SIZE - SUIT_ONES else DECK_SIZE
        return deck / playerCount
    }

    fun cardsToPass(playerCount: Int): Int {
        requireValid(playerCount)
        return cardsToPassByPlayers.getValue(playerCount)
    }

    fun isValidPlayerCount(playerCount: Int): Boolean = playerCount in MIN_PLAYERS..MAX_PLAYERS

    private fun requireValid(playerCount: Int) {
        require(isValidPlayerCount(playerCount)) {
            "Le Papayoo se joue de $MIN_PLAYERS à $MAX_PLAYERS joueurs, pas $playerCount"
        }
    }
}
