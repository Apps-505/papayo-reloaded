package com.leclaude.papayooreloaded.data.db

import com.leclaude.papayooreloaded.domain.model.BetPenalty
import com.leclaude.papayooreloaded.domain.model.BetVariant
import com.leclaude.papayooreloaded.domain.model.PassRotation
import com.leclaude.papayooreloaded.domain.model.Variants

/**
 * Conversion des variantes du domaine en colonnes, et inversement.
 * Les codes texte sont figés : les changer demande une migration.
 */
object VariantsMapper {
    const val PENALTY_EQUAL_TO_BET = "EQUAL_TO_BET"
    const val PENALTY_FIXED = "FIXED"
    const val ROTATION_LEFT_RIGHT = "LEFT_RIGHT"
    const val ROTATION_PROGRESSIVE = "PROGRESSIVE"

    fun toColumns(variants: Variants): VariantsColumns {
        val penalty = variants.bet?.missPenalty
        val rotation = variants.passRotation
        return VariantsColumns(
            grandSlam = variants.grandSlam,
            payooOneBonus = variants.payooOneBonus,
            betPenalty = when (penalty) {
                null -> null
                BetPenalty.EqualToBet -> PENALTY_EQUAL_TO_BET
                is BetPenalty.Fixed -> PENALTY_FIXED
            },
            betPenaltyPoints = (penalty as? BetPenalty.Fixed)?.points,
            passRotation = when (rotation) {
                null -> null
                is PassRotation.LeftRight -> ROTATION_LEFT_RIGHT
                PassRotation.Progressive -> ROTATION_PROGRESSIVE
            },
            passNoPassRound = (rotation as? PassRotation.LeftRight)?.withNoPassRound ?: false,
            exactScore = variants.exactScore,
        )
    }

    fun toDomain(columns: VariantsColumns): Variants = Variants(
        grandSlam = columns.grandSlam,
        payooOneBonus = columns.payooOneBonus,
        bet = when (columns.betPenalty) {
            null -> null
            PENALTY_EQUAL_TO_BET -> BetVariant(BetPenalty.EqualToBet)
            PENALTY_FIXED -> BetVariant(BetPenalty.Fixed(columns.betPenaltyPoints ?: BetPenalty.Fixed.DEFAULT_POINTS))
            else -> error("Pénalité de pari inconnue : ${columns.betPenalty}")
        },
        passRotation = when (columns.passRotation) {
            null -> null
            ROTATION_LEFT_RIGHT -> PassRotation.LeftRight(withNoPassRound = columns.passNoPassRound)
            ROTATION_PROGRESSIVE -> PassRotation.Progressive
            else -> error("Rotation d'écart inconnue : ${columns.passRotation}")
        },
        exactScore = columns.exactScore,
    )
}
