package com.leclaude.papayooreloaded.feature.game

import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.rules.GameEngine
import com.leclaude.papayooreloaded.domain.rules.GameLifecycle
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import com.leclaude.papayooreloaded.domain.rules.SetupChange
import com.leclaude.papayooreloaded.feature.history.TargetRequest
import com.leclaude.papayooreloaded.feature.history.VariantTag

/** État de l'écran d'une partie ; [targetRequest] : choix de la cible pour reprendre ou dupliquer. */
data class GameUiState(val loading: Boolean = true, val game: GameUi? = null, val targetRequest: TargetRequest? = null)

/**
 * Une partie affichée.
 *
 * @property targetReached la cible est atteinte : reprendre impose d'en choisir une plus haute.
 * @property minimumTarget plus petite cible acceptable pour reprendre ou dupliquer.
 * @property players noms de tous les joueurs ayant pris part à la partie, dans l'ordre de leur arrivée ;
 *   l'index sert de couleur et d'ordre des colonnes.
 * @property series scores de chaque joueur, dans l'ordre de [players].
 * @property rounds résultats de chaque manche (dans l'ordre de [players]).
 * @property changes changements de paramètres, affichés dans le tableau avant leur manche.
 * @property departed joueurs partis en cours de partie, hors classement.
 */
data class GameUi(
    val gameId: Long,
    val createdAt: Long,
    val target: Int,
    val targetReached: Boolean,
    val minimumTarget: Int,
    val finished: Boolean,
    val players: List<String>,
    val ranking: List<GameRankingRow>,
    val series: List<ScoreSeries>,
    val rounds: List<RoundRow>,
    val winners: List<String>,
    val nextRound: Int,
    val nextDealer: String,
    val changes: List<ChangeRow> = emptyList(),
    val departed: List<DepartedRow> = emptyList(),
)

data class GameRankingRow(
    val playerId: PlayerId,
    val name: String,
    val colorIndex: Int,
    val total: Int,
    val place: Int,
    val lastRound: Int?,
    val remaining: Int,
)

/** Joueur parti en cours de partie, avec son score au moment de son départ. */
data class DepartedRow(val playerId: PlayerId, val name: String, val colorIndex: Int, val total: Int)

/**
 * Courbe d'un joueur.
 *
 * @property points score avant la première manche (index 0) puis après chaque manche ; null quand le joueur
 *   n'est pas dans la partie. Un joueur qui arrive démarre à son score d'arrivée, juste avant sa première manche.
 * @property rounds résultat de chaque manche, null pour une manche qu'il n'a pas jouée.
 */
data class ScoreSeries(val name: String, val colorIndex: Int, val points: List<Int?>, val rounds: List<Int?>)

/** [results] : résultat de chaque joueur, null s'il n'a pas joué cette manche. */
data class RoundRow(val number: Int, val results: List<Int?>, val inherited: Boolean)

/** Changement de paramètres décidé avant la manche [beforeRound]. */
data class ChangeRow(val beforeRound: Int, val items: List<ChangeItem>)

/** Un élément d'un changement de paramètres, dans l'ordre d'affichage. */
sealed interface ChangeItem {
    data class Target(val from: Int, val to: Int) : ChangeItem

    data class Arrival(val name: String, val score: Int) : ChangeItem

    data class Departure(val name: String) : ChangeItem

    /** Ordre autour de la table modifié (mêmes joueurs ou non). */
    data object Seating : ChangeItem

    /** Nouvelles variantes : [tags] vide si plus aucune. */
    data class Variants(val tags: List<VariantTag>) : ChangeItem

    data class Dealer(val name: String) : ChangeItem

    data class Rotation(val rotation: DealerRotation) : ChangeItem
}

/** Construit l'état de l'écran d'une partie à partir de la partie enregistrée. */
object GameUiMapper {

    fun map(game: SavedGame, players: List<Player>): GameUi {
        val names: Map<PlayerId, String> = players.associate { it.id to it.name }
        val progress = game.progress
        val everyone = progress.allPlayers
        val lastRound = progress.rounds.lastOrNull()
        return GameUi(
            gameId = game.id,
            createdAt = game.createdAt,
            target = game.target,
            targetReached = progress.isTargetReached,
            minimumTarget = GameLifecycle.minimumTarget(progress),
            finished = game.isFinished,
            players = everyone.map { names[it].orEmpty() },
            ranking = progress.ranking.map { ranked ->
                GameRankingRow(
                    playerId = ranked.player,
                    name = names[ranked.player].orEmpty(),
                    colorIndex = everyone.indexOf(ranked.player),
                    total = ranked.total,
                    place = ranked.place,
                    lastRound = lastRound?.score?.players?.get(ranked.player)?.total,
                    remaining = progress.remainingBeforeTarget(ranked.player),
                )
            },
            series = everyone.mapIndexed { index, player -> series(game, player, index, names) },
            rounds = progress.rounds.map { round ->
                RoundRow(
                    number = round.number,
                    results = everyone.map { round.score.players[it]?.total },
                    inherited = round.record.inherited,
                )
            },
            winners = if (game.isFinished) {
                everyone.filter { it in progress.winners }.map { names[it].orEmpty() }
            } else {
                emptyList()
            },
            nextRound = progress.nextRoundNumber,
            nextDealer = names[progress.nextRound.dealer].orEmpty(),
            changes = progress.changes.map { change(game, it, names) },
            departed = progress.departed.map { (player, total) ->
                DepartedRow(player, names[player].orEmpty(), everyone.indexOf(player), total)
            },
        )
    }

    private fun series(game: SavedGame, player: PlayerId, colorIndex: Int, names: Map<PlayerId, String>): ScoreSeries {
        val progress = game.progress
        val points = MutableList<Int?>(progress.rounds.size + 1) { null }
        if (player in game.setup.players) points[0] = 0
        progress.changes.forEach { change -> change.arrivals[player]?.let { points[change.beforeRound - 1] = it } }
        progress.rounds.forEach { round -> round.totalsAfter[player]?.let { points[round.number] = it } }
        return ScoreSeries(
            name = names[player].orEmpty(),
            colorIndex = colorIndex,
            points = points,
            rounds = progress.rounds.map { it.score.players[player]?.total },
        )
    }

    /** Ce qui change avant la manche, par rapport à la partie telle qu'elle aurait continué sans ce changement. */
    private fun change(game: SavedGame, change: SetupChange, names: Map<PlayerId, String>): ChangeRow {
        val before = GameEngine.progress(
            game.setup,
            game.records.take(change.beforeRound - 1),
            game.target,
            game.changes.filter { it.beforeRound < change.beforeRound },
        )
        val old = before.setup
        val new = change.setup
        val items = buildList {
            val from = change.previousTarget
            val to = change.target
            if (from != null && to != null) add(ChangeItem.Target(from, to))
            old.players.filterNot { it in new.players }.forEach { add(ChangeItem.Departure(names[it].orEmpty())) }
            change.arrivals.forEach { (player, score) -> add(ChangeItem.Arrival(names[player].orEmpty(), score)) }
            val kept = new.players.filter { it in old.players }
            if (kept != old.players.filter { it in new.players }) add(ChangeItem.Seating)
            if (new.variants != old.variants) add(ChangeItem.Variants(VariantTag.of(new.variants)))
            if (new.firstDealer != before.nextRound.dealer) add(ChangeItem.Dealer(names[new.firstDealer].orEmpty()))
            if (new.dealerRotation != old.dealerRotation) add(ChangeItem.Rotation(new.dealerRotation))
        }
        return ChangeRow(change.beforeRound, items)
    }
}
