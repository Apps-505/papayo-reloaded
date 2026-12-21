package com.leclaude.papayooreloaded.feature.round

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.leclaude.papayooreloaded.R
import com.leclaude.papayooreloaded.domain.model.Suit

/** Libellé du sens de l'écart. */
@Composable
internal fun directionLabel(direction: PassDirection): String = when (direction) {
    PassDirection.None -> stringResource(R.string.pass_none)
    PassDirection.Left -> stringResource(R.string.pass_left)
    PassDirection.Right -> stringResource(R.string.pass_right)
    is PassDirection.LeftPlus -> stringResource(R.string.pass_left_plus, direction.extra)
}

/** Symbole et nom de chaque couleur. */
@Composable
internal fun suitName(suit: Suit): String = when (suit) {
    Suit.SPADES -> stringResource(R.string.suit_spades)
    Suit.HEARTS -> stringResource(R.string.suit_hearts)
    Suit.DIAMONDS -> stringResource(R.string.suit_diamonds)
    Suit.CLUBS -> stringResource(R.string.suit_clubs)
}

internal fun suitSymbol(suit: Suit): String = when (suit) {
    Suit.SPADES -> "♠"
    Suit.HEARTS -> "♥"
    Suit.DIAMONDS -> "♦"
    Suit.CLUBS -> "♣"
}
