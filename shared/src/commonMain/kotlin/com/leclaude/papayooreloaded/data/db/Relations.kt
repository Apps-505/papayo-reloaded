package com.leclaude.papayooreloaded.data.db

import androidx.room3.Embedded
import androidx.room3.Relation

data class RoundWithScores(
    @Embedded val round: RoundEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["round_id"])
    val scores: List<RoundScoreEntity>,
)

/** Une partie avec ses joueurs et ses manches, lue en une seule transaction. */
data class GameWithDetails(
    @Embedded val game: GameEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["game_id"])
    val players: List<GamePlayerEntity>,
    @Relation(entity = RoundEntity::class, parentColumns = ["id"], entityColumns = ["game_id"])
    val rounds: List<RoundWithScores>,
    @Relation(parentColumns = ["id"], entityColumns = ["game_id"])
    val draftBets: List<DraftBetEntity> = emptyList(),
)
