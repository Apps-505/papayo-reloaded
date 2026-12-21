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

    @Test
    fun `the current game is the unfinished game used last`() {
        fun game(id: Long, createdAt: Long, lastActivityAt: Long, finished: Boolean = false) = SavedGame(
            id = id,
            createdAt = createdAt,
            setup = setup,
            records = emptyList(),
            target = 300,
            finish = if (finished) FinishState(at = lastActivityAt, manual = true) else null,
            lastActivityAt = lastActivityAt,
        )
        val older = game(1, createdAt = 10, lastActivityAt = 500)
        val newer = game(2, createdAt = 20, lastActivityAt = 30)
        val finished = game(3, createdAt = 30, lastActivityAt = 900, finished = true)
        assertEquals(1L, GameLifecycle.current(listOf(finished, newer, older))?.id)
        // Activité inconnue (0, parties d'avant la version 3 de la base) : la date de création compte.
        assertEquals(2L, GameLifecycle.current(listOf(game(1, 10, 0), game(2, 20, 0)))?.id)
        assertNull(GameLifecycle.current(listOf(finished)))
    }
}
