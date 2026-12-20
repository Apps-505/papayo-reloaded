package com.leclaude.papayooreloaded.data.repository

import com.leclaude.papayooreloaded.core.TimeSource
import com.leclaude.papayooreloaded.data.db.PlayerDao
import com.leclaude.papayooreloaded.data.db.PlayerEntity
import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DefaultPlayerRepository @Inject constructor(
    private val playerDao: PlayerDao,
    private val timeSource: TimeSource,
) : PlayerRepository {

    override fun observePlayers(): Flow<List<Player>> = playerDao.observeAll().map { players ->
        players.map { Player(PlayerId(it.id), it.name) }
    }

    override suspend fun addPlayer(name: String): Result<Player> {
        val cleaned = name.trim()
        return when {
            cleaned.isEmpty() -> Result.failure(PlayerNameError.Blank())

            playerDao.findByName(cleaned) != null -> Result.failure(PlayerNameError.AlreadyUsed(cleaned))

            else -> {
                val id = playerDao.insert(PlayerEntity(name = cleaned, createdAt = timeSource.now()))
                Result.success(Player(PlayerId(id), cleaned))
            }
        }
    }
}
