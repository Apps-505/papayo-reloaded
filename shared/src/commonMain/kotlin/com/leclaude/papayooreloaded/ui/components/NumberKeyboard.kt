package com.leclaude.papayooreloaded.ui.components

import androidx.compose.foundation.text.KeyboardOptions

/** Clavier numérique du téléphone, pour toutes les cases où l'on tape un nombre. */
expect val numberKeyboard: KeyboardOptions

/** Garde les chiffres seulement : le clavier numérique propose aussi la virgule ou le signe moins. */
fun digitsOnly(text: String, maxLength: Int): String = text.filter(Char::isDigit).take(maxLength)
