package com.leclaude.papayooreloaded.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.data.db.PapayooDatabase
import com.leclaude.papayooreloaded.data.db.PlayerEntity
import com.leclaude.papayooreloaded.data.repository.DefaultPlayerRepository
import com.leclaude.papayooreloaded.data.repository.PlayerNameError
import com.leclaude.papayooreloaded.ui.icons.PlayerIcons
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class PlayerRepositoryTest {

    private lateinit var database: PapayooDatabase
    private lateinit var repository: DefaultPlayerRepository

    @Before
    fun setUp() {
        database = inMemoryDatabase()
        repository = DefaultPlayerRepository(database.playerDao(), FakeTimeSource())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun playersAreSortedIgnoringCase() = runTest {
        repository.addPlayer("paul")
        repository.addPlayer("  Camille ")
        repository.addPlayer("Léa")
        assertEquals(listOf("Camille", "Léa", "paul"), repository.observePlayers().first().map { it.name })
    }

    @Test
    fun blankAndDuplicateNamesAreRefused() = runTest {
        assertTrue(repository.addPlayer("Julie").isSuccess)
        assertIs<PlayerNameError.Blank>(repository.addPlayer("   ").exceptionOrNull())
        assertIs<PlayerNameError.AlreadyUsed>(repository.addPlayer("JULIE").exceptionOrNull())
        assertEquals(1, repository.observePlayers().first().size)
    }

    @Test
    fun newPlayersGetDistinctRandomIconsUnlessOneIsChosen() = runTest {
        val first = repository.addPlayer("Julie").getOrThrow()
        val second = repository.addPlayer("Paul").getOrThrow()
        assertNotNull(PlayerIcons.find(first.icon))
        assertNotEquals(first.icon, second.icon)
        assertEquals("fox", repository.addPlayer("Léa", icon = "fox").getOrThrow().icon)
        // Icône inconnue (catalogue plus récent) : tirée au hasard.
        assertNotNull(PlayerIcons.find(repository.addPlayer("Sam", icon = "inconnue").getOrThrow().icon))
    }

    @Test
    fun iconsCanBeChangedAndMissingOnesAreAssigned() = runTest {
        val julie = repository.addPlayer("Julie").getOrThrow()
        repository.setIcon(julie.id, "octopus")
        database.playerDao().insert(PlayerEntity(name = "Ancien", createdAt = 0, icon = null))
        repository.assignMissingIcons()
        val players = repository.observePlayers().first().associateBy { it.name }
        assertEquals("octopus", players.getValue("Julie").icon)
        assertNotNull(PlayerIcons.find(players.getValue("Ancien").icon))
    }
}
