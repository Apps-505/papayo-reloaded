package com.leclaude.papayooreloaded.data

import androidx.room3.Room
import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.leclaude.papayooreloaded.data.db.GameMapper
import com.leclaude.papayooreloaded.data.db.PapayooDatabase
import com.leclaude.papayooreloaded.data.settings.BackupSettings
import com.leclaude.papayooreloaded.data.settings.DefaultSettingsRepository
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.EntryDraft
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.Suit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/** Migrations du schéma, vérifiées à partir des schémas exportés dans `app/schemas/`. */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val file = instrumentation.targetContext.getDatabasePath(TEST_DB)

    /** Chaque test part d'un fichier absent : le helper refuse de créer une base qui existe déjà. */
    @Before
    fun deleteDatabase() {
        instrumentation.targetContext.deleteDatabase(TEST_DB)
    }

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = instrumentation,
        file = file,
        driver = AndroidSQLiteDriver(),
        databaseClass = PapayooDatabase::class,
    )

    @Test
    fun migrate1To2KeepsGamesAndDefaultsTheDealer() = runTest {
        helper.createDatabase(1).apply {
            execSQL(
                "INSERT INTO players (id, name, created_at) VALUES (1, 'Camille', 0), (2, 'Paul', 0), (3, 'Julie', 0)",
            )
            execSQL(
                "INSERT INTO games (id, created_at, target, finished_at, finished_manually, source_game_id, " +
                    "variant_grand_slam, variant_payoo_one_bonus, variant_bet_penalty, variant_bet_penalty_points, " +
                    "variant_pass_rotation, variant_pass_no_pass_round, variant_exact_score) " +
                    "VALUES (7, 0, 300, NULL, 0, NULL, 1, 0, NULL, NULL, NULL, 0, 0)",
            )
            execSQL("INSERT INTO game_players (game_id, seat, player_id) VALUES (7, 0, 2), (7, 1, 1), (7, 2, 3)")
            close()
        }

        helper.runMigrationsAndValidate(2).close()

        val database = Room.databaseBuilder<PapayooDatabase>(instrumentation.targetContext, file.absolutePath)
            .setDriver(AndroidSQLiteDriver())
            .build()
        val game = GameMapper.toDomain(assertNotNull(database.gameDao().get(7)))
        assertEquals(PlayerId(2), game.setup.firstDealer)
        assertEquals(DealerRotation.CLOCKWISE, game.setup.dealerRotation)
        assertEquals(RoundDraft.EMPTY, game.draft)
        assertEquals(true, game.setup.variants.grandSlam)
        database.close()
    }

    @Test
    fun migrate2To3KeepsGamesAndSettings() = runTest {
        helper.createDatabase(2).apply {
            execSQL(
                "INSERT INTO players (id, name, created_at) VALUES (1, 'Camille', 0), (2, 'Paul', 0), (3, 'Julie', 0)",
            )
            execSQL(
                "INSERT INTO games (id, created_at, target, finished_at, finished_manually, source_game_id, " +
                    "variant_grand_slam, variant_payoo_one_bonus, variant_bet_penalty, variant_bet_penalty_points, " +
                    "variant_pass_rotation, variant_pass_no_pass_round, variant_exact_score) " +
                    "VALUES (7, 1000, 300, NULL, 0, NULL, 0, 0, NULL, NULL, NULL, 0, 0)",
            )
            execSQL("INSERT INTO game_players (game_id, seat, player_id) VALUES (7, 0, 2), (7, 1, 1), (7, 2, 3)")
            execSQL("INSERT INTO app_settings (id, theme_mode) VALUES (0, 'DARK')")
            close()
        }

        helper.runMigrationsAndValidate(3).close()

        val database = Room.databaseBuilder<PapayooDatabase>(instrumentation.targetContext, file.absolutePath)
            .setDriver(AndroidSQLiteDriver())
            .build()
        val game = GameMapper.toDomain(assertNotNull(database.gameDao().get(7)))
        // Activité inconnue avant la version 3 : la date de création en tient lieu.
        assertEquals(1000L, game.lastActivityAt)
        val settings = assertNotNull(database.settingsDao().get())
        assertEquals("DARK", settings.themeMode)
        assertEquals(null, settings.lastExportAt)
        database.close()
    }

    @Test
    fun migrate3To4KeepsGamesWithoutChanges() = runTest {
        helper.createDatabase(3).apply {
            execSQL(
                "INSERT INTO players (id, name, created_at) VALUES (1, 'Camille', 0), (2, 'Paul', 0), (3, 'Julie', 0)",
            )
            execSQL(
                "INSERT INTO games (id, created_at, target, finished_at, finished_manually, source_game_id, " +
                    "variant_grand_slam, variant_payoo_one_bonus, variant_bet_penalty, variant_bet_penalty_points, " +
                    "variant_pass_rotation, variant_pass_no_pass_round, variant_exact_score, last_activity_at) " +
                    "VALUES (7, 1000, 300, NULL, 0, NULL, 0, 0, NULL, NULL, NULL, 0, 0, 2000)",
            )
            execSQL("INSERT INTO game_players (game_id, seat, player_id) VALUES (7, 0, 2), (7, 1, 1), (7, 2, 3)")
            close()
        }

        helper.runMigrationsAndValidate(4).close()

        val database = Room.databaseBuilder<PapayooDatabase>(instrumentation.targetContext, file.absolutePath)
            .setDriver(AndroidSQLiteDriver())
            .build()
        val game = GameMapper.toDomain(assertNotNull(database.gameDao().get(7)))
        assertEquals(emptyList(), game.changes)
        assertEquals(300, game.target)
        database.close()
    }

    @Test
    fun migrate4To5AddsTheIconColumn() = runTest {
        helper.createDatabase(4).apply {
            execSQL("INSERT INTO players (id, name, created_at) VALUES (1, 'Camille', 0)")
            close()
        }

        helper.runMigrationsAndValidate(5).close()

        val database = Room.databaseBuilder<PapayooDatabase>(instrumentation.targetContext, file.absolutePath)
            .setDriver(AndroidSQLiteDriver())
            .build()
        val player = assertNotNull(database.playerDao().findByName("Camille"))
        assertEquals(null, player.icon)
        database.close()
    }

    @Test
    fun migrate5To6KeepsSettingsAndDefaultsTheBackupOptions() = runTest {
        helper.createDatabase(5).apply {
            execSQL("INSERT INTO app_settings (id, theme_mode, last_export_at) VALUES (0, 'DARK', 100)")
            close()
        }

        helper.runMigrationsAndValidate(6).close()

        val database = Room.databaseBuilder<PapayooDatabase>(instrumentation.targetContext, file.absolutePath)
            .setDriver(AndroidSQLiteDriver())
            .build()
        val settings = DefaultSettingsRepository(database, database.settingsDao())
        assertEquals(
            BackupSettings(lastExportAt = 100, snoozedUntil = null),
            settings.observeBackup().first(),
        )
        database.close()
    }

    @Test
    fun migrate6To7KeepsTheStartedRoundWithoutAnEntry() = runTest {
        helper.createDatabase(6).apply {
            execSQL(
                "INSERT INTO players (id, name, created_at) VALUES (1, 'Camille', 0), (2, 'Paul', 0), (3, 'Julie', 0)",
            )
            execSQL(
                "INSERT INTO games (id, created_at, target, finished_at, finished_manually, source_game_id, " +
                    "variant_grand_slam, variant_payoo_one_bonus, variant_bet_penalty, variant_bet_penalty_points, " +
                    "variant_pass_rotation, variant_pass_no_pass_round, variant_exact_score, draft_papayoo_suit) " +
                    "VALUES (7, 1000, 300, NULL, 0, NULL, 0, 0, NULL, NULL, NULL, 0, 0, 'HEARTS')",
            )
            execSQL("INSERT INTO game_players (game_id, seat, player_id) VALUES (7, 0, 2), (7, 1, 1), (7, 2, 3)")
            execSQL("INSERT INTO draft_bets (game_id, player_id, bet) VALUES (7, 1, 30)")
            close()
        }

        helper.runMigrationsAndValidate(7).close()

        val database = Room.databaseBuilder<PapayooDatabase>(instrumentation.targetContext, file.absolutePath)
            .setDriver(AndroidSQLiteDriver())
            .build()
        val game = GameMapper.toDomain(assertNotNull(database.gameDao().get(7)))
        assertEquals(RoundDraft(Suit.HEARTS, mapOf(PlayerId(1) to 30)), game.draft)
        assertEquals(EntryDraft.EMPTY, game.entry)
        database.close()
    }

    private companion object {
        const val TEST_DB = "migration-test"
    }
}
