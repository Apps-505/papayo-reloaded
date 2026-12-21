package com.leclaude.papayooreloaded.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class VariantChoiceTest {

    private val settings = Variants(grandSlam = true, exactScore = true)

    @Test
    fun disabled_switch_creates_a_game_with_base_rules_but_keeps_the_settings() {
        val choice = VariantChoice(enabled = false, variants = settings)
        assertEquals(Variants.NONE, choice.effective)
        assertEquals(settings, choice.variants)
    }

    @Test
    fun enabled_switch_uses_the_settings() {
        assertEquals(settings, VariantChoice(enabled = true, variants = settings).effective)
    }

    @Test
    fun default_choice_has_no_variants() {
        assertEquals(Variants.NONE, VariantChoice.DEFAULT.effective)
    }
}
