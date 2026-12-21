package com.leclaude.papayooreloaded.feature.round

import androidx.compose.runtime.Composable
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.resources.Res
import com.leclaude.papayooreloaded.resources.pass_left
import com.leclaude.papayooreloaded.resources.pass_left_plus
import com.leclaude.papayooreloaded.resources.pass_none
import com.leclaude.papayooreloaded.resources.pass_right
import com.leclaude.papayooreloaded.resources.suit_clubs
import com.leclaude.papayooreloaded.resources.suit_diamonds
import com.leclaude.papayooreloaded.resources.suit_hearts
import com.leclaude.papayooreloaded.resources.suit_spades
import org.jetbrains.compose.resources.stringResource

/** Libellé du sens de l'écart. */
@Composable
internal fun directionLabel(direction: PassDirection): String = when (direction) {
    PassDirection.None -> stringResource(Res.string.pass_none)
    PassDirection.Left -> stringResource(Res.string.pass_left)
    PassDirection.Right -> stringResource(Res.string.pass_right)
    is PassDirection.LeftPlus -> stringResource(Res.string.pass_left_plus, direction.extra)
}

/** Symbole et nom de chaque couleur. */
@Composable
internal fun suitName(suit: Suit): String = when (suit) {
    Suit.SPADES -> stringResource(Res.string.suit_spades)
    Suit.HEARTS -> stringResource(Res.string.suit_hearts)
    Suit.DIAMONDS -> stringResource(Res.string.suit_diamonds)
    Suit.CLUBS -> stringResource(Res.string.suit_clubs)
}

internal fun suitSymbol(suit: Suit): String = when (suit) {
    Suit.SPADES -> "♠"
    Suit.HEARTS -> "♥"
    Suit.DIAMONDS -> "♦"
    Suit.CLUBS -> "♣"
}
