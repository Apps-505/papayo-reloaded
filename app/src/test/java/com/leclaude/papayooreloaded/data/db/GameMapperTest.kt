package com.leclaude.papayooreloaded.data.db

import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.rules.FinishState
import org.junit.Test
import kotlin.test.assertEquals

class GameMapperTest {

    private val game = GameEntity(
        id = 9,
        createdAt = 100,
        target = 350,
        finishedAt = 200,
        finishedManually = true,
        sourceGameId = 3,
        variants = VariantsMapper.toColumns(Variants.NONE),
    )

    private fun round(number: Int, points: List<Int>, bet: Int? = null) = RoundWithScores(
        round = RoundEntity(
            id = number.toLong(),
            gameId = 9,
            number = number,
            target = 350,
            inherited = number == 1,
            papayooSuit = "HEARTS",
            papayooHolderId = 12,
            payooOneHolderId = null,
        ),
        scores = points.mapIndexed { index, value ->
            RoundScoreEntity(roundId = number.toLong(), playerId = 10L + index, trickPoints = value, bet = bet)
        },
    )

    @Test
    fun `players follow their seats and rounds their numbers`() {
        val details = GameWithDetails(
            game = game,
            players = listOf(GamePlayerEntity(9, 2, 12), GamePlayerEntity(9, 0, 10), GamePlayerEntity(9, 1, 11)),
            rounds = listOf(round(2, listOf(50, 100, 100)), round(1, listOf(150, 50, 50), bet = 50)),
        )
        val saved = GameMapper.toDomain(details)
        assertEquals(listOf(PlayerId(10), PlayerId(11), PlayerId(12)), saved.setup.players)
        assertEquals(listOf(true, false), saved.records.map { it.inherited })
        assertEquals(FinishState(at = 200, manual = true), saved.finish)
        assertEquals(3L, saved.sourceGameId)
        val first = saved.records.first().input
        assertEquals(Suit.HEARTS, first.papayooSuit)
        assertEquals(PlayerId(12), first.papayooHolder)
        assertEquals(mapOf(PlayerId(10) to 50, PlayerId(11) to 50, PlayerId(12) to 50), first.bets)
    }

    @Test
    fun `a round converts back to entities`() {
        val record = GameMapper.toRecord(round(1, listOf(150, 50, 50), bet = 50))
        val entity = GameMapper.toRoundEntity(gameId = 9, number = 1, record = record)
        assertEquals("HEARTS", entity.papayooSuit)
        assertEquals(12L, entity.papayooHolderId)
        assertEquals(true, entity.inherited)
        assertEquals(listOf(150, 50, 50), GameMapper.toScoreEntities(record.input).map { it.trickPoints })
    }

    @Test
    fun `no finish means empty finish columns`() {
        assertEquals(null to false, GameMapper.toFinishColumns(null))
    }
}
