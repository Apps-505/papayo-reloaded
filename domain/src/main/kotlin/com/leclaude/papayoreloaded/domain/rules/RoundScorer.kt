package com.leclaude.papayoreloaded.domain.rules

import com.leclaude.papayoreloaded.domain.model.PlayerId
import com.leclaude.papayoreloaded.domain.model.RoundInput
import com.leclaude.papayoreloaded.domain.model.Variants

/** Vérifie et calcule le score d'une manche selon les variantes de la partie. */
object RoundScorer {

    private const val PAYOO_ONE_BONUS = -10

    /** Liste des erreurs de saisie ; vide si la manche peut être validée. */
    fun validate(input: RoundInput, players: List<PlayerId>, variants: Variants): List<RoundError> {
        if (input.trickPoints.keys != players.toSet()) return listOf(RoundError.PlayersMismatch)
        return buildList {
            input.trickPoints.filterValues { it < 0 }.keys.forEach { add(RoundError.NegativePoints(it)) }
            val total = input.trickPoints.values.sum()
            if (total != PapayooDeck.ROUND_TOTAL) add(RoundError.WrongTotal(total))
            addAll(holderErrors(input, variants))
            addAll(betErrors(input, players, variants))
        }
    }

    /**
     * Score de la manche. La saisie doit être valide (voir [validate]).
     *
     * Grand Chelem : le joueur qui a ramassé les 250 points marque 0 et chacun des autres 250.
     * Il garde le bonus du Payoo 1, puisqu'il l'a forcément ramassé.
     *
     * Paris : un pari est réussi si les points des plis égalent l'annonce ; il rapporte alors l'annonce en négatif.
     * Pendant un Grand Chelem, les paris sont jugés sur les points des plis réellement ramassés
     * (règle provisoire, à confirmer : voir docs/adr/0003-regles-du-jeu.md).
     */
    fun score(input: RoundInput, players: List<PlayerId>, variants: Variants): RoundScore {
        val errors = validate(input, players, variants)
        require(errors.isEmpty()) { "Saisie de manche invalide : $errors" }
        val grandSlam = if (variants.grandSlam) {
            players.firstOrNull { input.trickPoints.getValue(it) == PapayooDeck.ROUND_TOTAL }
        } else {
            null
        }
        val scores = players.associateWith { player ->
            val trickPoints = input.trickPoints.getValue(player)
            PlayerRoundScore(
                trickPoints = trickPoints,
                basePoints = basePoints(player, trickPoints, grandSlam),
                payooOneBonus = if (variants.payooOneBonus && input.payooOneHolder == player) PAYOO_ONE_BONUS else 0,
                bet = betOutcome(input.bets[player], trickPoints, variants),
            )
        }
        return RoundScore(players = scores, grandSlam = grandSlam)
    }

    private fun basePoints(player: PlayerId, trickPoints: Int, grandSlam: PlayerId?): Int = when (grandSlam) {
        null -> trickPoints
        player -> 0
        else -> PapayooDeck.ROUND_TOTAL
    }

    private fun betOutcome(announced: Int?, trickPoints: Int, variants: Variants): BetOutcome? {
        val betVariant = variants.bet
        return when {
            betVariant == null || announced == null -> null
            announced == trickPoints -> BetOutcome.Won(announced)
            else -> BetOutcome.Lost(announced, betVariant.missPenalty.pointsFor(announced))
        }
    }

    private fun holderErrors(input: RoundInput, variants: Variants): List<RoundError> = buildList {
        val payooOneHolder = input.payooOneHolder
        if (variants.payooOneBonus && payooOneHolder == null) add(RoundError.PayooOneHolderMissing)
        if (payooOneHolder != null && input.pointsOf(payooOneHolder) < PapayooDeck.PAYOO_ONE) {
            add(RoundError.HolderWithoutPoints(payooOneHolder))
        }
        val papayooHolder = input.papayooHolder
        if (papayooHolder != null && input.pointsOf(papayooHolder) < PapayooDeck.PAPAYOO_VALUE) {
            add(RoundError.HolderWithoutPoints(papayooHolder))
        }
    }

    private fun betErrors(input: RoundInput, players: List<PlayerId>, variants: Variants): List<RoundError> = when {
        input.bets.isEmpty() -> emptyList()
        variants.bet == null -> listOf(RoundError.BetsNotAllowed)
        !players.containsAll(input.bets.keys) -> listOf(RoundError.PlayersMismatch)
        else ->
            input.bets
                .filterValues { it !in 0..PapayooDeck.ROUND_TOTAL }
                .keys
                .map { RoundError.InvalidBet(it) }
    }

    private fun RoundInput.pointsOf(player: PlayerId): Int = trickPoints[player] ?: 0
}
