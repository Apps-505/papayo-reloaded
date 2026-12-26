package com.leclaude.papayooreloaded.feature.game

import com.leclaude.papayooreloaded.domain.model.PlayerId

/** Actions de l'écran d'une partie. */
data class GameActions(
    val onBack: () -> Unit = {},
    val onNextRound: () -> Unit = {},
    val onEditRound: (Int) -> Unit = {},
    val onEditGame: () -> Unit = {},
    val onFinish: () -> Unit = {},
    val onDeleteLastRound: () -> Unit = {},
    val onPlayerStats: (PlayerId) -> Unit = {},
    val onResume: () -> Unit = {},
    val onDuplicate: () -> Unit = {},
    val onConfirmTarget: (Int) -> Unit = {},
    val onDismissTarget: () -> Unit = {},
)
