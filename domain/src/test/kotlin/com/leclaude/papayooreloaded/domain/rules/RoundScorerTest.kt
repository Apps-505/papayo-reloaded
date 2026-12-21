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
import org.junit.Test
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
    fun `base rules keep trick points`() {
        val score = RoundScorer.score(round5(15, 52, 6, 169, 8), FIVE_PLAYERS, Variants.NONE)
        assertEquals(listOf(15, 52, 6, 169, 8), totals(score))
        assertNull(score.grandSlam)
    }

    @Test
    fun `mockup example with bets and payoo one bonus`() {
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
    fun `missed bet penalty can equal the announce`() {
        val variants = Variants(bet = BetVariant(BetPenalty.EqualToBet))
        val input = round5(30, 50, 60, 100, 10, bets = mapOf(PAUL to 35))
        val score = RoundScorer.score(input, FIVE_PLAYERS, variants)
        assertEquals(85, score.totalOf(PAUL))
    }

    @Test
    fun `fixed penalty is configurable`() {
        val variants = Variants(bet = BetVariant(BetPenalty.Fixed(points = 5)))
        val score = RoundScorer.score(round5(30, 50, 60, 100, 10, bets = mapOf(PAUL to 35)), FIVE_PLAYERS, variants)
        assertEquals(55, score.totalOf(PAUL))
        assertFailsWith<IllegalArgumentException> { BetPenalty.Fixed(points = -1) }
    }

    @Test
    fun `fixed penalty can be zero`() {
        val variants = Variants(bet = BetVariant(BetPenalty.Fixed(points = 0)))
        val score = RoundScorer.score(round5(30, 50, 60, 100, 10, bets = mapOf(PAUL to 35)), FIVE_PLAYERS, variants)
        assertEquals(50, score.totalOf(PAUL))
    }

    @Test
    fun `grand slam gives 0 to its author and 250 to the others`() {
        val input = round5(0, 0, 250, 0, 0, payooOneHolder = JULIE)
        val score = RoundScorer.score(input, FIVE_PLAYERS, allVariants)
        assertEquals(JULIE, score.grandSlam)
        assertEquals(listOf(250, 250, -10, 250, 250), totals(score))
    }

    @Test
    fun `without the grand slam variant 250 points stay 250 points`() {
        val score = RoundScorer.score(round5(0, 0, 250, 0, 0), FIVE_PLAYERS, Variants.NONE)
        assertNull(score.grandSlam)
        assertEquals(250, score.totalOf(JULIE))
    }

    @Test
    fun `bets during a grand slam are judged on the points actually taken`() {
        val variants = allVariants.copy(payooOneBonus = false)
        val input = round5(0, 0, 250, 0, 0, bets = mapOf(CAMILLE to 0, JULIE to 250))
        val score = RoundScorer.score(input, FIVE_PLAYERS, variants)
        assertEquals(250, score.totalOf(CAMILLE))
        assertEquals(-250, score.totalOf(JULIE))
    }

    @Test
    fun `a valid round has no errors`() {
        assertTrue(RoundScorer.validate(round5(50, 50, 50, 50, 50), FIVE_PLAYERS, Variants.NONE).isEmpty())
    }

    @Test
    fun `total must be 250`() {
        val errors = RoundScorer.validate(round5(50, 50, 50, 50, 40), FIVE_PLAYERS, Variants.NONE)
        assertEquals(listOf<RoundError>(RoundError.WrongTotal(240)), errors)
    }

    @Test
    fun `every player of the game must be scored`() {
        val input = RoundInput(trickPoints = mapOf(CAMILLE to 250))
        assertEquals(
            listOf<RoundError>(RoundError.PlayersMismatch),
            RoundScorer.validate(input, FIVE_PLAYERS, Variants.NONE),
        )
    }

    @Test
    fun `negative points are rejected`() {
        val errors = RoundScorer.validate(round5(-10, 60, 50, 100, 50), FIVE_PLAYERS, Variants.NONE)
        assertEquals(listOf<RoundError>(RoundError.NegativePoints(CAMILLE)), errors)
    }

    @Test
    fun `payoo one holder is required with the bonus and must have points`() {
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
    fun `papayoo holder must have at least 40 points`() {
        val errors = RoundScorer.validate(
            round5(39, 50, 50, 50, 61, papayooHolder = CAMILLE),
            FIVE_PLAYERS,
            Variants.NONE,
        )
        assertEquals(listOf<RoundError>(RoundError.HolderWithoutPoints(CAMILLE)), errors)
    }

    @Test
    fun `bets need the variant, known players and a value between 0 and 250`() {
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
    fun `scoring an invalid round fails`() {
        assertFailsWith<IllegalArgumentException> {
            RoundScorer.score(round5(10, 10, 10, 10, 10), FIVE_PLAYERS, Variants.NONE)
        }
    }
}
