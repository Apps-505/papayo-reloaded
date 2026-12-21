package com.leclaude.papayooreloaded.feature.history

/** Actions de l'écran Historique. */
data class HistoryActions(
    val onQuery: (String) -> Unit = {},
    val onFilter: (HistoryFilter) -> Unit = {},
    val onOpen: (Long) -> Unit = {},
    val onResume: (HistoryGameUi) -> Unit = {},
    val onDuplicate: (HistoryGameUi) -> Unit = {},
    val onConfirmTarget: (Int) -> Unit = {},
    val onDismissTarget: () -> Unit = {},
    val onAskDelete: (Long) -> Unit = {},
    val onConfirmDelete: () -> Unit = {},
    val onDismissDelete: () -> Unit = {},
)
