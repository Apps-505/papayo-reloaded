package com.leclaude.papayooreloaded.domain.model

import org.junit.Test
import kotlin.test.assertEquals

class VariantChoiceTest {

    private val settings = Variants(grandSlam = true, exactScore = true)

    @Test
    fun `disabled switch creates a game with base rules but keeps the settings`() {
        val choice = VariantChoice(enabled = false, variants = settings)
        assertEquals(Variants.NONE, choice.effective)
        assertEquals(settings, choice.variants)
    }

    @Test
    fun `enabled switch uses the settings`() {
        assertEquals(settings, VariantChoice(enabled = true, variants = settings).effective)
    }

    @Test
    fun `default choice has no variants`() {
        assertEquals(Variants.NONE, VariantChoice.DEFAULT.effective)
    }
}
