package com.leclaude.papayooreloaded.feature.game

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/** La fin de partie se déclenche en bas de l'écran, le gagnant s'affiche en haut. */
@Composable
internal fun ShowWinnerOnFinish(finished: Boolean, listState: LazyListState) {
    // Enregistré : au retour d'un autre écran, la position dans une partie déjà terminée est gardée.
    var wasFinished by rememberSaveable { mutableStateOf(finished) }
    LaunchedEffect(finished) {
        if (finished && !wasFinished) listState.scrollToItem(0)
        wasFinished = finished
    }
}
