package com.leclaude.papayooreloaded.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.data.backup.BackupMapper
import com.leclaude.papayooreloaded.data.backup.DefaultBackupRepository
import com.leclaude.papayooreloaded.data.backup.ImportMode
import com.leclaude.papayooreloaded.data.backup.ImportResult
import com.leclaude.papayooreloaded.data.db.PapayooDatabase
import com.leclaude.papayooreloaded.data.repository.DefaultGameRepository
import com.leclaude.papayooreloaded.data.repository.DefaultPlayerRepository
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.VariantChoice
import com.leclaude.papayooreloaded.domain.model.Variants
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Export puis import dans une autre base : fusion (doublons ignorés, joueurs rapprochés par nom) et remplacement. */
@RunWith(AndroidJUnit4::class)
class BackupRepositoryTest {

    private lateinit var source: PapayooDatabase
    private lateinit var target: PapayooDatabase

    @Before
    fun setUp() {
        source = inMemoryDatabase()
        target = inMemoryDatabase()
    }

    @After
    fun tearDown() {
        source.close()
        target.close()
    }

    private fun repositories(database: PapayooDatabase, time: FakeTimeSource = FakeTimeSource()) = Triple(
        DefaultPlayerRepository(database.playerDao(), time),
        DefaultGameRepository(database, database.gameDao(), database.lastVariantsDao(), time),
        DefaultBackupRepository(database, database.playerDao(), database.gameDao(), time),
    )

    private suspend fun seed(database: PapayooDatabase, names: List<String>): List<PlayerId> {
        val (players, games) = repositories(database)
        val seating = names.map { players.addPlayer(it).getOrThrow().id }
        val id = games.createGame(seating, 300, VariantChoice(enabled = false, variants = Variants.NONE))
        games.addRound(id, RoundInput(seating.zip(listOf(50, 50, 150)).toMap()))
        games.duplicateGame(id)
        return seating
    }

    @Test
    fun mergeAddsMissingGamesOnceAndMatchesPlayersByName() = runTest {
        seed(source, listOf("Camille", "Paul", "Julie"))
        val text = repositories(source).third.export()
        val (players, games, backup) = repositories(target)
        assertTrue(players.addPlayer("paul").isSuccess)

        val first = backup.import(BackupMapper.decode(text), ImportMode.MERGE)
        assertEquals(ImportResult(gamesAdded = 2, gamesSkipped = 0, playersAdded = 2), first)
        assertEquals(listOf("Camille", "Julie", "paul"), players.observePlayers().first().map { it.name })
        val imported = games.observeGames().first()
        val copy = imported.first { it.sourceGameId != null }
        assertEquals(imported.first { it.sourceGameId == null }.id, copy.sourceGameId)
        assertEquals(listOf(true), copy.records.map { it.inherited })

        val again = backup.import(BackupMapper.decode(text), ImportMode.MERGE)
        assertEquals(ImportResult(gamesAdded = 0, gamesSkipped = 2, playersAdded = 0), again)
        assertEquals(2, games.observeGames().first().size)
    }

    @Test
    fun importKeepsTheIconOfAnExistingPlayerAndTakesTheFileIconForANewOne() = runTest {
        seed(source, listOf("Camille", "Paul", "Julie"))
        val (sourcePlayers) = repositories(source)
        val byName = sourcePlayers.observePlayers().first().associateBy { it.name }
        sourcePlayers.setIcon(byName.getValue("Camille").id, "fox")
        sourcePlayers.setIcon(byName.getValue("Paul").id, "octopus")
        val text = repositories(source).third.export()
        val (players, _, backup) = repositories(target)
        val paul = players.addPlayer("Paul", icon = "trumpet").getOrThrow()

        backup.import(BackupMapper.decode(text), ImportMode.MERGE)
        val icons = players.observePlayers().first().associate { it.name to it.icon }
        assertEquals("fox", icons["Camille"])
        assertEquals("trumpet", icons[paul.name])
        // Ancienne sauvegarde sans icône : une icône est tirée.
        val withoutIcons = text.replace(Regex("\"icon\": \"[a-z_]+\""), "\"icon\": null")
        val (emptyPlayers, _, emptyBackup) = repositories(inMemoryDatabase())
        emptyBackup.import(BackupMapper.decode(withoutIcons), ImportMode.MERGE)
        assertTrue(emptyPlayers.observePlayers().first().all { it.icon != null })
    }

    @Test
    fun replaceDeletesCurrentDataFirst() = runTest {
        seed(source, listOf("Camille", "Paul", "Julie"))
        seed(target, listOf("Hugo", "Inès", "Marc"))
        val text = repositories(source).third.export()
        val (players, games, backup) = repositories(target)

        val result = backup.import(BackupMapper.decode(text), ImportMode.REPLACE)
        assertEquals(2, result.gamesAdded)
        assertEquals(listOf("Camille", "Julie", "Paul"), players.observePlayers().first().map { it.name })
        assertEquals(2, games.observeGames().first().size)
        assertTrue(backup.hasData())
    }
}
