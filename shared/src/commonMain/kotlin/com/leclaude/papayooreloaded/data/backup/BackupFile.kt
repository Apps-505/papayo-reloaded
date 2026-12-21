package com.leclaude.papayooreloaded.data.backup

import kotlinx.serialization.Serializable

/**
 * Fichier de sauvegarde (JSON). Les identifiants n'ont de sens qu'à l'intérieur du fichier :
 * ils relient parties, places, manches et joueurs. Les codes texte (variantes, couleur, sens) sont ceux de la base.
 *
 * Évolution : ajouter des champs facultatifs garde la [version] ; tout autre changement l'incrémente,
 * et l'import d'une version plus récente que [CURRENT_VERSION] est refusé.
 */
@Serializable
data class BackupFile(
    val format: String = FORMAT,
    val version: Int = CURRENT_VERSION,
    val exportedAt: Long,
    val players: List<BackupPlayer>,
    val games: List<BackupGame>,
) {
    companion object {
        const val FORMAT = "papayoo-reloaded"

        /** 2 : changements de paramètres en cours de partie (`BackupGame.changes`), icône des joueurs. */
        const val CURRENT_VERSION = 2
    }
}

/** [icon] : identifiant de l'icône du joueur ; absent des fichiers d'avant les icônes. */
@Serializable
data class BackupPlayer(val id: Long, val name: String, val icon: String? = null)

/** [seats] : joueurs dans le sens des aiguilles d'une montre. [sourceGameId] : partie d'origine d'une copie. */
@Serializable
data class BackupGame(
    val id: Long,
    val createdAt: Long,
    val lastActivityAt: Long,
    val target: Int,
    val finishedAt: Long? = null,
    val finishedManually: Boolean = false,
    val sourceGameId: Long? = null,
    val seats: List<Long>,
    val firstDealer: Long,
    val dealerRotation: String,
    val variants: BackupVariants,
    val rounds: List<BackupRound>,
    val draft: BackupDraft? = null,
    /** Depuis la version 2 ; absent d'un fichier version 1. */
    val changes: List<BackupChange> = emptyList(),
)

/**
 * Changement de paramètres valable à partir de la manche [beforeRound].
 * [seats] : joueurs présents ensuite ; [arrivals] : score de départ de ceux qui arrivent ou reviennent.
 */
@Serializable
data class BackupChange(
    val beforeRound: Int,
    val seats: List<Long>,
    val nextDealer: Long,
    val dealerRotation: String,
    val variants: BackupVariants,
    val arrivals: List<BackupArrival> = emptyList(),
    val previousTarget: Int? = null,
    val target: Int? = null,
)

@Serializable
data class BackupArrival(val player: Long, val score: Int)

@Serializable
data class BackupVariants(
    val grandSlam: Boolean = false,
    val payooOneBonus: Boolean = false,
    val betPenalty: String? = null,
    val betPenaltyPoints: Int? = null,
    val passRotation: String? = null,
    val passNoPassRound: Boolean = false,
    val exactScore: Boolean = false,
)

@Serializable
data class BackupRound(
    val target: Int,
    val inherited: Boolean = false,
    val papayooSuit: String? = null,
    val papayooHolder: Long? = null,
    val payooOneHolder: Long? = null,
    val scores: List<BackupScore>,
)

@Serializable
data class BackupScore(val player: Long, val trickPoints: Int, val bet: Int? = null)

@Serializable
data class BackupDraft(val papayooSuit: String? = null, val bets: List<BackupBet> = emptyList())

@Serializable
data class BackupBet(val player: Long, val bet: Int)
