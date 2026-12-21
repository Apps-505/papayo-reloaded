package com.leclaude.papayooreloaded.testing

import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.repository.PlayerNameError
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.VariantChoice
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakePlayerRepository(initial: List<Player> = emptyList()) : PlayerRepository {
    val players = MutableStateFlow(initial)

    override fun observePlayers(): Flow<List<Player>> = players

    override suspend fun addPlayer(name: String): Result<Player> {
        val cleaned = name.trim()
        return when {
            cleaned.isEmpty() -> Result.failure(PlayerNameError.Blank())

            players.value.any { it.name.equals(cleaned, ignoreCase = true) } ->
                Result.failure(PlayerNameError.AlreadyUsed(cleaned))

            else -> {
                val player = Player(PlayerId(players.value.size + 1L), cleaned)
                players.value = players.value + player
                Result.success(player)
            }
        }
    }
}

/** Faux dépôt : garde les parties créées ; les opérations sur les manches ne servent pas ici. */
class FakeGameRepository(
    private var lastChoice: VariantChoice = VariantChoice.DEFAULT,
    initialGames: List<SavedGame> = emptyList(),
) : GameRepository {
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
    }

    override suspend fun lastVariantChoice(): VariantChoice = lastChoice

    override suspend fun addRound(gameId: Long, input: RoundInput) = unsupported()

    override suspend fun replaceRound(gameId: Long, number: Int, input: RoundInput) = unsupported()

    override suspend fun deleteLastRound(gameId: Long) = unsupported()

    override suspend fun finishGame(gameId: Long) = unsupported()

    override suspend fun resumeGame(gameId: Long, newTarget: Int?) = unsupported()

    override suspend fun duplicateGame(gameId: Long, newTarget: Int?): Long = unsupported()

    private fun unsupported(): Nothing = throw UnsupportedOperationException("Non utilisé dans ces tests")
}

data class CreatedGame(
    val seating: List<PlayerId>,
    val target: Int,
    val variantChoice: VariantChoice,
    val firstDealer: PlayerId,
    val dealerRotation: DealerRotation,
)
