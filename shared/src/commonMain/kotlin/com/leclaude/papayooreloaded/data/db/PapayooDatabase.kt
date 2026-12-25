package com.leclaude.papayooreloaded.data.db

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor

/**
 * Base de l'application. Toute modification du schéma incrémente [version] et fournit une migration
 * (automatique quand Room sait la déduire), testée à partir des schémas exportés dans `shared/schemas/`.
 */
@Database(
    entities = [
        PlayerEntity::class,
        GameEntity::class,
        GamePlayerEntity::class,
        RoundEntity::class,
        RoundScoreEntity::class,
        LastVariantsEntity::class,
        DraftBetEntity::class,
        DraftScoreEntity::class,
        AppSettingsEntity::class,
        SetupChangeEntity::class,
        SetupChangePlayerEntity::class,
    ],
    version = 7,
    exportSchema = true,
    autoMigrations = [
        // 2 : premier donneur, sens de rotation, saisie du début de manche, réglages (colonnes et tables ajoutées).
        AutoMigration(from = 1, to = 2),
        // 3 : dernière activité d'une partie, dernier export, report du rappel de sauvegarde (colonnes ajoutées).
        AutoMigration(from = 2, to = 3),
        // 4 : changements de paramètres en cours de partie (tables ajoutées).
        AutoMigration(from = 3, to = 4),
        // 5 : icône des joueurs (colonne ajoutée ; les icônes sont tirées au démarrage suivant).
        AutoMigration(from = 4, to = 5),
        // 6 : sauvegarde de fin de partie, restauration au démarrage, avertissement de stockage (réglages).
        AutoMigration(from = 5, to = 6),
        // 7 : saisie de fin de manche pas encore validée (table et colonne ajoutées).
        AutoMigration(from = 6, to = 7),
    ],
)
@ConstructedBy(PapayooDatabaseConstructor::class)
abstract class PapayooDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao

    abstract fun gameDao(): GameDao

    abstract fun lastVariantsDao(): LastVariantsDao

    abstract fun settingsDao(): SettingsDao

    companion object {
        const val NAME = "papayoo.db"
    }
}

/** Constructeur de la base, généré par Room pour chaque plateforme. */
@Suppress("NO_ACTUAL_FOR_EXPECT", "KotlinNoActualForExpect")
expect object PapayooDatabaseConstructor : RoomDatabaseConstructor<PapayooDatabase> {
    override fun initialize(): PapayooDatabase
}
