package com.leclaude.papayooreloaded.feature.round

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.rules.PapayooDeck
import com.leclaude.papayooreloaded.feature.game.GameViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

/** Début de manche : chaque changement est enregistré aussitôt (saisie du début de manche). */
@HiltViewModel
class RoundStartViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    playerRepository: PlayerRepository,
    private val gameRepository: GameRepository,
) : ViewModel() {

    private val gameId: Long = requireNotNull(savedStateHandle.get<Long>(GameViewModel.GAME_ID)) { "gameId manquant" }

    /** Tirage du dé virtuel ; remplaçable dans les tests. */
    var random: Random = Random.Default

    val uiState: StateFlow<RoundStartUiState> =
        combine(gameRepository.observeGame(gameId), playerRepository.observePlayers()) { game, players ->
            RoundStartUiState(loading = false, round = game?.let { RoundStartUiMapper.map(it, players) })
        }.stateIn(viewModelScope, SharingStarted.Eagerly, RoundStartUiState())

    /** Choisit la couleur du Papayoo ; toucher de nouveau la couleur choisie l'efface. */
    fun selectSuit(suit: Suit) = updateDraft { draft ->
        draft.copy(papayooSuit = if (draft.papayooSuit == suit) null else suit)
    }

    fun rollDie() = updateDraft { it.copy(papayooSuit = Suit.entries.random(random)) }

    /** Annonce de [player] ; null retire son pari. Une annonce hors de 0 à 250 est ignorée. */
    fun setBet(player: PlayerId, bet: Int?) = updateDraft { draft ->
        when {
            bet == null -> draft.copy(bets = draft.bets - player)
            bet in 0..PapayooDeck.ROUND_TOTAL -> draft.copy(bets = draft.bets + (player to bet))
            else -> draft
        }
    }

    private fun updateDraft(change: (RoundDraft) -> RoundDraft) {
        val round = uiState.value.round ?: return
        val updated = change(RoundDraft(papayooSuit = round.papayooSuit, bets = round.bets))
        viewModelScope.launch { gameRepository.saveDraft(gameId, updated) }
    }
}
