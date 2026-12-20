package com.leclaude.papayoreloaded.domain.rules

import com.leclaude.papayoreloaded.domain.model.PassRotation
import com.leclaude.papayoreloaded.domain.model.PlayerId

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
            PassRotation.LEFT_RIGHT -> if (cycleIndex % 2 == 0) LEFT else playerCount - 1
            PassRotation.PROGRESSIVE -> {
                val step = cycleIndex % playerCount
                if (step == playerCount - 1) null else LEFT + step
            }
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
