package com.leclaude.papayooreloaded.testing

import com.leclaude.papayooreloaded.domain.model.BetPenalty
import com.leclaude.papayooreloaded.domain.model.BetVariant
import com.leclaude.papayooreloaded.domain.model.PassRotation
import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.rules.GameSetup
import com.leclaude.papayooreloaded.domain.rules.RoundRecord
import com.leclaude.papayooreloaded.domain.rules.SavedGame

/** Joueurs et parties d'exemple pour les tests de l'application. */
object SampleGames {
    val players = listOf("Camille", "Paul", "Julie", "Sam", "Léa").mapIndexed { index, name ->
        Player(PlayerId(index + 1L), name)
    }
    val ids = players.map { it.id }

    /** Icônes des joueurs d'exemple (et de Max, qui arrive en cours de partie), par nom. */
    val icons = mapOf(
        "Camille" to "fox",
        "Paul" to "octopus",
        "Julie" to "sunflower",
        "Sam" to "trumpet",
        "Léa" to "butterfly",
        "Max" to "guitar",
    )

    val variants = Variants(
        grandSlam = true,
        payooOneBonus = true,
        bet = BetVariant(BetPenalty.Fixed()),
        passRotation = PassRotation.Progressive,
    )

    /** Points des plis dans l'ordre des joueurs. */
    fun round(vararg points: Int, payooOne: Int = 0, papayoo: Int? = null, bets: Map<Int, Int> = emptyMap()) =
        RoundInput(
            trickPoints = ids.zip(points.toList()).toMap(),
            payooOneHolder = ids[payooOne],
            papayooHolder = papayoo?.let { ids[it] },
            bets = bets.mapKeys { ids[it.key] },
        )

    fun game(records: List<RoundInput>, target: Int = 350, id: Long = 1) = SavedGame(
        id = id,
        createdAt = 1_766_200_000_000,
        setup = GameSetup(ids, variants, firstDealer = ids[2]),
        records = records.map { RoundRecord(it, target) },
        target = target,
        finish = null,
    )
}
