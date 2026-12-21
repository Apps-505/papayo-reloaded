package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.fixtures.CAMILLE
import com.leclaude.papayooreloaded.domain.fixtures.FIVE_PLAYERS
import com.leclaude.papayooreloaded.domain.fixtures.JULIE
import com.leclaude.papayooreloaded.domain.fixtures.LEA
import com.leclaude.papayooreloaded.domain.fixtures.PAUL
import com.leclaude.papayooreloaded.domain.fixtures.SAM
import com.leclaude.papayooreloaded.domain.fixtures.round5
import com.leclaude.papayooreloaded.domain.model.BetPenalty
import com.leclaude.papayooreloaded.domain.model.BetVariant
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.Variants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RoundScorerTest {

    private val fixedPenalty = Variants(bet = BetVariant(BetPenalty.Fixed()))
    private val allVariants = Variants(
        grandSlam = true,
        payooOneBonus = true,
        bet = BetVariant(BetPenalty.Fixed()),
    )

    private fun totals(score: RoundScore): List<Int> = FIVE_PLAYERS.map { score.totalOf(it) }

    @Test
    fun base_rules_keep_trick_points() {
        val score = RoundScorer.score(round5(15, 52, 6, 169, 8), FIVE_PLAYERS, Variants.NONE)
        assertEquals(listOf(15, 52, 6, 169, 8), totals(score))
        assertNull(score.grandSlam)
    }

    @Test
    fun mockup_example_with_bets_and_payoo_one_bonus() {
        val input = round5(
            camille = 15,
            paul = 52,
            julie = 6,
            sam = 169,
            lea = 8,
            payooOneHolder = LEA,
            papayooHolder = SAM,
            bets = mapOf(CAMILLE to 15, JULIE to 0, LEA to 8),
        )
        val score = RoundScorer.score(input, FIVE_PLAYERS, allVariants)
        assertEquals(listOf(0, 52, 26, 169, -10), totals(score))
        assertEquals(BetOutcome.Won(15), score.players.getValue(CAMILLE).bet)
        assertEquals(BetOutcome.Lost(0, 20), score.players.getValue(JULIE).bet)
        assertNull(score.players.getValue(PAUL).bet)
    }

    @Test
    fun missed_bet_penalty_can_equal_the_announce() {
        val variants = Variants(bet = BetVariant(BetPenalty.EqualToBet))
        val input = round5(30, 50, 60, 100, 10, bets = mapOf(PAUL to 35))
        val score = RoundScorer.score(input, FIVE_PLAYERS, variants)
        assertEquals(85, score.totalOf(PAUL))
    }

    @Test
    fun fixed_penalty_is_configurable() {
        val variants = Variants(bet = BetVariant(BetPenalty.Fixed(points = 5)))
        val score = RoundScorer.score(round5(30, 50, 60, 100, 10, bets = mapOf(PAUL to 35)), FIVE_PLAYERS, variants)
        assertEquals(55, score.totalOf(PAUL))
        assertFailsWith<IllegalArgumentException> { BetPenalty.Fixed(points = -1) }
    }

    @Test
    fun fixed_penalty_can_be_zero() {
        val variants = Variants(bet = BetVariant(BetPenalty.Fixed(points = 0)))
        val score = RoundScorer.score(round5(30, 50, 60, 100, 10, bets = mapOf(PAUL to 35)), FIVE_PLAYERS, variants)
        assertEquals(50, score.totalOf(PAUL))
    }

    @Test
    fun grand_slam_gives_0_to_its_author_and_250_to_the_others() {
        val input = round5(0, 0, 250, 0, 0, payooOneHolder = JULIE)
        val score = RoundScorer.score(input, FIVE_PLAYERS, allVariants)
        assertEquals(JULIE, score.grandSlam)
        assertEquals(listOf(250, 250, -10, 250, 250), totals(score))
    }

    @Test
    fun without_the_grand_slam_variant_250_points_stay_250_points() {
        val score = RoundScorer.score(round5(0, 0, 250, 0, 0), FIVE_PLAYERS, Variants.NONE)
        assertNull(score.grandSlam)
        assertEquals(250, score.totalOf(JULIE))
    }

    @Test
    fun bets_during_a_grand_slam_are_judged_on_the_points_actually_taken() {
        val variants = allVariants.copy(payooOneBonus = false)
        val input = round5(0, 0, 250, 0, 0, bets = mapOf(CAMILLE to 0, JULIE to 250))
        val score = RoundScorer.score(input, FIVE_PLAYERS, variants)
        assertEquals(250, score.totalOf(CAMILLE))
        assertEquals(-250, score.totalOf(JULIE))
    }

    @Test
    fun a_valid_round_has_no_errors() {
        assertTrue(RoundScorer.validate(round5(50, 50, 50, 50, 50), FIVE_PLAYERS, Variants.NONE).isEmpty())
    }

    @Test
    fun total_must_be_250() {
        val errors = RoundScorer.validate(round5(50, 50, 50, 50, 40), FIVE_PLAYERS, Variants.NONE)
        assertEquals(listOf<RoundError>(RoundError.WrongTotal(240)), errors)
    }

    @Test
    fun every_player_of_the_game_must_be_scored() {
        val input = RoundInput(trickPoints = mapOf(CAMILLE to 250))
        assertEquals(
            listOf<RoundError>(RoundError.PlayersMismatch),
            RoundScorer.validate(input, FIVE_PLAYERS, Variants.NONE),
        )
    }

    @Test
    fun negative_points_are_rejected() {
        val errors = RoundScorer.validate(round5(-10, 60, 50, 100, 50), FIVE_PLAYERS, Variants.NONE)
        assertEquals(listOf<RoundError>(RoundError.NegativePoints(CAMILLE)), errors)
    }

    @Test
    fun payoo_one_holder_is_required_with_the_bonus_and_must_have_points() {
        val variants = Variants(payooOneBonus = true)
        assertEquals(
            listOf<RoundError>(RoundError.PayooOneHolderMissing),
            RoundScorer.validate(round5(50, 50, 50, 50, 50), FIVE_PLAYERS, variants),
        )
        assertEquals(
            listOf<RoundError>(RoundError.HolderWithoutPoints(CAMILLE)),
            RoundScorer.validate(round5(0, 50, 50, 50, 100, payooOneHolder = CAMILLE), FIVE_PLAYERS, variants),
        )
    }

    @Test
    fun papayoo_holder_must_have_at_least_40_points() {
        val errors = RoundScorer.validate(
            round5(39, 50, 50, 50, 61, papayooHolder = CAMILLE),
            FIVE_PLAYERS,
            Variants.NONE,
        )
        assertEquals(listOf<RoundError>(RoundError.HolderWithoutPoints(CAMILLE)), errors)
    }

    @Test
    fun bets_need_the_variant_known_players_and_a_value_between_0_and_250() {
        val input = round5(50, 50, 50, 50, 50, bets = mapOf(CAMILLE to 10))
        assertEquals(
            listOf<RoundError>(RoundError.BetsNotAllowed),
            RoundScorer.validate(input, FIVE_PLAYERS, Variants.NONE),
        )

        val stranger = round5(50, 50, 50, 50, 50, bets = mapOf(PlayerId(99) to 10))
        assertEquals(
            listOf<RoundError>(RoundError.PlayersMismatch),
            RoundScorer.validate(stranger, FIVE_PLAYERS, fixedPenalty),
        )

        val invalid = round5(50, 50, 50, 50, 50, bets = mapOf(SAM to 251, LEA to -1))
        assertEquals(
            setOf<RoundError>(RoundError.InvalidBet(SAM), RoundError.InvalidBet(LEA)),
            RoundScorer.validate(invalid, FIVE_PLAYERS, fixedPenalty).toSet(),
        )
    }

    @Test
    fun scoring_an_invalid_round_fails() {
        assertFailsWith<IllegalArgumentException> {
            RoundScorer.score(round5(10, 10, 10, 10, 10), FIVE_PLAYERS, Variants.NONE)
        }
    }
}
