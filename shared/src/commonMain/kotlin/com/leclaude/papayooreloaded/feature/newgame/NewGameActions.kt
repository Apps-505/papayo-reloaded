package com.leclaude.papayooreloaded.feature.newgame

import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.Variants

/** Actions de l'écran « Nouvelle partie ». */
data class NewGameActions(
    val onBack: () -> Unit = {},
    val onSeat: (PlayerId) -> Unit = {},
    val onUnseat: (PlayerId) -> Unit = {},
    val onMoveSeat: (PlayerId, PlayerId) -> Unit = { _, _ -> },
    val onShiftSeat: (PlayerId, Int) -> Unit = { _, _ -> },
    val onShowNewPlayerDialog: (Boolean) -> Unit = {},
    val onAddNewPlayer: (name: String, icon: String) -> Unit = { _, _ -> },
    val onFirstDealer: (PlayerId) -> Unit = {},
    val onDealerRotation: (DealerRotation) -> Unit = {},
    val onTarget: (Int) -> Unit = {},
    val onVariantsEnabled: (Boolean) -> Unit = {},
    val onVariants: (Variants) -> Unit = {},
    val onStart: () -> Unit = {},
)
