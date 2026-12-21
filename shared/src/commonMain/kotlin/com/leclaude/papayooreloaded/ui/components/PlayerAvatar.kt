package com.leclaude.papayooreloaded.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Couleurs des joueurs dans une partie, par ordre de place (lisibles avec un texte foncé). */
private val playerColors = listOf(
    Color(0xFF7FD1AE),
    Color(0xFFF2A07B),
    Color(0xFF9DB8F2),
    Color(0xFFD2B2EE),
    Color(0xFFF1D27A),
    Color(0xFF9ED8E0),
    Color(0xFFF2A7C3),
    Color(0xFFC5D98A),
)

private val avatarText = Color(0xFF1B1F1D)

fun playerColor(index: Int): Color = playerColors[index.mod(playerColors.size)]

/** Pastille ronde portant l'initiale d'un joueur. */
@Composable
fun PlayerAvatar(name: String, colorIndex: Int, modifier: Modifier = Modifier, size: Dp = 32.dp) {
    Box(
        modifier = modifier
            .size(size)
            .background(playerColor(colorIndex), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.take(1).uppercase(),
            color = avatarText,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * AVATAR_TEXT_RATIO).sp,
        )
    }
}

private const val AVATAR_TEXT_RATIO = 0.42f
