package com.leclaude.papayooreloaded.data.db

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(tableName = "players", indices = [Index(value = ["name"], unique = true)])
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    /** Identifiant de l'icône (catalogue `PlayerIcons`) ; null avant la version 5 du schéma, jusqu'au tirage. */
    val icon: String? = null,
)

/**
 * Réglages de variantes, intégrés dans une partie et dans les derniers choix.
 * Les valeurs énumérées sont stockées en texte (voir `VariantsMapper`).
 */
data class VariantsColumns(
    @ColumnInfo(name = "grand_slam") val grandSlam: Boolean,
    @ColumnInfo(name = "payoo_one_bonus") val payooOneBonus: Boolean,
    @ColumnInfo(name = "bet_penalty") val betPenalty: String?,
    @ColumnInfo(name = "bet_penalty_points") val betPenaltyPoints: Int?,
    @ColumnInfo(name = "pass_rotation") val passRotation: String?,
    @ColumnInfo(name = "pass_no_pass_round") val passNoPassRound: Boolean,
    @ColumnInfo(name = "exact_score") val exactScore: Boolean,
)

@Entity(
    tableName = "games",
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["source_game_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("source_game_id")],
)
data class GameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    val target: Int,
    @ColumnInfo(name = "finished_at") val finishedAt: Long?,
    @ColumnInfo(name = "finished_manually") val finishedManually: Boolean,
    @ColumnInfo(name = "source_game_id") val sourceGameId: Long?,
    @Embedded(prefix = "variant_") val variants: VariantsColumns,
    /** Premier donneur ; null (parties de la version 1 du schéma) : le premier joueur placé. */
    @ColumnInfo(name = "first_dealer_id") val firstDealerId: Long? = null,
    /** Sens de rotation du donneur (`DealerRotation`) ; null : sens horaire. */
    @ColumnInfo(name = "dealer_rotation") val dealerRotation: String? = null,
    /** Couleur du Papayoo saisie au début de la manche en cours. */
    @ColumnInfo(name = "draft_papayoo_suit") val draftPapayooSuit: String? = null,
    /** Dernière utilisation (millisecondes) ; 0 (parties d'avant la version 3 du schéma) : inconnue. */
    @ColumnInfo(name = "last_activity_at", defaultValue = "0") val lastActivityAt: Long = 0,
    /** Fin de manche en cours saisie en mode détaillé. */
    @ColumnInfo(name = "draft_detailed", defaultValue = "0") val draftDetailed: Boolean = false,
)

/** Place d'un joueur autour de la table : `seat` croît dans le sens des aiguilles d'une montre. */
@Entity(
    tableName = "game_players",
    primaryKeys = ["game_id", "seat"],
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["game_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["player_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index(value = ["game_id", "player_id"], unique = true), Index("player_id")],
)
data class GamePlayerEntity(
    @ColumnInfo(name = "game_id") val gameId: Long,
    val seat: Int,
    @ColumnInfo(name = "player_id") val playerId: Long,
)

@Entity(
    tableName = "rounds",
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["game_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["papayoo_holder_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["payoo_one_holder_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["game_id", "number"], unique = true),
        Index("papayoo_holder_id"),
        Index("payoo_one_holder_id"),
    ],
)
data class RoundEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "game_id") val gameId: Long,
    val number: Int,
    val target: Int,
    val inherited: Boolean,
    @ColumnInfo(name = "papayoo_suit") val papayooSuit: String?,
    @ColumnInfo(name = "papayoo_holder_id") val papayooHolderId: Long?,
    @ColumnInfo(name = "payoo_one_holder_id") val payooOneHolderId: Long?,
)

