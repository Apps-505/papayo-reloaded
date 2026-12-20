package com.leclaude.papayooreloaded.data.db

import com.leclaude.papayooreloaded.domain.model.BetPenalty
import com.leclaude.papayooreloaded.domain.model.BetVariant
import com.leclaude.papayooreloaded.domain.model.PassRotation
import com.leclaude.papayooreloaded.domain.model.Variants
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class VariantsMapperTest {

    private fun roundTrip(variants: Variants) = VariantsMapper.toDomain(VariantsMapper.toColumns(variants))

    @Test
    fun `every combination survives a round trip`() {
        val samples = listOf(
            Variants.NONE,
            Variants(grandSlam = true, payooOneBonus = true, exactScore = true),
            Variants(bet = BetVariant(BetPenalty.EqualToBet)),
            Variants(bet = BetVariant(BetPenalty.Fixed(points = 35))),
            Variants(passRotation = PassRotation.LeftRight()),
            Variants(passRotation = PassRotation.LeftRight(withNoPassRound = true)),
            Variants(passRotation = PassRotation.Progressive),
        )
        samples.forEach { assertEquals(it, roundTrip(it)) }
    }

    @Test
    fun `codes are stored as stable text`() {
        val columns = VariantsMapper.toColumns(
            Variants(bet = BetVariant(BetPenalty.Fixed(points = 20)), passRotation = PassRotation.Progressive),
        )
        assertEquals("FIXED", columns.betPenalty)
        assertEquals(20, columns.betPenaltyPoints)
        assertEquals("PROGRESSIVE", columns.passRotation)
    }

    @Test
    fun `unknown codes are rejected`() {
        val columns = VariantsMapper.toColumns(Variants.NONE)
        assertFailsWith<IllegalStateException> { VariantsMapper.toDomain(columns.copy(betPenalty = "WHAT")) }
        assertFailsWith<IllegalStateException> { VariantsMapper.toDomain(columns.copy(passRotation = "WHAT")) }
    }
}
