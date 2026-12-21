package com.leclaude.papayooreloaded.feature.round

import com.leclaude.papayooreloaded.domain.model.PassRotation
import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.rules.DealRules
import com.leclaude.papayooreloaded.domain.rules.PassPlanner
import com.leclaude.papayooreloaded.domain.rules.SavedGame

/** Sens de l'écart à une manche : décalage vers la gauche (1 = voisin de gauche), ou aucun écart. */
sealed interface PassDirection {
    data object None : PassDirection

    data object Left : PassDirection

    data object Right : PassDirection

    /** Gauche + [extra] places. */
    data class LeftPlus(val extra: Int) : PassDirection

    companion object {
        fun of(offset: Int?, playerCount: Int, rotation: PassRotation?): PassDirection = when {
            offset == null -> None
            offset == 1 -> Left
            offset == playerCount - 1 && rotation !is PassRotation.Progressive -> Right
            else -> LeftPlus(offset - 1)
        }
    }
}

/** Un joueur à la table. [colorIndex] : sa place. */
data class SeatUi(val id: PlayerId, val name: String, val colorIndex: Int)

data class PassUi(val from: SeatUi, val to: SeatUi)

/**
 * Début d'une manche : donneur, écart, couleur du Papayoo et paris.
 *
 * @property bets annonce de chaque joueur qui parie (les autres n'apparaissent pas).
 */
data class RoundStartUi(
    val gameId: Long,
    val roundNumber: Int,
    val dealer: String,
    val direction: PassDirection,
    val nextDirection: PassDirection,
    val cardsToPass: Int,
    val passes: List<PassUi>,
    val seats: List<SeatUi>,
    val papayooSuit: Suit?,
    val betsEnabled: Boolean,
    val bets: Map<PlayerId, Int>,
)

data class RoundStartUiState(val loading: Boolean = true, val round: RoundStartUi? = null)

object RoundStartUiMapper {
    fun map(game: SavedGame, players: List<Player>): RoundStartUi {
        val names = players.associate { it.id to it.name }
        val seating = game.setup.players
        val seats = seating.mapIndexed { index, id -> SeatUi(id, names[id].orEmpty(), index) }
        val rotation = game.setup.variants.passRotation
        val round = game.progress.nextRoundNumber
        val direction = { number: Int ->
            PassDirection.of(PassPlanner.seatOffset(number, seating.size, rotation), seating.size, rotation)
        }
        return RoundStartUi(
            gameId = game.id,
            roundNumber = round,
            dealer = names[game.setup.dealer(round)].orEmpty(),
            direction = direction(round),
            nextDirection = direction(round + 1),
            cardsToPass = DealRules.cardsToPass(seating.size),
            passes = PassPlanner.passes(round, seating, rotation).map { pass ->
                PassUi(from = seats[seating.indexOf(pass.from)], to = seats[seating.indexOf(pass.to)])
            },
            seats = seats,
            papayooSuit = game.draft.papayooSuit,
            betsEnabled = game.setup.variants.bet != null,
            bets = game.draft.bets,
        )
    }
}
