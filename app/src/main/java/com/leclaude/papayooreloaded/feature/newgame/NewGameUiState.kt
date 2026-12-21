package com.leclaude.papayooreloaded.feature.newgame

import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.VariantChoice
import com.leclaude.papayooreloaded.domain.rules.DealRules

/** Erreur affichée dans la fenêtre « Nouveau joueur ». */
sealed interface NameError {
    data object Blank : NameError

    data class Taken(val name: String) : NameError
}

/**
 * État de l'écran « Nouvelle partie ».
 *
 * @property seated joueurs placés, dans le sens des aiguilles d'une montre.
 * @property firstDealer joueur qui distribue la première manche ; à choisir avant de commencer.
 * @property newPlayerDialog vrai quand la fenêtre « Nouveau joueur » est ouverte.
 * @property createdGameId partie créée : l'écran se ferme.
 */
data class NewGameUiState(
    val knownPlayers: List<Player> = emptyList(),
    val seated: List<Player> = emptyList(),
    val target: Int = DEFAULT_TARGET,
    val variantChoice: VariantChoice = VariantChoice.DEFAULT,
    val firstDealer: PlayerId? = null,
    val dealerRotation: DealerRotation = DealerRotation.CLOCKWISE,
    val newPlayerDialog: Boolean = false,
    val nameError: NameError? = null,
    val creating: Boolean = false,
    val createdGameId: Long? = null,
) {
    /** Joueurs connus pas encore placés. */
    val availablePlayers: List<Player> get() = knownPlayers.filter { known -> seated.none { it.id == known.id } }

    val playerCountValid: Boolean get() = DealRules.isValidPlayerCount(seated.size)

    val canStart: Boolean get() = playerCountValid && firstDealer != null && !creating && createdGameId == null

    companion object {
        const val DEFAULT_TARGET = 350
        const val MAX_TARGET = 9_999
        val TARGET_PRESETS = listOf(250, 350, 500)

        /** Cible saisie à la main, ou null si elle n'est pas un nombre de 1 à [MAX_TARGET]. */
        fun parseTarget(text: String): Int? = text.trim().toIntOrNull()?.takeIf { it in 1..MAX_TARGET }
    }
}
