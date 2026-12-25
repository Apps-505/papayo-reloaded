package com.leclaude.papayooreloaded.data.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

/** Requêtes des parties, de leurs joueurs et de leurs manches (un DAO regroupe naturellement beaucoup de requêtes). */
@Suppress("TooManyFunctions")
@Dao
abstract class GameDao {

    @Transaction
    @Query("SELECT * FROM games ORDER BY created_at DESC, id DESC")
    abstract fun observeAll(): Flow<List<GameWithDetails>>

    @Transaction
    @Query("SELECT * FROM games WHERE id = :gameId")
    abstract fun observe(gameId: Long): Flow<GameWithDetails?>

    @Transaction
    @Query("SELECT * FROM games WHERE id = :gameId")
    abstract suspend fun get(gameId: Long): GameWithDetails?

    @Insert
    abstract suspend fun insertGame(game: GameEntity): Long

    @Update
    abstract suspend fun updateGame(game: GameEntity)

    @Insert
    abstract suspend fun insertPlayers(players: List<GamePlayerEntity>)

    @Insert
    abstract suspend fun insertRound(round: RoundEntity): Long

    @Insert
    abstract suspend fun insertScores(scores: List<RoundScoreEntity>)

    @Query("DELETE FROM rounds WHERE id = :roundId")
    abstract suspend fun deleteRound(roundId: Long)

    @Transaction
    @Query("SELECT * FROM games ORDER BY created_at, id")
    abstract suspend fun getAll(): List<GameWithDetails>

    @Query("DELETE FROM games")
    abstract suspend fun deleteAll()

    @Query("UPDATE games SET last_activity_at = :at WHERE id = :gameId")
    abstract suspend fun touch(gameId: Long, at: Long)

    @Query("DELETE FROM games WHERE id = :gameId")
    abstract suspend fun deleteGame(gameId: Long)

    @Transaction
    @Query("SELECT * FROM games WHERE source_game_id = :gameId")
    abstract suspend fun copiesOf(gameId: Long): List<GameWithDetails>

    @Query("UPDATE rounds SET inherited = :inherited WHERE id = :roundId")
    abstract suspend fun setRoundInherited(roundId: Long, inherited: Boolean)

    @Query("UPDATE games SET draft_papayoo_suit = :suit WHERE id = :gameId")
    abstract suspend fun updateDraftSuit(gameId: Long, suit: String?)

    @Query("DELETE FROM draft_bets WHERE game_id = :gameId")
    abstract suspend fun deleteDraftBets(gameId: Long)

    @Insert
    abstract suspend fun insertDraftBets(bets: List<DraftBetEntity>)

    @Query("UPDATE games SET draft_detailed = :detailed WHERE id = :gameId")
    abstract suspend fun updateDraftDetailed(gameId: Long, detailed: Boolean)

    @Query("DELETE FROM draft_scores WHERE game_id = :gameId")
    abstract suspend fun deleteDraftScores(gameId: Long)

    @Insert
    abstract suspend fun insertDraftScores(scores: List<DraftScoreEntity>)

    @Insert
    abstract suspend fun insertChange(change: SetupChangeEntity): Long

    @Insert
    abstract suspend fun insertChangePlayers(players: List<SetupChangePlayerEntity>)

    @Query("DELETE FROM setup_changes WHERE game_id = :gameId AND before_round >= :fromRound")
    abstract suspend fun deleteChangesFrom(gameId: Long, fromRound: Int)

    /** Ajoute un changement de paramètres et ses joueurs, en une transaction. */
    @Transaction
    open suspend fun insertChangeWithPlayers(change: SetupChangeEntity, players: List<SetupChangePlayerEntity>) {
        val changeId = insertChange(change)
        insertChangePlayers(players.map { it.copy(changeId = changeId) })
    }

    /** Remplace la saisie du début de manche, en une transaction. */
    @Transaction
    open suspend fun replaceDraft(gameId: Long, suit: String?, bets: List<DraftBetEntity>) {
        updateDraftSuit(gameId, suit)
        deleteDraftBets(gameId)
        insertDraftBets(bets)
    }

    /** Remplace la saisie de fin de manche, en une transaction. */
    @Transaction
    open suspend fun replaceEntry(gameId: Long, detailed: Boolean, scores: List<DraftScoreEntity>) {
        updateDraftDetailed(gameId, detailed)
        deleteDraftScores(gameId)
        insertDraftScores(scores)
    }

    /** Crée une partie et place ses joueurs, en une transaction. */
    @Transaction
    open suspend fun createGame(game: GameEntity, seating: List<Long>): Long {
        val gameId = insertGame(game)
        insertPlayers(seating.mapIndexed { seat, playerId -> GamePlayerEntity(gameId, seat, playerId) })
        return gameId
    }

    /** Ajoute une manche et ses scores, en une transaction. */
    @Transaction
    open suspend fun insertRoundWithScores(round: RoundEntity, scores: List<RoundScoreEntity>): Long {
        val roundId = insertRound(round)
        insertScores(scores.map { it.copy(roundId = roundId) })
        return roundId
    }

    /** Remplace une manche (correction) en gardant son numéro, en une transaction. */
    @Transaction
    open suspend fun replaceRound(oldRoundId: Long, round: RoundEntity, scores: List<RoundScoreEntity>) {
        deleteRound(oldRoundId)
        insertRoundWithScores(round, scores)
    }
}
