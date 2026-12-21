package com.leclaude.papayooreloaded.feature.game

/** Actions de l'écran d'une partie. */
data class GameActions(
    val onBack: () -> Unit = {},
    val onNextRound: () -> Unit = {},
    val onEditRound: (Int) -> Unit = {},
    val onFinish: () -> Unit = {},
    val onDeleteLastRound: () -> Unit = {},
)
