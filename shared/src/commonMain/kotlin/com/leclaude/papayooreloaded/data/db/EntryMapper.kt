package com.leclaude.papayooreloaded.data.db

import com.leclaude.papayooreloaded.domain.model.EntryDraft
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.rules.PapayooDeck

/** Conversion entre les lignes `draft_scores` et la saisie de fin de manche pas encore validée. */
object EntryMapper {

    fun toDomain(detailed: Boolean, scores: List<DraftScoreEntity>): EntryDraft {
        fun holder(has: (DraftScoreEntity) -> Boolean) = scores.firstOrNull(has)?.let { PlayerId(it.playerId) }
        return EntryDraft(
            detailed = detailed,
            trickPoints = scores.mapNotNull { score -> score.trickPoints?.let { PlayerId(score.playerId) to it } }
                .toMap(),
            papayooHolder = holder { it.hasPapayoo },
            payooOneHolder = holder { it.hasPayooOne },
            payoos = scores.filter { it.payoos != 0 }.associate { PlayerId(it.playerId) to toPayoos(it.payoos) },
            detailPapayooHolder = holder { it.hasDetailPapayoo },
            detailPlayer = holder { it.isDetailPlayer },
        )
    }

    private fun toPayoos(bits: Int): Set<Int> =
        (PapayooDeck.PAYOO_MIN..PapayooDeck.PAYOO_MAX).filterTo(mutableSetOf()) { bits and (1 shl it) != 0 }

    fun toEntities(gameId: Long, entry: EntryDraft): List<DraftScoreEntity> = entry.players.map { player ->
        DraftScoreEntity(
            gameId = gameId,
            playerId = player.value,
            trickPoints = entry.trickPoints[player],
            hasPapayoo = player == entry.papayooHolder,
            hasPayooOne = player == entry.payooOneHolder,
            payoos = entry.payoos[player].orEmpty().fold(0) { bits, payoo -> bits or (1 shl payoo) },
            hasDetailPapayoo = player == entry.detailPapayooHolder,
            isDetailPlayer = player == entry.detailPlayer,
        )
    }
}
