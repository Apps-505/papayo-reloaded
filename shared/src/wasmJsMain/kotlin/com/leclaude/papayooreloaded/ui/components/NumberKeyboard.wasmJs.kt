package com.leclaude.papayooreloaded.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

/**
 * Compose 1.13 traduit `Number` en `inputmode="number"`, valeur inconnue des navigateurs : ils affichent le clavier
 * complet. `Decimal` donne `inputmode="decimal"`, le clavier numérique.
 */
actual val numberKeyboard: KeyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
