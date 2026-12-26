package com.leclaude.papayooreloaded.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Test
import kotlin.test.assertEquals

private const val MIN_CONTRAST = 4.5f

/** Textes de moins de [MIN_CONTRAST] de contraste avec leur fond, dans ce thème. */
private fun ColorScheme.unreadable(): List<String> = listOf(
    Triple("onSurface", onSurface, listOf(surface, surfaceVariant, surfaceContainerHighest)),
    Triple("onSurfaceVariant", onSurfaceVariant, listOf(surface, surfaceVariant, surfaceContainerHighest)),
    Triple("primary", primary, listOf(surface, surfaceContainerHighest)),
    Triple("error", error, listOf(surface, surfaceContainer, surfaceContainerHigh)),
    Triple("onPrimary", onPrimary, listOf(primary)),
    Triple("onPrimaryContainer", onPrimaryContainer, listOf(primaryContainer)),
    Triple("onSecondaryContainer", onSecondaryContainer, listOf(secondaryContainer)),
    Triple("onSecondary", onSecondary, listOf(secondary)),
).flatMap { (name, text, backgrounds) ->
    backgrounds.map { contrast(text, it) }.filter { it < MIN_CONTRAST }.map { "$name: $it" }
}

private fun contrast(a: Color, b: Color): Float {
    val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
    return (light + 0.05f) / (dark + 0.05f)
}

/** Règle de design commune : contraste d'au moins 4,5 entre un texte et son fond. */
class ThemeContrastTest {
    @Test
    fun lightTextsAreReadable() = assertEquals(emptyList(), LightColors.unreadable())

    @Test
    fun darkTextsAreReadable() = assertEquals(emptyList(), DarkColors.unreadable())
}
