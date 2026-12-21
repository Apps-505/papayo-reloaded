package com.leclaude.papayooreloaded.domain.stats

import org.junit.Test
import kotlin.test.assertEquals

class RoundBinsTest {

    @Test
    fun `bounds are inclusive and the last bin is open`() {
        val values = listOf(-10, 0, 1, 20, 21, 40, 41, 60, 61, 80, 81, 120, 121, 250)
        assertEquals(listOf(2, 2, 2, 2, 2, 2, 2), RoundBins.count(values))
        assertEquals(7, RoundBins.BINS.size)
        assertEquals(null to 0, RoundBins.BINS.first())
        assertEquals(121 to null, RoundBins.BINS.last())
    }
}