/** Points des plis d'un joueur pour une manche, et son annonce s'il a parié. */
@Entity(
    tableName = "round_scores",
    primaryKeys = ["round_id", "player_id"],
    foreignKeys = [
        ForeignKey(
            entity = RoundEntity::class,
            parentColumns = ["id"],
            childColumns = ["round_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["player_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("player_id")],
)
data class RoundScoreEntity(
    @ColumnInfo(name = "round_id") val roundId: Long,
    @ColumnInfo(name = "player_id") val playerId: Long,
    @ColumnInfo(name = "trick_points") val trickPoints: Int,
    val bet: Int?,
)

/** Une seule ligne (id 0) : derniers réglages de variantes choisis. */
@Entity(tableName = "last_variants")
data class LastVariantsEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val enabled: Boolean,
    @Embedded(prefix = "variant_") val variants: VariantsColumns,
) {
    companion object {
        const val SINGLE_ROW_ID = 0
    }
}

/** Pari annoncé au début de la manche en cours, avant de la jouer. */
@Entity(
    tableName = "draft_bets",
    primaryKeys = ["game_id", "player_id"],
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["game_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["player_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("player_id")],
)
data class DraftBetEntity(
    @ColumnInfo(name = "game_id") val gameId: Long,
    @ColumnInfo(name = "player_id") val playerId: Long,
    val bet: Int,
)

/** Saisie de fin de manche d'un joueur, pas encore validée (`EntryDraft`). */
@Entity(
    tableName = "draft_scores",
    primaryKeys = ["game_id", "player_id"],
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["game_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["player_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("player_id")],
)
data class DraftScoreEntity(
    @ColumnInfo(name = "game_id") val gameId: Long,
    @ColumnInfo(name = "player_id") val playerId: Long,
    /** Points des plis (saisie rapide) ; null : pas encore saisis. */
    @ColumnInfo(name = "trick_points") val trickPoints: Int?,
    @ColumnInfo(name = "has_papayoo") val hasPapayoo: Boolean,
    @ColumnInfo(name = "has_payoo_one") val hasPayooOne: Boolean,
    /** Payoos cochés (saisie détaillée) : le bit n vaut 1 si le Payoo n est coché. */
    val payoos: Int,
    @ColumnInfo(name = "has_detail_papayoo") val hasDetailPapayoo: Boolean,
    /** Joueur affiché en saisie détaillée. */
    @ColumnInfo(name = "is_detail_player") val isDetailPlayer: Boolean,
)

/** Une seule ligne (id 0) : réglages de l'application. */
@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    /** Thème choisi (`ThemeMode`) ; null : suivre le téléphone. */
    @ColumnInfo(name = "theme_mode") val themeMode: String?,
    /** Date du dernier export des données ; null : jamais exporté. */
    @ColumnInfo(name = "last_export_at") val lastExportAt: Long? = null,
    /** Rappel de sauvegarde reporté jusqu'à cette date. */
    @ColumnInfo(name = "backup_snoozed_until") val backupSnoozedUntil: Long? = null,
    /** Fichier de la sauvegarde automatique de fin de partie (adresse propre à la plateforme) ; null : pas choisi. */
    @ColumnInfo(name = "auto_backup_uri") val autoBackupUri: String? = null,
    /** Sauvegarde proposée en fin de partie (navigateur sans sauvegarde automatique) ; false : « Ne plus proposer ». */
    @ColumnInfo(name = "propose_backup", defaultValue = "1") val proposeBackup: Boolean = true,
    /** La proposition de restaurer une sauvegarde au démarrage a reçu une réponse : elle ne revient plus. */
    @ColumnInfo(name = "restore_offer_done", defaultValue = "0") val restoreOfferDone: Boolean = false,
    /** Le message « Pensez à sauvegarder » (données non protégées par le navigateur) a été montré. */
    @ColumnInfo(name = "storage_warning_shown", defaultValue = "0") val storageWarningShown: Boolean = false,
) {
    companion object {
        const val SINGLE_ROW_ID = 0
    }
}

/**
 * Changement de paramètres d'une partie commencée, valable à partir de la manche `before_round`
 * (voir `SetupChange`). Les joueurs présents ensuite sont dans `setup_change_players`.
 */
@Entity(
    tableName = "setup_changes",
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["game_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["next_dealer_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index(value = ["game_id", "before_round"], unique = true), Index("next_dealer_id")],
)
data class SetupChangeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "game_id") val gameId: Long,
    @ColumnInfo(name = "before_round") val beforeRound: Int,
    @Embedded(prefix = "variant_") val variants: VariantsColumns,
    /** Donneur de la manche `before_round`. */
    @ColumnInfo(name = "next_dealer_id") val nextDealerId: Long,
    @ColumnInfo(name = "dealer_rotation") val dealerRotation: String,
    /** Cible avant et après le changement ; null si elle ne change pas. */
    @ColumnInfo(name = "previous_target") val previousTarget: Int?,
    val target: Int?,
)

/** Joueur présent après un changement, à sa place autour de la table ; `arrival_score` s'il arrive ou revient. */
@Entity(
    tableName = "setup_change_players",
    primaryKeys = ["change_id", "seat"],
    foreignKeys = [
        ForeignKey(
            entity = SetupChangeEntity::class,
            parentColumns = ["id"],
            childColumns = ["change_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["player_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index(value = ["change_id", "player_id"], unique = true), Index("player_id")],
)
data class SetupChangePlayerEntity(
    @ColumnInfo(name = "change_id") val changeId: Long,
    val seat: Int,
    @ColumnInfo(name = "player_id") val playerId: Long,
    @ColumnInfo(name = "arrival_score") val arrivalScore: Int?,
)
