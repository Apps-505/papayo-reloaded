package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.fixtures.CAMILLE
import com.leclaude.papayooreloaded.domain.fixtures.JULIE
import com.leclaude.papayooreloaded.domain.fixtures.PAUL
import com.leclaude.papayooreloaded.domain.fixtures.SAM
import org.junit.Test
import kotlin.test.assertEquals

class RankingTest {

    @Test
    fun `ties share a place and the next place is skipped`() {
        val totals = mapOf(CAMILLE to 120, PAUL to 80, JULIE to 80, SAM to 200)
        val ranking = Ranking.of(totals)
        assertEquals(listOf(1, 1, 3, 4), ranking.map { it.place })
        assertEquals(setOf(PAUL, JULIE), Ranking.winners(totals))
    }

    @Test
    fun `ranking is sorted from lowest to highest`() {
        val ranking = Ranking.of(mapOf(CAMILLE to 30, PAUL to 10, JULIE to 20))
        assertEquals(listOf(PAUL, JULIE, CAMILLE), ranking.map { it.player })
    }
}
