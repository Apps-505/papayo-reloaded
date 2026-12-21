package com.leclaude.papayooreloaded.feature.round

import com.leclaude.papayooreloaded.domain.model.PlayerId

/** Actions de l'écran de fin de manche. */
data class RoundEntryActions(
    val onBack: () -> Unit = {},
    val onMode: (EntryMode) -> Unit = {},
    val onTotal: (PlayerId, String) -> Unit = { _, _ -> },
    val onPapayooHolder: (PlayerId) -> Unit = {},
    val onPayooOneHolder: (PlayerId) -> Unit = {},
    val onBet: (PlayerId, String) -> Unit = { _, _ -> },
    val onDetailPlayer: (PlayerId) -> Unit = {},
    val onTogglePayoo: (Int) -> Unit = {},
    val onToggleDetailPapayoo: () -> Unit = {},
    val onSave: () -> Unit = {},
)
