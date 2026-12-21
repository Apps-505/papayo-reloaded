package com.leclaude.papayooreloaded.feature.game

import kotlin.math.ceil

/**
 * Échelle verticale du graphe de progression (voir docs/REGLES.md, « Graphe de progression »).
 *
 * Par défaut, le haut du cadre est le plus haut score atteint dans la partie, avec une marge de 10 % ;
 * le zoom arrière montre la cible. Quand le plus haut score atteint 80 % de la cible (ou n'est pas positif),
 * la vue montre directement la cible et le bouton de zoom est masqué.
 */
object ChartScale {
    private const val HEADROOM = 1.1
    private const val CLOSE_TO_TARGET = 0.8

    /** Plus haut point de toutes les courbes (joueurs partis compris). */
    fun highest(series: List<ScoreSeries>): Int = series.flatMap { it.points.filterNotNull() }.maxOrNull() ?: 0

    /** Vrai si les deux vues diffèrent assez pour proposer le bouton de zoom. */
    fun zoomAvailable(highest: Int, target: Int): Boolean = highest > 0 && highest < target * CLOSE_TO_TARGET

    /** La cible est dans le cadre : vue demandée, ou seule vue possible. */
    fun showsTarget(highest: Int, target: Int, wantsTarget: Boolean): Boolean =
        wantsTarget || !zoomAvailable(highest, target)

    /** Haut du cadre. */
    fun top(highest: Int, target: Int, wantsTarget: Boolean): Int = if (showsTarget(highest, target, wantsTarget)) {
        maxOf(target, highest)
    } else {
        ceil(highest * HEADROOM).toInt()
    }
}
