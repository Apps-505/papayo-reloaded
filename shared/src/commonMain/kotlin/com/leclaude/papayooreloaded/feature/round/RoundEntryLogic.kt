package com.leclaude.papayooreloaded.feature.round

import com.leclaude.papayooreloaded.domain.model.EntryDraft
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.rules.CardTally
import com.leclaude.papayooreloaded.domain.rules.MissingPoints
import com.leclaude.papayooreloaded.domain.rules.PapayooDeck
import com.leclaude.papayooreloaded.domain.rules.RoundError
import com.leclaude.papayooreloaded.domain.rules.RoundRecord
import com.leclaude.papayooreloaded.domain.rules.RoundScore
import com.leclaude.papayooreloaded.domain.rules.RoundScorer

/** Chiffres d'un nombre de points d'une manche ou d'un pari : 250 au plus. */
internal const val MAX_POINT_DIGITS = 3

enum class EntryMode { TOTAL, DETAIL }

/**
 * Saisie de fin de manche en cours.
 *
 * Saisie rapide : [totals] (texte tapé), [papayooHolder] (facultatif) et [payooOneHolder].
 * Saisie détaillée : [payoos] cochés par joueur, [detailPapayooHolder], joueur affiché [detailPlayer].
 * Correction : [bets] (texte tapé, vide = pas de pari) remplace les paris du début de manche ; null hors correction.
 */
data class RoundEntryForm(
    val mode: EntryMode = EntryMode.TOTAL,
    val totals: Map<PlayerId, String> = emptyMap(),
    val papayooHolder: PlayerId? = null,
    val payooOneHolder: PlayerId? = null,
    val payoos: Map<PlayerId, Set<Int>> = emptyMap(),
    val detailPapayooHolder: PlayerId? = null,
    val detailPlayer: PlayerId? = null,
    val bets: Map<PlayerId, String>? = null,
) {
    val tally: CardTally get() = CardTally(payoos, detailPapayooHolder)

    /** Saisie à enregistrer tant que la manche n'est pas validée. */
    fun toDraft(): EntryDraft = EntryDraft(
        detailed = mode == EntryMode.DETAIL,
        trickPoints = parseNumbers(totals),
        papayooHolder = papayooHolder,
        payooOneHolder = payooOneHolder,
        payoos = payoos.filterValues { it.isNotEmpty() },
        detailPapayooHolder = detailPapayooHolder,
        detailPlayer = detailPlayer,
    )

    companion object {
        /** Formulaire repris là où la saisie s'est arrêtée. */
        fun from(draft: EntryDraft): RoundEntryForm = RoundEntryForm(
            mode = if (draft.detailed) EntryMode.DETAIL else EntryMode.TOTAL,
            totals = draft.trickPoints.mapValues { it.value.toString() },
            papayooHolder = draft.papayooHolder,
            payooOneHolder = draft.payooOneHolder,
            payoos = draft.payoos,
            detailPapayooHolder = draft.detailPapayooHolder,
            detailPlayer = draft.detailPlayer,
        )

        /** Formulaire pré-rempli pour corriger une manche enregistrée (saisie rapide). */
        fun from(record: RoundRecord): RoundEntryForm = RoundEntryForm(
            totals = record.input.trickPoints.mapValues { it.value.toString() },
            papayooHolder = record.input.papayooHolder,
            payooOneHolder = record.input.payooOneHolder,
            bets = record.input.bets.mapValues { it.value.toString() },
        )
    }
}

/** Nombres tapés ; un champ vide (ou non numérique) est ignoré. */
private fun parseNumbers(texts: Map<PlayerId, String>): Map<PlayerId, Int> =
    texts.mapNotNull { (player, text) -> text.trim().toIntOrNull()?.let { player to it } }.toMap()

/**
 * Évaluation d'une saisie.
 *
 * @property input saisie complète, ou null tant qu'un total manque (saisie rapide)
 *   ou qu'une carte n'est pas attribuée (saisie détaillée).
 * @property remaining points des plis restant à attribuer sur 250 ; négatif si la saisie dépasse.
 * @property suggestions points proposés aux joueurs sans total (saisie rapide).
 * @property score résultat de la manche, si la saisie est complète et valide.
 */
data class RoundEntryEvaluation(
    val input: RoundInput?,
    val remaining: Int,
    val suggestions: Map<PlayerId, Int>,
    val errors: List<RoundError>,
    val score: RoundScore?,
)

/** Construit la saisie du domaine à partir du formulaire, et la vérifie. */
object RoundEntryLogic {

    fun evaluate(
        form: RoundEntryForm,
        players: List<PlayerId>,
        variants: Variants,
        papayooSuit: Suit?,
        bets: Map<PlayerId, Int>,
    ): RoundEntryEvaluation {
        val points = trickPoints(form, players)
        val complete = points.size == players.size &&
            (form.mode == EntryMode.TOTAL || form.tally.isComplete)
        val input = if (complete) {
            RoundInput(
                trickPoints = points,
                papayooSuit = papayooSuit,
                papayooHolder = if (form.mode == EntryMode.TOTAL) form.papayooHolder else form.detailPapayooHolder,
                payooOneHolder = payooOneHolder(form, variants),
                bets = form.bets?.let(::parseNumbers) ?: bets,
            )
        } else {
            null
        }
        val errors = input?.let { RoundScorer.validate(it, players, variants) }.orEmpty()
        return RoundEntryEvaluation(
            input = input,
            remaining = MissingPoints.remaining(points),
            suggestions = if (form.mode == EntryMode.TOTAL) MissingPoints.suggest(points, players) else emptyMap(),
            errors = errors,
            score = if (input != null && errors.isEmpty()) RoundScorer.score(input, players, variants) else null,
        )
    }

    private fun trickPoints(form: RoundEntryForm, players: List<PlayerId>): Map<PlayerId, Int> = when (form.mode) {
        EntryMode.TOTAL -> players.mapNotNull { player ->
            form.totals[player]?.trim()?.toIntOrNull()?.let { player to it }
        }.toMap()

        EntryMode.DETAIL -> form.tally.trickPoints(players)
    }

    private fun payooOneHolder(form: RoundEntryForm, variants: Variants): PlayerId? = when (form.mode) {
        EntryMode.TOTAL -> form.payooOneHolder.takeIf { variants.payooOneBonus }
        EntryMode.DETAIL -> form.tally.payooOneHolder
    }

    /** Payoos qu'on peut cocher pour [player] : ceux qui ne sont pas déjà attribués à un autre joueur. */
    fun isTakenByOther(form: RoundEntryForm, player: PlayerId, payoo: Int): Boolean =
        form.payoos.any { (owner, cards) -> owner != player && payoo in cards }

    /** Coche ou décoche [payoo] pour [player], sauf s'il appartient déjà à un autre joueur. */
    fun togglePayoo(form: RoundEntryForm, player: PlayerId, payoo: Int): RoundEntryForm {
        if (payoo !in PapayooDeck.PAYOO_MIN..PapayooDeck.PAYOO_MAX || isTakenByOther(form, player, payoo)) return form
        val cards = form.payoos[player].orEmpty()
        val updated = if (payoo in cards) cards - payoo else cards + payoo
        return form.copy(payoos = form.payoos + (player to updated))
    }
}
