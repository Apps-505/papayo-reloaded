package com.leclaude.papayooreloaded.feature.game

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ChartScaleTest {

    private fun series(vararg points: Int?) = ScoreSeries("A", 0, points.toList(), emptyList())

    @Test
    fun `the default view stops 10 percent above the highest score of any curve`() {
        val curves = listOf(series(0, 40, 90), series(0, 120, null))
        assertEquals(120, ChartScale.highest(curves))
        assertEquals(132, ChartScale.top(120, 500, wantsTarget = false))
        assertFalse(ChartScale.showsTarget(120, 500, wantsTarget = false))
        assertEquals(500, ChartScale.top(120, 500, wantsTarget = true))
    }

    @Test
    fun `from 80 percent of the target the target is always shown and the zoom is hidden`() {
        assertTrue(ChartScale.zoomAvailable(399, 500))
        assertFalse(ChartScale.zoomAvailable(400, 500))
        assertTrue(ChartScale.showsTarget(400, 500, wantsTarget = false))
        // Cible dépassée (partie terminée) : le cadre va jusqu'au plus haut score.
        assertEquals(530, ChartScale.top(530, 500, wantsTarget = false))
    }

    @Test
    fun `without a positive score the view shows the target`() {
        assertFalse(ChartScale.zoomAvailable(0, 350))
        assertEquals(350, ChartScale.top(0, 350, wantsTarget = false))
    }
}
