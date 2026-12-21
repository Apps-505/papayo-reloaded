package com.leclaude.papayooreloaded.data.repository

import com.leclaude.papayooreloaded.domain.model.Player
import kotlinx.coroutines.flow.Flow

/** Joueurs connus de l'application. */
interface PlayerRepository {
    /** Joueurs par ordre alphabétique (sans tenir compte de la casse). */
    fun observePlayers(): Flow<List<Player>>

    /**
     * Ajoute un joueur. Le nom est nettoyé des espaces autour ; il doit être non vide et unique
     * (sans tenir compte de la casse), sinon le résultat est un échec.
     */
    suspend fun addPlayer(name: String): Result<Player>
}

/** Erreurs à l'ajout d'un joueur. */
sealed class PlayerNameError(message: String) : IllegalArgumentException(message) {
    class Blank : PlayerNameError("Le nom est vide")

    class AlreadyUsed(val name: String) : PlayerNameError("Le nom « $name » est déjà pris")
}
