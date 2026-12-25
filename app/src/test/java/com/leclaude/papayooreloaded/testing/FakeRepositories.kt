package com.leclaude.papayooreloaded.testing

import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.repository.PlayerNameError
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.data.settings.BackupSettings
import com.leclaude.papayooreloaded.data.settings.SettingsRepository
import com.leclaude.papayooreloaded.data.settings.ThemeMode
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.EntryDraft
import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.VariantChoice
import com.leclaude.papayooreloaded.domain.rules.GameEdit
import com.leclaude.papayooreloaded.domain.rules.GameEditing
import com.leclaude.papayooreloaded.domain.rules.GameLifecycle
import com.leclaude.papayooreloaded.domain.rules.RoundRecord
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakePlayerRepository(initial: List<Player> = emptyList()) : PlayerRepository {
    val players = MutableStateFlow(initial)

    override fun observePlayers(): Flow<List<Player>> = players

    override suspend fun addPlayer(name: String, icon: String?): Result<Player> {
        val cleaned = name.trim()
        return when {
            cleaned.isEmpty() -> Result.failure(PlayerNameError.Blank())

            players.value.any { it.name.equals(cleaned, ignoreCase = true) } ->
                Result.failure(PlayerNameError.AlreadyUsed(cleaned))

            else -> {
                val player = Player(PlayerId(players.value.size + 1L), cleaned, icon)
                players.value = players.value + player
                Result.success(player)
            }
        }
    }

    override suspend fun setIcon(playerId: PlayerId, icon: String) {
        players.value = players.value.map { if (it.id == playerId) it.copy(icon = icon) else it }
    }

    override suspend fun assignMissingIcons() = Unit
}

/** Faux dépôt en mémoire : parties créées, saisie du début de manche, ajout et correction de manches. */
class FakeGameRepository(
    private var lastChoice: VariantChoice = VariantChoice.DEFAULT,
    initialGames: List<SavedGame> = emptyList(),
) : GameRepository {
    val finished = MutableSharedFlow<Long>(extraBufferCapacity = 8)

    override val finishedGames: Flow<Long> = finished

    val games = MutableStateFlow(initialGames)
    val created = mutableListOf<CreatedGame>()
    val drafts = mutableMapOf<Long, RoundDraft>()

    override fun observeGames(): Flow<List<SavedGame>> = games

    override fun observeGame(gameId: Long): Flow<SavedGame?> = games.map { list ->
        list.firstOrNull { it.id == gameId }
    }

    override suspend fun createGame(
        seating: List<PlayerId>,
        target: Int,
        variantChoice: VariantChoice,
        firstDealer: PlayerId,
        dealerRotation: DealerRotation,
    ): Long {
        created += CreatedGame(seating, target, variantChoice, firstDealer, dealerRotation)
        lastChoice = variantChoice
        return created.size.toLong()
    }

    override suspend fun saveDraft(gameId: Long, draft: RoundDraft) {
        drafts[gameId] = draft
        update(gameId) { it.copy(draft = draft) }
    }

    override suspend fun saveEntry(gameId: Long, entry: EntryDraft) = update(gameId) { it.copy(entry = entry) }

    override suspend fun lastVariantChoice(): VariantChoice = lastChoice

    override suspend fun addRound(gameId: Long, input: RoundInput) = update(gameId) { game ->
        game.copy(
            records = game.records + RoundRecord(input, game.target),
            draft = RoundDraft.EMPTY,
            entry = EntryDraft.EMPTY,
        )
    }

    override suspend fun replaceRound(gameId: Long, number: Int, input: RoundInput) = update(gameId) { game ->
        game.copy(
            records = game.records.mapIndexed { index, record ->
                if (index ==
                    number - 1
                ) {
                    record.copy(input = input)
                } else {
                    record
                }
            },
        )
    }

    override suspend fun editGame(gameId: Long, edit: GameEdit) = update(gameId) { game ->
        val next = game.records.size + 1
        game.copy(
            changes = game.changes.filter { it.beforeRound != next } + listOfNotNull(GameEditing.change(edit, game)),
            target = edit.target,
            draft = GameEditing.draftAfter(edit, game),
            entry = GameEditing.entryAfter(edit, game),
        )
    }

    override suspend fun deleteLastRound(gameId: Long) = unsupported()

    override suspend fun finishGame(gameId: Long) = unsupported()

    override suspend fun resumeGame(gameId: Long, newTarget: Int?) = update(gameId) { game ->
        game.copy(target = GameLifecycle.targetForResume(game.progress, newTarget), finish = null)
    }

    override suspend fun duplicateGame(gameId: Long, newTarget: Int?): Long {
        val game = games.value.first { it.id == gameId }
        val copy = game.copy(
            id = (games.value.maxOfOrNull { it.id } ?: 0) + 1,
            createdAt = game.createdAt + 1,
            target = GameLifecycle.targetForResume(game.progress, newTarget),
            finish = null,
            sourceGameId = gameId,
            records = game.records.map { it.copy(inherited = true) },
            draft = RoundDraft.EMPTY,
            entry = EntryDraft.EMPTY,
        )
        games.value = listOf(copy) + games.value
        return copy.id
    }

    override suspend fun touchGame(gameId: Long) = update(gameId) { game ->
        game.copy(lastActivityAt = (games.value.maxOfOrNull { it.lastActivityAt } ?: 0) + 1)
    }

    override suspend fun deleteGame(gameId: Long) {
        games.value = games.value.filterNot { it.id == gameId }
    }

    private fun update(gameId: Long, change: (SavedGame) -> SavedGame) {
        games.value = games.value.map { if (it.id == gameId) change(it) else it }
    }

    private fun unsupported(): Nothing = throw UnsupportedOperationException("Non utilisé dans ces tests")
}

data class CreatedGame(
    val seating: List<PlayerId>,
    val target: Int,
    val variantChoice: VariantChoice,
    val firstDealer: PlayerId,
    val dealerRotation: DealerRotation,
)

/** Réglages en mémoire. */
class FakeSettingsRepository(initial: BackupSettings = BackupSettings()) : SettingsRepository {
    val backup = MutableStateFlow(initial)

    override fun observeThemeMode(): Flow<ThemeMode> = backup.map { ThemeMode.SYSTEM }

    override suspend fun setThemeMode(mode: ThemeMode) = Unit

    override fun observeBackup(): Flow<BackupSettings> = backup

    override suspend fun setLastExport(at: Long) {
        backup.value = backup.value.copy(lastExportAt = at, snoozedUntil = null)
    }

    override suspend fun snoozeBackupReminder(until: Long) {
        backup.value = backup.value.copy(snoozedUntil = until)
    }

    override suspend fun setAutoBackupUri(uri: String?) {
        backup.value = backup.value.copy(autoBackupUri = uri)
    }

    override suspend fun setProposeBackup(propose: Boolean) {
        backup.value = backup.value.copy(proposeBackup = propose)
    }

    override suspend fun setRestoreOfferDone() {
        backup.value = backup.value.copy(restoreOfferDone = true)
    }

    override suspend fun setStorageWarningShown() {
        backup.value = backup.value.copy(storageWarningShown = true)
    }
}
