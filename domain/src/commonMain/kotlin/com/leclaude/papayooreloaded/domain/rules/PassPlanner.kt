package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.model.PassRotation
import com.leclaude.papayooreloaded.domain.model.PlayerId

/** Un joueur donne son écart à un autre. */
data class Pass(val from: PlayerId, val to: PlayerId)

/**
 * Calcule à qui chacun donne son écart.
 *
 * Les joueurs sont rangés dans le sens des aiguilles d'une montre : le suivant dans la liste
 * est le voisin de gauche. Un décalage de 1 désigne ce voisin, un décalage de `n − 1` le voisin de droite.
 */
object PassPlanner {

    private const val LEFT = 1
    private const val LEFT_RIGHT_CYCLE = 2
    private const val LEFT_RIGHT_CYCLE_WITH_NO_PASS = 3

    /**
     * Décalage, en places vers la gauche, du destinataire de l'écart à la manche [roundNumber] (à partir de 1).
     * Renvoie null pour une manche sans écart.
     */
    fun seatOffset(roundNumber: Int, playerCount: Int, rotation: PassRotation?): Int? {
        require(roundNumber >= 1) { "Les manches sont numérotées à partir de 1 : $roundNumber" }
        require(DealRules.isValidPlayerCount(playerCount)) { "Nombre de joueurs invalide : $playerCount" }
        val cycleIndex = roundNumber - 1
        return when (rotation) {
            null -> LEFT

            is PassRotation.LeftRight -> leftRightOffset(cycleIndex, playerCount, rotation.withNoPassRound)

            PassRotation.Progressive -> {
                val step = cycleIndex % playerCount
                if (step == playerCount - 1) null else LEFT + step
            }
        }
    }

    private fun leftRightOffset(cycleIndex: Int, playerCount: Int, withNoPassRound: Boolean): Int? {
        val cycleLength = if (withNoPassRound) LEFT_RIGHT_CYCLE_WITH_NO_PASS else LEFT_RIGHT_CYCLE
        return when (cycleIndex % cycleLength) {
            0 -> LEFT
            1 -> playerCount - 1
            else -> null
        }
    }

    /** Liste des dons d'écart de la manche [roundNumber], vide pour une manche sans écart. */
    fun passes(roundNumber: Int, seating: List<PlayerId>, rotation: PassRotation?): List<Pass> {
        require(seating.distinct().size == seating.size) { "Un joueur est assis deux fois" }
        val offset = seatOffset(roundNumber, seating.size, rotation) ?: return emptyList()
        return seating.mapIndexed { index, player ->
            Pass(from = player, to = seating[(index + offset) % seating.size])
        }
    }
}
