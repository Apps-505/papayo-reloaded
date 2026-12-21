package com.leclaude.papayooreloaded.screenshots

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.ui.icons.PlayerIconPicker
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * Icônes de joueurs : sélecteur (onglets).
 * Pas de capture de la fenêtre « Nouveau joueur » : elle ne devient jamais inactive sous Robolectric.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class PlayerIconsScreenshotTest : ScreenshotTest() {

    @Test
    fun picker() = capture("icons_picker", screen = true) {
        PlayerIconPicker(selected = "fox", onPick = {}, onDismiss = {})
    }

    @Test
    fun pickerObjects() = capture("icons_picker_objects", screen = true) {
        PlayerIconPicker(selected = "trumpet", onPick = {}, onDismiss = {})
    }
}
