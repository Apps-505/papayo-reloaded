package com.leclaude.papayooreloaded.domain.model

/**
 * Derniers réglages de variantes choisis à la création d'une partie.
 *
 * Quand l'interrupteur général est désactivé ([enabled] faux), la partie est créée avec [Variants.NONE],
 * mais [variants] garde les réglages, pour les proposer de nouveau quand on le réactive.
 */
data class VariantChoice(val enabled: Boolean, val variants: Variants) {
    /** Variantes à enregistrer dans la partie. */
    val effective: Variants get() = if (enabled) variants else Variants.NONE

    companion object {
        val DEFAULT = VariantChoice(enabled = false, variants = Variants.NONE)
    }
}
