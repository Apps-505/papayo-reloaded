package com.leclaude.papayooreloaded.feature.round

import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.Suit

/** Actions de l'écran de début de manche. */
data class RoundStartActions(
    val onBack: () -> Unit = {},
    val onSuit: (Suit) -> Unit = {},
    val onRollDie: () -> Unit = {},
    val onBet: (PlayerId, Int?) -> Unit = { _, _ -> },
    val onContinue: () -> Unit = {},
)
