package com.leclaude.papayooreloaded.feature.editgame

import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.VariantChoice
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.rules.DealRules
import com.leclaude.papayooreloaded.domain.rules.EditError
import com.leclaude.papayooreloaded.domain.rules.GameEdit
import com.leclaude.papayooreloaded.domain.rules.GameEditing
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import com.leclaude.papayooreloaded.feature.newgame.NameError
import com.leclaude.papayooreloaded.feature.newgame.NewGameUiState

/**
 * Saisie de l'écran « Modifier la partie ».
 *
 * @property seated joueurs présents à partir de la prochaine manche, dans le sens des aiguilles d'une montre.
 * @property arrivals score d'arrivée tapé pour chaque joueur qui arrive ou revient.
 * @property dealer donneur de la prochaine manche ; null s'il faut le choisir (donneur retiré).
 */
data class EditGameForm(
    val seated: List<PlayerId>,
    val arrivals: Map<PlayerId, String>,
    val dealer: PlayerId?,
    val rotation: DealerRotation,
    val target: String,
    val variantChoice: VariantChoice,
)

/** Joueur de l'écran : présent (avec sa couleur dans la partie) ou proposé à l'ajout. */
data class EditSeatUi(
    val player: Player,
    val colorIndex: Int,
    val arriving: Boolean,
    val arrivalText: String,
    val arrivalValid: Boolean,
)

/**
 * État de l'écran.
 *
 * @property nextRound numéro de la manche à partir de laquelle la modification vaut.
 * @property roundStarted une manche est commencée (couleur du Papayoo ou paris saisis).
 * @property erasesDraft la modification effacera la saisie de cette manche (joueurs, ordre, donneur ou sens changent).
 * @property minimumTarget plus petite cible acceptée.
 * @property defaultArrival score d'arrivée proposé (moyenne des scores).
 */
data class EditGameUi(
    val nextRound: Int,
    val seats: List<EditSeatUi>,
    val available: List<Player>,
    val dealer: Player?,
    val rotation: DealerRotation,
    val target: String,
    val minimumTarget: Int,
    val targetValid: Boolean,
    val variantChoice: VariantChoice,
    val defaultArrival: Int,
    val roundStarted: Boolean,
    val erasesDraft: Boolean,
    val errors: List<EditError>,
) {
    val playerCountValid: Boolean get() = DealRules.isValidPlayerCount(seats.size)
    val canSave: Boolean get() = errors.isEmpty()
}

data class EditGameUiState(
    val loading: Boolean = true,
    val edit: EditGameUi? = null,
    val newPlayerDialog: Boolean = false,
    val nameError: NameError? = null,
    val saving: Boolean = false,
    val saved: Boolean = false,
)

/** Passage de la saisie à la modification du domaine, et état affiché (fonctions pures, testées). */
object EditGameLogic {

    /** Saisie de départ : la partie telle qu'elle est (changement déjà prévu compris). */
    fun initialForm(game: SavedGame): EditGameForm {
        val progress = game.progress
        val pending = progress.changeBefore(progress.nextRoundNumber)
        return EditGameForm(
            seated = progress.setup.players,
            arrivals = pending?.arrivals.orEmpty().mapValues { it.value.toString() },
            dealer = progress.nextRound.dealer,
            rotation = progress.setup.dealerRotation,
            target = game.target.toString(),
            variantChoice = VariantChoice(
                enabled = progress.setup.variants != Variants.NONE,
                variants = progress.setup.variants,
            ),
        )
    }

    /** Joueurs qui arrivent ou reviennent : absents avant la prochaine manche. */
    fun arriving(form: EditGameForm, game: SavedGame): List<PlayerId> {
        val present = GameEditing.base(game).progress.setup.players
        return form.seated.filterNot { it in present }
    }

    fun arrivalScore(text: String): Int? = text.trim().toIntOrNull()?.takeIf { it >= 0 }

    /** Score d'arrivée tapé pour [player], ou celui proposé par défaut. */
    fun arrivalText(form: EditGameForm, game: SavedGame, player: PlayerId): String =
        form.arrivals[player] ?: GameEditing.defaultArrivalScore(GameEditing.base(game).progress).toString()

    /** Modification demandée, ou null tant qu'il manque le donneur, la cible ou un score d'arrivée. */
    fun toEdit(form: EditGameForm, game: SavedGame): GameEdit? {
        val target = NewGameUiState.parseTarget(form.target)
        val arrivals = arriving(form, game).associateWith { arrivalScore(arrivalText(form, game, it)) }
        val dealer = form.dealer
        return if (dealer == null || target == null || arrivals.values.any { it == null }) {
            null
        } else {
            GameEdit(
                players = form.seated,
                variants = form.variantChoice.effective,
                nextDealer = dealer,
                dealerRotation = form.rotation,
                target = target,
                arrivals = arrivals.mapValues { requireNotNull(it.value) },
            )
        }
    }

    fun map(form: EditGameForm, game: SavedGame, players: List<Player>): EditGameUi {
        val byId = players.associateBy { it.id }
        val base = GameEditing.base(game).progress
        val arriving = arriving(form, game).toSet()
        val defaultArrival = GameEditing.defaultArrivalScore(base)
        val edit = toEdit(form, game)
        val minimumTarget = (
            form.seated.mapNotNull { id ->
                if (id in arriving) arrivalScore(arrivalText(form, game, id)) else base.totals[id]
            }.maxOrNull() ?: 0
            ) + 1
        val errors = edit?.let { GameEditing.validate(it, game) } ?: incomplete(form, game, arriving)
        val everyone = game.progress.allPlayers
        // Nouveaux venus : couleurs suivantes, dans l'ordre où ils sont ajoutés (comme sur l'écran de la partie).
        val newcomers = form.seated.filterNot { it in everyone }
        return EditGameUi(
            nextRound = base.nextRoundNumber,
            seats = form.seated.mapNotNull { id ->
                val player = byId[id] ?: return@mapNotNull null
                val text = arrivalText(form, game, id)
                EditSeatUi(
                    player = player,
                    colorIndex = everyone.indexOf(id).takeIf { it >= 0 } ?: (everyone.size + newcomers.indexOf(id)),
                    arriving = id in arriving,
                    arrivalText = text,
                    arrivalValid = arrivalScore(text) != null,
                )
            },
            available = players.filter { it.id !in form.seated },
            dealer = form.dealer?.let(byId::get),
            rotation = form.rotation,
            target = form.target,
            minimumTarget = minimumTarget,
            targetValid = NewGameUiState.parseTarget(form.target)?.let { it >= minimumTarget } == true,
            variantChoice = form.variantChoice,
            defaultArrival = defaultArrival,
            roundStarted = game.isRoundStarted,
            erasesDraft = game.isRoundStarted && edit != null && !GameEditing.keepsDraft(edit, game),
            errors = errors,
        )
    }

    /** Erreurs d'une saisie incomplète (donneur, cible ou score d'arrivée manquant). */
    private fun incomplete(form: EditGameForm, game: SavedGame, arriving: Set<PlayerId>): List<EditError> = buildList {
        if (!DealRules.isValidPlayerCount(form.seated.size)) add(EditError.PlayerCount)
        if (form.dealer == null) add(EditError.DealerAbsent)
        if (NewGameUiState.parseTarget(form.target) == null) add(EditError.TargetTooLow(1))
        if (arriving.any { arrivalScore(arrivalText(form, game, it)) == null }) add(EditError.Arrivals)
    }
}
