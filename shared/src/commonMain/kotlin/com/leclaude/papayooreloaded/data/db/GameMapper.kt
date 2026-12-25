package com.leclaude.papayooreloaded.data.db

import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.rules.FinishState
import com.leclaude.papayooreloaded.domain.rules.GameSetup
import com.leclaude.papayooreloaded.domain.rules.RoundRecord
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import com.leclaude.papayooreloaded.domain.rules.SetupChange

/** Conversion entre les lignes de la base et les parties du domaine. */
object GameMapper {

    fun toDomain(details: GameWithDetails): SavedGame {
        val game = details.game
        return SavedGame(
            id = game.id,
            createdAt = game.createdAt,
            setup = setup(details),
            records = details.rounds.sortedBy { it.round.number }.map(::toRecord),
            target = game.target,
            finish = game.finishedAt?.let { FinishState(at = it, manual = game.finishedManually) },
            sourceGameId = game.sourceGameId,
            draft = RoundDraft(
                papayooSuit = game.draftPapayooSuit?.let(Suit::valueOf),
                bets = details.draftBets.associate { PlayerId(it.playerId) to it.bet },
            ),
            lastActivityAt = maxOf(game.lastActivityAt, game.createdAt),
            changes = details.changes.map(::toChange).sortedBy { it.beforeRound },
            entry = EntryMapper.toDomain(game.draftDetailed, details.draftScores),
        )
    }

    fun toChange(details: SetupChangeWithPlayers): SetupChange {
        val change = details.change
        val players = details.players.sortedBy { it.seat }
        return SetupChange(
            beforeRound = change.beforeRound,
            setup = GameSetup(
                players = players.map { PlayerId(it.playerId) },
                variants = VariantsMapper.toDomain(change.variants),
                firstDealer = PlayerId(change.nextDealerId),
                dealerRotation = DealerRotation.valueOf(change.dealerRotation),
            ),
            arrivals = players.mapNotNull { player -> player.arrivalScore?.let { PlayerId(player.playerId) to it } }
                .toMap(),
            previousTarget = change.previousTarget,
            target = change.target,
        )
    }

    /** Ligne d'un changement ; l'identifiant est attribué à l'insertion. */
    fun toChangeEntity(gameId: Long, change: SetupChange): SetupChangeEntity = SetupChangeEntity(
        gameId = gameId,
        beforeRound = change.beforeRound,
        variants = VariantsMapper.toColumns(change.setup.variants),
        nextDealerId = change.setup.firstDealer.value,
        dealerRotation = change.setup.dealerRotation.name,
        previousTarget = change.previousTarget,
        target = change.target,
    )

    /** Joueurs d'un changement ; `changeId` est complété à l'insertion. */
    fun toChangePlayerEntities(change: SetupChange): List<SetupChangePlayerEntity> =
        change.setup.players.mapIndexed { seat, player ->
            SetupChangePlayerEntity(
                changeId = 0,
                seat = seat,
                playerId = player.value,
                arrivalScore = change.arrivals[player],
            )
        }

    private fun setup(details: GameWithDetails): GameSetup {
        val players = details.players.sortedBy { it.seat }.map { PlayerId(it.playerId) }
        return GameSetup(
            players = players,
            variants = VariantsMapper.toDomain(details.game.variants),
            firstDealer = details.game.firstDealerId?.let(::PlayerId) ?: players.first(),
            dealerRotation = details.game.dealerRotation?.let(DealerRotation::valueOf) ?: DealerRotation.CLOCKWISE,
        )
    }

    fun toDraftBets(gameId: Long, draft: RoundDraft): List<DraftBetEntity> =
        draft.bets.map { (player, bet) -> DraftBetEntity(gameId = gameId, playerId = player.value, bet = bet) }

    fun toRecord(round: RoundWithScores): RoundRecord = RoundRecord(
        input = RoundInput(
            trickPoints = round.scores.associate { PlayerId(it.playerId) to it.trickPoints },
            papayooSuit = round.round.papayooSuit?.let(Suit::valueOf),
            papayooHolder = round.round.papayooHolderId?.let(::PlayerId),
            payooOneHolder = round.round.payooOneHolderId?.let(::PlayerId),
            bets = round.scores.mapNotNull { score -> score.bet?.let { PlayerId(score.playerId) to it } }.toMap(),
        ),
        target = round.round.target,
        inherited = round.round.inherited,
    )

    /** Ligne de manche ; l'identifiant est attribué à l'insertion. */
    fun toRoundEntity(gameId: Long, number: Int, record: RoundRecord): RoundEntity = RoundEntity(
        gameId = gameId,
        number = number,
        target = record.target,
        inherited = record.inherited,
        papayooSuit = record.input.papayooSuit?.name,
        papayooHolderId = record.input.papayooHolder?.value,
        payooOneHolderId = record.input.payooOneHolder?.value,
    )

    /** Scores d'une manche ; `roundId` est complété à l'insertion. */
    fun toScoreEntities(input: RoundInput): List<RoundScoreEntity> = input.trickPoints.map { (player, points) ->
        RoundScoreEntity(roundId = 0, playerId = player.value, trickPoints = points, bet = input.bets[player])
    }

    fun toFinishColumns(finish: FinishState?): Pair<Long?, Boolean> = (finish?.at) to (finish?.manual ?: false)
}
