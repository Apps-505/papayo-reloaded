package com.leclaude.papayooreloaded.feature.editgame

import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.Variants

/** Actions de l'écran « Modifier la partie ». */
data class EditGameActions(
    val onBack: () -> Unit = {},
    val onSeat: (PlayerId) -> Unit = {},
    val onUnseat: (PlayerId) -> Unit = {},
    val onMoveSeat: (PlayerId, PlayerId) -> Unit = { _, _ -> },
    val onShiftSeat: (PlayerId, Int) -> Unit = { _, _ -> },
    val onArrival: (PlayerId, String) -> Unit = { _, _ -> },
    val onDealer: (PlayerId) -> Unit = {},
    val onRotation: (DealerRotation) -> Unit = {},
    val onTarget: (String) -> Unit = {},
    val onVariantsEnabled: (Boolean) -> Unit = {},
    val onVariants: (Variants) -> Unit = {},
    val onShowNewPlayerDialog: (Boolean) -> Unit = {},
    val onAddNewPlayer: (name: String, icon: String) -> Unit = { _, _ -> },
    val onSave: () -> Unit = {},
)
