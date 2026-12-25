package com.leclaude.papayooreloaded.data.repository

import androidx.room3.withWriteTransaction
import com.leclaude.papayooreloaded.core.TimeSource
import com.leclaude.papayooreloaded.data.db.EntryMapper
import com.leclaude.papayooreloaded.data.db.GameDao
import com.leclaude.papayooreloaded.data.db.GameEntity
import com.leclaude.papayooreloaded.data.db.GameMapper
import com.leclaude.papayooreloaded.data.db.GameWithDetails
import com.leclaude.papayooreloaded.data.db.LastVariantsDao
import com.leclaude.papayooreloaded.data.db.LastVariantsEntity
import com.leclaude.papayooreloaded.data.db.PapayooDatabase
import com.leclaude.papayooreloaded.data.db.VariantsMapper
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.EntryDraft
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.VariantChoice
import com.leclaude.papayooreloaded.domain.rules.FinishState
import com.leclaude.papayooreloaded.domain.rules.GameEdit
import com.leclaude.papayooreloaded.domain.rules.GameEditing
import com.leclaude.papayooreloaded.domain.rules.GameLifecycle
import com.leclaude.papayooreloaded.domain.rules.GameSetup
import com.leclaude.papayooreloaded.domain.rules.RoundRecord
import com.leclaude.papayooreloaded.domain.rules.RoundRules
import com.leclaude.papayooreloaded.domain.rules.RoundScorer
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map

