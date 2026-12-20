package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.fixtures.FIVE_PLAYERS
import com.leclaude.papayooreloaded.domain.fixtures.round5
import com.leclaude.papayooreloaded.domain.model.Variants
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameLifecycleTest {

    private val setup = GameSetup(FIVE_PLAYERS, Variants.NONE)
    private val records = listOf(RoundRecord(round5(10, 20, 30, 150, 40), target = 150))
    private val reached = GameEngine.progress(setup, records, currentTarget = 150)
    private val running = GameEngine.progress(setup, records, currentTarget = 300)

    @Test
    fun `reaching the target finishes the game`() {
        assertEquals(FinishState(at = 42, manual = false), GameLifecycle.finishAfterChange(reached, null, now = 42))
    }

    @Test
    fun `an existing finish keeps its date`() {
        val finish = FinishState(at = 1, manual = false)
        assertEquals(finish, GameLifecycle.finishAfterChange(reached, finish, now = 42))
    }

    @Test
    fun `a correction below the target reopens a game finished by the target`() {
        assertNull(GameLifecycle.finishAfterChange(running, FinishState(at = 1, manual = false), now = 42))
    }

    @Test
    fun `a manual finish is kept`() {
        val manual = FinishState(at = 1, manual = true)
        assertEquals(manual, GameLifecycle.finishAfterChange(running, manual, now = 42))
    }

    @Test
    fun `resuming needs a target above every score`() {
        assertEquals(151, GameLifecycle.minimumTarget(reached))
        assertEquals(200, GameLifecycle.targetForResume(reached, requested = 200))
        assertFailsWith<IllegalArgumentException> { GameLifecycle.targetForResume(reached, requested = null) }
        assertFailsWith<IllegalArgumentException> { GameLifecycle.targetForResume(reached, requested = 150) }
        assertEquals(300, GameLifecycle.targetForResume(running, requested = null))
    }

    @Test
    fun `saved game exposes its progress`() {
        val game = SavedGame(
            id = 7,
            createdAt = 0,
            setup = setup,
            records = records,
            target = 150,
            finish = FinishState(at = 1, manual = false),
        )
        assertTrue(game.isFinished)
        assertTrue(game.progress.isTargetReached)
        assertFalse(game.copy(finish = null).isFinished)
    }
}
