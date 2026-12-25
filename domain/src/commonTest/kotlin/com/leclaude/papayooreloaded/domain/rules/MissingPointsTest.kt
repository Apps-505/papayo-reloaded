package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.model.PlayerId
import kotlin.test.Test
import kotlin.test.assertEquals

class MissingPointsTest {

    private val players = listOf(PlayerId(1), PlayerId(2), PlayerId(3))

    private fun entered(vararg points: Int) = players.zip(points.toList()).toMap()

    @Test
    fun `remaining goes from 250 down to 0`() {
        assertEquals(250, MissingPoints.remaining(emptyMap()))
        assertEquals(177, MissingPoints.remaining(entered(15, 58)))
        assertEquals(0, MissingPoints.remaining(entered(100, 90, 60)))
        assertEquals(-12, MissingPoints.remaining(entered(200, 62)))
    }

    @Test
    fun `the last missing player gets the rest`() {
        assertEquals(mapOf(players[2] to 60), MissingPoints.suggest(entered(100, 90), players))
        assertEquals(mapOf(players[2] to 0), MissingPoints.suggest(entered(100, 150), players))
    }

    @Test
    fun `everyone left gets 0 once 250 is reached`() {
        assertEquals(mapOf(players[1] to 0, players[2] to 0), MissingPoints.suggest(entered(250), players))
    }

    @Test
    fun `nothing is suggested when it cannot be deduced`() {
        assertEquals(emptyMap(), MissingPoints.suggest(emptyMap(), players))
        assertEquals(emptyMap(), MissingPoints.suggest(entered(100), players))
        assertEquals(emptyMap(), MissingPoints.suggest(entered(200, 62), players))
        assertEquals(emptyMap(), MissingPoints.suggest(entered(100, 90, 60), players))
    }
}
