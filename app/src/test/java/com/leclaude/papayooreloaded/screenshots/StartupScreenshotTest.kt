package com.leclaude.papayooreloaded.screenshots

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.feature.startup.DatabaseErrorScreen
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Version web : base impossible à ouvrir. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class StartupScreenshotTest : ScreenshotTest() {

    @Test
    @Config(qualifiers = "fr-w411dp-h891dp-xxhdpi")
    fun databaseError() = capture("database_error_fr") { DatabaseErrorScreen(onRetry = {}) }

    @Test
    fun databaseErrorDark() = capture("database_error_dark", darkTheme = true) { DatabaseErrorScreen(onRetry = {}) }
}
