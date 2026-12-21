package com.leclaude.papayooreloaded.data.backup

import com.leclaude.papayooreloaded.domain.model.BetPenalty
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.PassRotation
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.Suit
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Rétrocompatibilité des sauvegardes. app/src/test/resources/backups contient un fichier de référence par version
 * publiée du format (v1.json, v2.json…) ; ces fichiers ne sont jamais modifiés.
 * - Chaque version publiée doit rester importable.
 * - Le format produit aujourd'hui doit être exactement celui du fichier de la version courante : un changement
 *   de format oblige à incrémenter BackupFile.CURRENT_VERSION et à ajouter le fichier de la nouvelle version.
 */
class BackupCompatibilityTest {

    private fun reference(version: Int): String =
        assertNotNull(javaClass.getResource("/backups/v$version.json"), "Fichier de référence v$version.json absent")
            .readText()

    @Test
    fun everyPublishedVersionCanStillBeImported() {
        for (version in 1..BackupFile.CURRENT_VERSION) {
            val content = BackupMapper.decode(reference(version))
            assertTrue(content.players.isNotEmpty() && content.games.isNotEmpty(), "Version $version vide")
        }
    }

    @Test
    fun version1IsReadWithAllItsDetails() {
        val content = BackupMapper.decode(reference(1))
        assertEquals(listOf("Camille", "Paul", "Léa"), content.players.map { it.name })

        val finished = content.games.single { it.id == 1L }
        assertEquals(200, finished.target)
        assertEquals(false, assertNotNull(finished.finish).manual)
        assertEquals(BetPenalty.Fixed(20), finished.setup.variants.bet?.missPenalty)
        assertEquals(PassRotation.LeftRight(withNoPassRound = true), finished.setup.variants.passRotation)
        assertEquals(2, finished.records.size)
        assertEquals(Suit.SPADES, finished.records[0].input.papayooSuit)
        assertEquals(mapOf(PlayerId(1) to 150, PlayerId(3) to 10), finished.records[0].input.bets)

        val copy = content.games.single { it.id == 2L }
        assertEquals(1L, copy.sourceGameId)
        assertEquals(DealerRotation.COUNTERCLOCKWISE, copy.setup.dealerRotation)
        assertTrue(copy.setup.variants.grandSlam && copy.setup.variants.exactScore)
        assertTrue(copy.records.single().inherited)
        assertEquals(Suit.DIAMONDS, copy.draft.papayooSuit)
        assertEquals(mapOf(PlayerId(1) to 30), copy.draft.bets)
    }

    @Test
    fun version2AddsChangesDuringTheGameAndPlayerIcons() {
        val copy = BackupMapper.decode(reference(2)).games.single { it.id == 2L }
        val change = copy.changes.single()
        assertEquals(2, change.beforeRound)
        assertEquals(listOf(3L, 1L, 4L, 2L), change.setup.players.map { it.value })
        assertEquals(mapOf(PlayerId(4) to 100), change.arrivals)
        assertEquals(400 to 500, change.previousTarget to change.target)
        assertEquals(100, copy.progress.totals.getValue(PlayerId(4)))
        assertEquals(PlayerId(2), copy.progress.nextRound.dealer)
        assertEquals(
            listOf("fox", "octopus", "sunflower", "trumpet"),
            BackupMapper.decode(reference(2)).players.map {
                it.icon
            },
        )
        // Fichier d'avant les icônes : pas d'icône (une est tirée à l'import).
        assertTrue(BackupMapper.decode(reference(1)).players.all { it.icon == null })
    }

    @Test
    fun currentFormatMatchesItsReferenceFile() {
        val text = reference(BackupFile.CURRENT_VERSION)
        val exportedAt = Json.parseToJsonElement(text).jsonObject.getValue("exportedAt").jsonPrimitive.long
        val content = BackupMapper.decode(text)
        val exported = BackupMapper.encode(content.players, content.games, exportedAt)
        assertEquals(
            Json.parseToJsonElement(text),
            Json.parseToJsonElement(exported),
            "Le format de sauvegarde a changé : incrémenter BackupFile.CURRENT_VERSION, ajouter le fichier " +
                "de référence de la nouvelle version et savoir relire les précédentes.",
        )
    }
}
