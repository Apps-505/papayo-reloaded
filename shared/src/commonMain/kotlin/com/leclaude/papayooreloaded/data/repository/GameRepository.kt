package com.leclaude.papayooreloaded.data.repository

import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.EntryDraft
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.VariantChoice
import com.leclaude.papayooreloaded.domain.rules.GameEdit
import com.leclaude.papayooreloaded.domain.rules.GameEditing
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import kotlinx.coroutines.flow.Flow

/**
 * Parties et manches. Toutes les règles (validation, fin de partie, cibles) viennent du domaine ;
 * une opération refusée lève une [IllegalArgumentException].
 */
@Suppress("TooManyFunctions") // Une fonction par opération sur une partie.
interface GameRepository {
    /**
     * Identifiant de chaque partie qui vient de se terminer (cible atteinte ou arrêt manuel) pendant que
     * l'application est ouverte : déclenche la sauvegarde de fin de partie.
     */
    val finishedGames: Flow<Long>

    /** Toutes les parties, de la plus récente à la plus ancienne. */
    fun observeGames(): Flow<List<SavedGame>>

    fun observeGame(gameId: Long): Flow<SavedGame?>

    /**
     * Crée une partie. [seating] suit le sens des aiguilles d'une montre.
     * Les variantes enregistrées sont celles de [variantChoice] ([VariantChoice.effective]),
     * et ce choix devient le dernier choix proposé.
     */
    suspend fun createGame(
        seating: List<PlayerId>,
        target: Int,
        variantChoice: VariantChoice,
        firstDealer: PlayerId = seating.first(),
        dealerRotation: DealerRotation = DealerRotation.CLOCKWISE,
    ): Long

    /** Enregistre la saisie du début de la manche en cours (couleur du Papayoo, paris). */
    suspend fun saveDraft(gameId: Long, draft: RoundDraft)

    /** Enregistre la saisie de fin de la manche en cours, pas encore validée. */
    suspend fun saveEntry(gameId: Long, entry: EntryDraft)

    /** Derniers réglages de variantes, pour pré-remplir une nouvelle partie. */
    suspend fun lastVariantChoice(): VariantChoice

    /**
     * Ajoute la manche suivante et efface la saisie de la manche en cours (début et fin).
     * La partie se termine si la cible est atteinte.
     */
    suspend fun addRound(gameId: Long, input: RoundInput)

    /** Corrige la manche [number] (à partir de 1) ; la fin de partie est recalculée. */
    suspend fun replaceRound(gameId: Long, number: Int, input: RoundInput)

    /**
     * Modifie les paramètres d'une partie en cours à partir de la prochaine manche (voir [GameEditing]) :
     * joueurs, variantes, donneur, sens, cible. Une manche commencée est gardée si seules les variantes ou la cible
     * changent, effacée sinon.
     */
    suspend fun editGame(gameId: Long, edit: GameEdit)

    /**
     * Supprime la dernière manche ; la fin de partie est recalculée. Un changement de paramètres prévu
     * après elle est supprimé aussi.
     */
    suspend fun deleteLastRound(gameId: Long)

    /** Termine la partie sans attendre la cible ; le classement est celui du moment. */
    suspend fun finishGame(gameId: Long)

    /**
     * Rouvre une partie terminée. Si un score atteint la cible, [newTarget] doit la relever
     * au-dessus de tous les scores.
     */
    suspend fun resumeGame(gameId: Long, newTarget: Int? = null)

    /** Note que la partie vient d'être ouverte pour être jouée : elle devient la partie en cours de l'accueil. */
    suspend fun touchGame(gameId: Long)

    /**
     * Crée une copie en cours de la partie, avec toutes ses manches (marquées héritées), ses changements de paramètres
     * et la même cible, ou [newTarget] (mêmes conditions que [resumeGame]). Renvoie l'id de la copie.
     */
    suspend fun duplicateGame(gameId: Long, newTarget: Int? = null): Long

    /**
     * Supprime une partie, ses manches et sa saisie en cours.
     * Dans ses copies, les manches héritées d'elle qu'elle avait jouées elle-même cessent d'être héritées :
     * elles comptent de nouveau, une fois, dans les statistiques.
     */
    suspend fun deleteGame(gameId: Long)
}