class DefaultGameRepository(
    private val database: PapayooDatabase,
    private val gameDao: GameDao,
    private val lastVariantsDao: LastVariantsDao,
    private val timeSource: TimeSource,
) : GameRepository {

    private val finished = MutableSharedFlow<Long>(extraBufferCapacity = FINISH_EVENTS_BUFFER)

    override val finishedGames: Flow<Long> = finished.asSharedFlow()

    override fun observeGames(): Flow<List<SavedGame>> =
        gameDao.observeAll().map { games -> games.map(GameMapper::toDomain) }

    override fun observeGame(gameId: Long): Flow<SavedGame?> =
        gameDao.observe(gameId).map { it?.let(GameMapper::toDomain) }

    override suspend fun createGame(
        seating: List<PlayerId>,
        target: Int,
        variantChoice: VariantChoice,
        firstDealer: PlayerId,
        dealerRotation: DealerRotation,
    ): Long {
        val setup = GameSetup(seating, variantChoice.effective, firstDealer, dealerRotation)
        require(target > 0) { "La cible doit être positive : $target" }
        return database.withWriteTransaction {
            lastVariantsDao.save(
                LastVariantsEntity(
                    enabled = variantChoice.enabled,
                    variants = VariantsMapper.toColumns(variantChoice.variants),
                ),
            )
            val now = timeSource.now()
            gameDao.createGame(
                GameEntity(
                    createdAt = now,
                    lastActivityAt = now,
                    target = target,
                    finishedAt = null,
                    finishedManually = false,
                    sourceGameId = null,
                    variants = VariantsMapper.toColumns(setup.variants),
                    firstDealerId = firstDealer.value,
                    dealerRotation = dealerRotation.name,
                ),
                setup.players.map { it.value },
            )
        }
    }

    override suspend fun saveDraft(gameId: Long, draft: RoundDraft) = database.withWriteTransaction {
        val (_, game) = load(gameId)
        require(!game.isFinished) { "La partie $gameId est terminée" }
        require(game.progress.nextRound.players.containsAll(draft.bets.keys)) { "Pari d'un joueur absent de la partie" }
        gameDao.replaceDraft(gameId, draft.papayooSuit?.name, GameMapper.toDraftBets(gameId, draft))
        gameDao.touch(gameId, timeSource.now())
    }

    override suspend fun saveEntry(gameId: Long, entry: EntryDraft) = database.withWriteTransaction {
        val (_, game) = load(gameId)
        require(!game.isFinished) { "La partie $gameId est terminée" }
        require(game.progress.nextRound.players.containsAll(entry.players)) { "Saisie d'un joueur absent de la partie" }
        replaceEntry(gameId, entry)
        gameDao.touch(gameId, timeSource.now())
    }

    override suspend fun lastVariantChoice(): VariantChoice = lastVariantsDao.get()
        ?.let { VariantChoice(enabled = it.enabled, variants = VariantsMapper.toDomain(it.variants)) }
        ?: VariantChoice.DEFAULT

    override suspend fun addRound(gameId: Long, input: RoundInput) = finishing(gameId) {
        val (details, game) = load(gameId)
        require(!game.isFinished) { "La partie $gameId est terminée" }
        val record = RoundRecord(input = input, target = game.target)
        requireValid(input, game.progress.nextRound)
        gameDao.insertRoundWithScores(
            GameMapper.toRoundEntity(gameId, game.records.size + 1, record),
            GameMapper.toScoreEntities(input),
        )
        gameDao.replaceDraft(gameId, suit = null, bets = emptyList())
        replaceEntry(gameId, EntryDraft.EMPTY)
        gameDao.touch(gameId, timeSource.now())
        saveFinish(
            details.game.copy(draftPapayooSuit = null, draftDetailed = false),
            game.copy(records = game.records + record),
        )
    }

    override suspend fun replaceRound(gameId: Long, number: Int, input: RoundInput) = finishing(gameId) {
        val (details, game) = load(gameId)
        val old = requireNotNull(details.rounds.firstOrNull { it.round.number == number }) {
            "La partie $gameId n'a pas de manche $number"
        }
        // Une manche corrigée garde ses propres règles (joueurs, variantes).
        requireValid(input, game.progress.rounds[number - 1].rules)
        val record = GameMapper.toRecord(old).copy(input = input)
        gameDao.replaceRound(
            oldRoundId = old.round.id,
            round = GameMapper.toRoundEntity(gameId, number, record),
            scores = GameMapper.toScoreEntities(input),
        )
        val records = game.records.mapIndexed { index, existing -> if (index == number - 1) record else existing }
        gameDao.touch(gameId, timeSource.now())
        saveFinish(details.game, game.copy(records = records))
    }

    override suspend fun deleteLastRound(gameId: Long) = finishing(gameId) {
        val (details, game) = load(gameId)
        val last =
            requireNotNull(details.rounds.maxByOrNull { it.round.number }) { "La partie $gameId n'a aucune manche" }
        gameDao.deleteRound(last.round.id)
        // Un changement prévu après la manche supprimée ne précède plus aucune manche.
        gameDao.deleteChangesFrom(gameId, last.round.number + 1)
        val changes = game.changes.filter { it.beforeRound <= last.round.number }
        gameDao.touch(gameId, timeSource.now())
        val updated = game.copy(records = game.records.dropLast(1), changes = changes)
        // Les joueurs ont pu changer avec le changement supprimé : la saisie en cours ne vaut plus.
        val keepsEntry = updated.progress.nextRound.players.containsAll(game.entry.players)
        if (!keepsEntry) replaceEntry(gameId, EntryDraft.EMPTY)
        saveFinish(if (keepsEntry) details.game else details.game.copy(draftDetailed = false), updated)
    }

    override suspend fun editGame(gameId: Long, edit: GameEdit) = database.withWriteTransaction {
        val (details, game) = load(gameId)
        val errors = GameEditing.validate(edit, game)
        require(errors.isEmpty()) { "Modification invalide : $errors" }
        val change = GameEditing.change(edit, game)
        val draft = GameEditing.draftAfter(edit, game)
        gameDao.deleteChangesFrom(gameId, game.records.size + 1)
        change?.let {
            gameDao.insertChangeWithPlayers(
                GameMapper.toChangeEntity(gameId, it),
                GameMapper.toChangePlayerEntities(it),
            )
        }
        gameDao.updateGame(details.game.copy(target = edit.target, draftPapayooSuit = draft.papayooSuit?.name))
        gameDao.replaceDraft(gameId, draft.papayooSuit?.name, GameMapper.toDraftBets(gameId, draft))
        replaceEntry(gameId, GameEditing.entryAfter(edit, game))
        gameDao.touch(gameId, timeSource.now())
    }

    override suspend fun finishGame(gameId: Long) = finishing(gameId) {
        val (details, game) = load(gameId)
        require(!game.isFinished) { "La partie $gameId est déjà terminée" }
        gameDao.updateGame(details.game.copy(finishedAt = timeSource.now(), finishedManually = true))
        true
    }

    override suspend fun resumeGame(gameId: Long, newTarget: Int?) = database.withWriteTransaction {
        val (details, game) = load(gameId)
        require(game.isFinished) { "La partie $gameId est déjà en cours" }
        val target = GameLifecycle.targetForResume(game.progress, newTarget)
        gameDao.updateGame(details.game.copy(target = target, finishedAt = null, finishedManually = false))
        gameDao.touch(gameId, timeSource.now())
    }

    override suspend fun touchGame(gameId: Long) {
        gameDao.touch(gameId, timeSource.now())
    }

    override suspend fun duplicateGame(gameId: Long, newTarget: Int?): Long = database.withWriteTransaction {
        val (details, game) = load(gameId)
        val target = GameLifecycle.targetForResume(game.progress, newTarget)
        val copyId = gameDao.createGame(
            details.game.copy(
                id = 0,
                createdAt = timeSource.now(),
                lastActivityAt = timeSource.now(),
                target = target,
                finishedAt = null,
                finishedManually = false,
                sourceGameId = gameId,
                draftPapayooSuit = null,
                draftDetailed = false,
            ),
            game.setup.players.map { it.value },
        )
        game.records.forEachIndexed { index, record ->
            gameDao.insertRoundWithScores(
                GameMapper.toRoundEntity(copyId, index + 1, record.copy(inherited = true)),
                GameMapper.toScoreEntities(record.input),
            )
        }
        game.changes.forEach {
            gameDao.insertChangeWithPlayers(
                GameMapper.toChangeEntity(copyId, it),
                GameMapper.toChangePlayerEntities(it),
            )
        }
        copyId
    }

    override suspend fun deleteGame(gameId: Long) = database.withWriteTransaction {
        val (details, _) = load(gameId)
        val ownRounds = details.rounds.associate { it.round.number to it.round.inherited }
        gameDao.copiesOf(gameId).forEach { copy ->
            copy.rounds
                .filter { it.round.inherited && ownRounds[it.round.number] == false }
                .forEach { gameDao.setRoundInherited(it.round.id, inherited = false) }
        }
        gameDao.deleteGame(gameId)
    }

    private suspend fun replaceEntry(gameId: Long, entry: EntryDraft) =
        gameDao.replaceEntry(gameId, entry.detailed, EntryMapper.toEntities(gameId, entry))

    private suspend fun load(gameId: Long): Pair<GameWithDetails, SavedGame> {
        val details = requireNotNull(gameDao.get(gameId)) { "Partie $gameId introuvable" }
        return details to GameMapper.toDomain(details)
    }

    /**
     * Enregistre l'état de fin recalculé d'après les manches de [updated].
     * @return true si la partie vient de se terminer.
     */
    private suspend fun saveFinish(entity: GameEntity, updated: SavedGame): Boolean {
        val finish: FinishState? = GameLifecycle.finishAfterChange(updated.progress, updated.finish, timeSource.now())
        if (finish != updated.finish) {
            val (finishedAt, manual) = GameMapper.toFinishColumns(finish)
            gameDao.updateGame(entity.copy(finishedAt = finishedAt, finishedManually = manual))
        }
        return updated.finish == null && finish != null
    }

    /**
     * Exécute [block] dans une transaction ; s'il renvoie true (partie terminée), le signale sur [finishedGames]
     * une fois la transaction validée, pour que la sauvegarde de fin de partie lise les données à jour.
     */
    private suspend fun finishing(gameId: Long, block: suspend () -> Boolean) {
        if (database.withWriteTransaction { block() }) finished.tryEmit(gameId)
    }

    private fun requireValid(input: RoundInput, rules: RoundRules) {
        val errors = RoundScorer.validate(input, rules.players, rules.variants)
        require(errors.isEmpty()) { "Saisie de manche invalide : $errors" }
    }

    private companion object {
        const val FINISH_EVENTS_BUFFER = 8
    }
}
