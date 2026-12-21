package com.leclaude.papayooreloaded.data.db

import androidx.room.Embedded
import androidx.room.Relation

data class RoundWithScores(
    @Embedded val round: RoundEntity,
    @Relation(parentColumn = "id", entityColumn = "round_id")
    val scores: List<RoundScoreEntity>,
)

/** Une partie avec ses joueurs et ses manches, lue en une seule transaction. */
data class GameWithDetails(
    @Embedded val game: GameEntity,
    @Relation(parentColumn = "id", entityColumn = "game_id")
    val players: List<GamePlayerEntity>,
    @Relation(entity = RoundEntity::class, parentColumn = "id", entityColumn = "game_id")
    val rounds: List<RoundWithScores>,
    @Relation(parentColumn = "id", entityColumn = "game_id")
    val draftBets: List<DraftBetEntity> = emptyList(),
)
