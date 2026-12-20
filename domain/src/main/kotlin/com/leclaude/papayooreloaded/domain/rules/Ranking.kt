package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.model.PlayerId

/** Place d'un joueur au classement ; plusieurs joueurs peuvent partager une place. */
data class RankedPlayer(val player: PlayerId, val total: Int, val place: Int)

/** Classement du plus petit au plus grand score. */
object Ranking {
    /**
     * Les ex æquo partagent la même place et la place suivante est sautée
     * (deux premiers ex æquo, puis un troisième).
     */
    fun of(totals: Map<PlayerId, Int>): List<RankedPlayer> = totals.entries
        .sortedBy { it.value }
        .map { (player, total) ->
            RankedPlayer(player = player, total = total, place = 1 + totals.values.count { it < total })
        }

    /** Le ou les gagnants : le plus petit score. */
    fun winners(totals: Map<PlayerId, Int>): Set<PlayerId> =
        of(totals).filter { it.place == 1 }.map { it.player }.toSet()
}
