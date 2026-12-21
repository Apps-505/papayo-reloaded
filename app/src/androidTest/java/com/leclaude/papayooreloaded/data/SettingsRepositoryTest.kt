package com.leclaude.papayooreloaded.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.data.db.PapayooDatabase
import com.leclaude.papayooreloaded.data.settings.DefaultSettingsRepository
import com.leclaude.papayooreloaded.data.settings.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
class SettingsRepositoryTest {

    private lateinit var database: PapayooDatabase
    private lateinit var settings: DefaultSettingsRepository

    @Before
    fun setUp() {
        database = inMemoryDatabase()
        settings = DefaultSettingsRepository(database.settingsDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun themeFollowsThePhoneUntilChosen() = runTest {
        assertEquals(ThemeMode.SYSTEM, settings.observeThemeMode().first())
        settings.setThemeMode(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, settings.observeThemeMode().first())
        settings.setThemeMode(ThemeMode.LIGHT)
        assertEquals(ThemeMode.LIGHT, settings.observeThemeMode().first())
    }
}
