package com.leclaude.papayooreloaded.feature.history

import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.rules.GameLifecycle
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import com.leclaude.papayooreloaded.feature.newgame.NewGameUiState
import com.leclaude.papayooreloaded.ui.format.DateNames
import com.leclaude.papayooreloaded.ui.format.Dates
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext

/** Filtre de l'historique. */
enum class HistoryFilter { ALL, IN_PROGRESS, FINISHED }

/** Variantes affichées sur une carte de l'historique, dans cet ordre. */
enum class VariantTag {
    GRAND_SLAM,
    PAYOO_ONE,
    BET,
    ROTATION,
    EXACT_SCORE,
    ;

    companion object {
        /** Variantes actives, dans l'ordre d'affichage. */
        fun of(variants: Variants): List<VariantTag> = buildList {
            if (variants.grandSlam) add(GRAND_SLAM)
            if (variants.payooOneBonus) add(PAYOO_ONE)
            if (variants.bet != null) add(BET)
            if (variants.passRotation != null) add(ROTATION)
            if (variants.exactScore) add(EXACT_SCORE)
        }
    }
}

/** Joueur d'une partie de l'historique, dans l'ordre du classement. */
data class HistoryPlayerUi(val name: String, val total: Int, val place: Int, val colorIndex: Int)

/**
 * Partie de l'historique.
 *
 * @property targetReached la cible est atteinte : reprendre impose d'en choisir une plus haute.
 * @property minimumTarget plus petite cible acceptable pour reprendre ou dupliquer.
 * @property grandSlams joueurs ayant réussi un Grand Chelem dans la partie.
 */
data class HistoryGameUi(
    val gameId: Long,
    val createdAt: Long,
    val finished: Boolean,
    val finishedEarly: Boolean,
    val roundsPlayed: Int,
    val target: Int,
    val targetReached: Boolean,
    val minimumTarget: Int,
    val players: List<HistoryPlayerUi>,
    val variants: List<VariantTag>,
    val grandSlams: List<String>,
)

/** Choix de la nouvelle cible avant de reprendre ou de dupliquer une partie. */
data class TargetRequest(val gameId: Long, val action: TargetAction, val currentTarget: Int, val minimumTarget: Int)

enum class TargetAction { RESUME, DUPLICATE }

data class HistoryUiState(
    val loading: Boolean = true,
    val query: String = "",
    val filter: HistoryFilter = HistoryFilter.ALL,
    val games: List<HistoryGameUi> = emptyList(),
    val targetRequest: TargetRequest? = null,
    val deleteRequest: Long? = null,
)

/** Construit les cartes de l'historique ; la recherche porte sur les noms des joueurs et la date affichée. */
object HistoryUiMapper {

    fun map(
        games: List<SavedGame>,
        players: List<Player>,
        filter: HistoryFilter,
        query: String,
        dateText: (Long) -> String,
    ): List<HistoryGameUi> {
        val names = players.associate { it.id to it.name }
        val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return games
            .filter {
                when (filter) {
                    HistoryFilter.ALL -> true
                    HistoryFilter.IN_PROGRESS -> !it.isFinished
                    HistoryFilter.FINISHED -> it.isFinished
                }
            }
            .filter { game ->
                val haystack = (game.progress.allPlayers.map { names[it].orEmpty() } + dateText(game.createdAt))
                    .joinToString(" ")
                    .lowercase()
                words.all { it in haystack }
            }
            .map { game(it, names) }
    }

    private fun game(game: SavedGame, names: Map<PlayerId, String>): HistoryGameUi {
        val progress = game.progress
        return HistoryGameUi(
            gameId = game.id,
            createdAt = game.createdAt,
            finished = game.isFinished,
            finishedEarly = game.isFinished && !progress.isTargetReached,
            roundsPlayed = progress.rounds.size,
            target = game.target,
            targetReached = progress.isTargetReached,
            minimumTarget = GameLifecycle.minimumTarget(progress),
            players = progress.ranking.map { ranked ->
                HistoryPlayerUi(
                    name = names[ranked.player].orEmpty(),
                    total = ranked.total,
                    place = ranked.place,
                    colorIndex = game.progress.allPlayers.indexOf(ranked.player),
                )
            },
            variants = VariantTag.of(game.progress.setup.variants),
            grandSlams = progress.rounds.mapNotNull { it.score.grandSlam }.distinct().map { names[it].orEmpty() },
        )
    }
}

/**
 * Cibles proposées pour reprendre ou dupliquer : la cible actuelle si elle est encore valable,
 * puis l'actuelle +50, +100, +250. Une cible est valable si elle dépasse tous les scores.
 */
object TargetChoices {
    val STEPS = listOf(50, 100, 250)

    data class Choice(val target: Int, val step: Int, val valid: Boolean)

    fun of(request: TargetRequest): List<Choice> = (listOf(0) + STEPS).map { step ->
        val target = request.currentTarget + step
        Choice(target = target, step = step, valid = target >= request.minimumTarget)
    }

    /** Cible tapée, si c'est un nombre valable. */
    fun parse(text: String, request: TargetRequest): Int? =
        text.trim().toIntOrNull()?.takeIf { it >= request.minimumTarget && it <= NewGameUiState.MAX_TARGET }

    /** Première cible valable, sélectionnée par défaut. */
    fun default(request: TargetRequest): Int? = of(request).firstOrNull { it.valid }?.target
}

/** Date d'une partie telle qu'affichée et cherchée : « dim. 20 déc. 2026 ». */
object HistoryDates {
    fun format(millis: Long, names: DateNames, zone: TimeZone = TimeZoneContext.System.currentTimeZone()): String =
        Dates.weekdayDayMonthYear(millis, names, zone)
}
