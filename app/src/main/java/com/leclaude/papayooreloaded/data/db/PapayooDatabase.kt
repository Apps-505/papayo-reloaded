package com.leclaude.papayooreloaded.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Base de l'application. Toute modification du schéma incrémente [version] et fournit une migration,
 * testée à partir des schémas exportés dans `app/schemas/`.
 */
@Database(
    entities = [
        PlayerEntity::class,
        GameEntity::class,
        GamePlayerEntity::class,
        RoundEntity::class,
        RoundScoreEntity::class,
        LastVariantsEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class PapayooDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao

    abstract fun gameDao(): GameDao

    abstract fun lastVariantsDao(): LastVariantsDao

    companion object {
        const val NAME = "papayoo.db"
    }
}
