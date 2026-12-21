package com.leclaude.papayooreloaded.domain.fixtures

import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundInput

val CAMILLE = PlayerId(1)
val PAUL = PlayerId(2)
val JULIE = PlayerId(3)
val SAM = PlayerId(4)
val LEA = PlayerId(5)

val FIVE_PLAYERS = listOf(CAMILLE, PAUL, JULIE, SAM, LEA)
val FOUR_PLAYERS = listOf(CAMILLE, PAUL, JULIE, SAM)

/** Manche à 5 joueurs ; les points doivent faire 250. */
fun round5(
    camille: Int,
    paul: Int,
    julie: Int,
    sam: Int,
    lea: Int,
    payooOneHolder: PlayerId? = null,
    papayooHolder: PlayerId? = null,
    bets: Map<PlayerId, Int> = emptyMap(),
) = RoundInput(
    trickPoints = mapOf(CAMILLE to camille, PAUL to paul, JULIE to julie, SAM to sam, LEA to lea),
    payooOneHolder = payooOneHolder,
    papayooHolder = papayooHolder,
    bets = bets,
)
