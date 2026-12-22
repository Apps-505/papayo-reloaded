package com.leclaude.papayooreloaded.data.backup

import com.leclaude.papayooreloaded.data.settings.BackupSettings
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.rules.FinishState
import com.leclaude.papayooreloaded.testing.SampleGames
import com.leclaude.papayooreloaded.testing.SampleGames.ids
import com.leclaude.papayooreloaded.testing.SampleGames.round
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class BackupMapperTest {

    private val finished = SampleGames.game(
        listOf(round(10, 10, 10, 210, 10, bets = mapOf(0 to 10))),
        target = 200,
        id = 1,
    )
        .copy(createdAt = 1_000, finish = FinishState(1_500, manual = false), lastActivityAt = 1_500)
    private val copy = SampleGames.game(listOf(round(10, 10, 10, 210, 10)), target = 400, id = 2)
        .let {
            it.copy(createdAt = 2_000, sourceGameId = 1, records = it.records.map { r -> r.copy(inherited = true) })
        }
        .copy(draft = RoundDraft(Suit.HEARTS, mapOf(ids[1] to 30)))

    @Test
    fun `export then import gives back the same players and games`() {
        val text = BackupMapper.encode(SampleGames.players, listOf(finished, copy), exportedAt = 3_000)
        val content = BackupMapper.decode(text)
        assertEquals(SampleGames.players, content.players)
        assertEquals(listOf(finished, copy), content.games)
    }

    @Test
    fun `unknown fields are ignored, other files are refused`() {
        val text = BackupMapper.encode(SampleGames.players, listOf(finished), exportedAt = 3_000)
        val withExtra = text.replaceFirst("{", "{\n  \"comment\": \"ajouté à la main\",")
        assertEquals(1, BackupMapper.decode(withExtra).games.size)

        assertEquals(
            BackupError.NOT_A_BACKUP,
            assertFailsWith<BackupException> {
                BackupMapper.decode("pas du JSON")
            }.error,
        )
        val otherApp = text.replace("\"papayoo-reloaded\"", "\"autre\"")
        assertEquals(BackupError.NOT_A_BACKUP, assertFailsWith<BackupException> { BackupMapper.decode(otherApp) }.error)
        val current = BackupFile.CURRENT_VERSION
        val newer = text.replace("\"version\": $current", "\"version\": ${current + 1}")
        assertEquals(BackupError.NEWER_VERSION, assertFailsWith<BackupException> { BackupMapper.decode(newer) }.error)
    }

    @Test
    fun `a file with an invalid round is refused as a whole`() {
        val text = BackupMapper.encode(SampleGames.players, listOf(finished), exportedAt = 3_000)
        val broken = text.replace("\"trickPoints\": 210", "\"trickPoints\": 211")
        assertEquals(
            BackupError.INVALID_CONTENT,
            assertFailsWith<BackupException> {
                BackupMapper.decode(broken)
            }.error,
        )
    }

    @Test
    fun `the reminder waits 30 days and needs something new`() {
        val day = BackupReminder.DAY_MS
        val games = listOf(finished.copy(createdAt = 0, lastActivityAt = 10 * day, finish = null))
        // Jamais exporté : compté depuis la première partie.
        assertNull(BackupReminder.check(29 * day, BackupSettings(), games))
        assertEquals(BackupReminder.Reminder(null), BackupReminder.check(30 * day, BackupSettings(), games))
        // Exporté après la dernière activité : rien de nouveau.
        assertNull(BackupReminder.check(90 * day, BackupSettings(lastExportAt = 20 * day), games))
        // Exporté avant : rappel 30 jours après l'export, sauf s'il est reporté.
        val exported = BackupSettings(lastExportAt = 5 * day)
        assertEquals(BackupReminder.Reminder(35), assertNotNull(BackupReminder.check(40 * day, exported, games)))
        assertNull(BackupReminder.check(40 * day, exported.copy(snoozedUntil = 41 * day), games))
        assertNull(BackupReminder.check(400 * day, BackupSettings(), emptyList()))
        // Sauvegarde automatique active : pas de rappel.
        assertNull(BackupReminder.check(30 * day, BackupSettings(), games, autoBackupActive = true))
    }
}
