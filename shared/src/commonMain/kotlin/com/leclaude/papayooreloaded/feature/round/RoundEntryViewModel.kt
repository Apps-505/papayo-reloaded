package com.leclaude.papayooreloaded.feature.round

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.domain.model.EntryDraft
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.rules.RoundRules
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import com.leclaude.papayooreloaded.feature.game.GameViewModel
import com.leclaude.papayooreloaded.ui.components.digitsOnly
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Saisie de fin de manche.
 *
 * @property roundNumber manche saisie ; [editing] vrai pour corriger une manche déjà enregistrée.
 * @property saved vrai une fois la manche enregistrée : l'écran se ferme.
 */
data class RoundEntryUi(
    val roundNumber: Int,
    val editing: Boolean,
    val seats: List<SeatUi>,
    val variants: Variants,
    val papayooSuit: Suit?,
    val form: RoundEntryForm,
    val evaluation: RoundEntryEvaluation,
    val saving: Boolean = false,
    val saved: Boolean = false,
)

data class RoundEntryUiState(val loading: Boolean = true, val entry: RoundEntryUi? = null)

class RoundEntryViewModel(
    savedStateHandle: SavedStateHandle,
    playerRepository: PlayerRepository,
    private val gameRepository: GameRepository,
) : ViewModel() {

    private val gameId: Long = requireNotNull(savedStateHandle.get<Long>(GameViewModel.GAME_ID)) { "gameId manquant" }

    /** Manche à corriger ; 0 (ou absent) : nouvelle manche. */
    private val editNumber: Int = savedStateHandle.get<Int>(ROUND_NUMBER) ?: 0

    private val form = MutableStateFlow<RoundEntryForm?>(null)
    private val saveState = MutableStateFlow(SaveState())

    /** Enregistrement au fil de la saisie d'une nouvelle manche ; null en correction. */
    private var autoSave: Job? = null
    private var savedDraft: EntryDraft? = null

    val uiState: StateFlow<RoundEntryUiState> =
        combine(gameRepository.observeGame(gameId), playerRepository.observePlayers(), form, saveState) {
                game,
                players,
                currentForm,
                save,
            ->
            if (game == null || currentForm == null) return@combine RoundEntryUiState(loading = game == null)
            val names = players.associate { it.id to it.name }
            val rules = rules(game)
            val seats = rules.players.map { id ->
                SeatUi(id, names[id].orEmpty(), game.progress.allPlayers.indexOf(id))
            }
            val source = sourceRecord(game)
            val suit = source?.input?.papayooSuit ?: game.draft.papayooSuit
            val bets = source?.input?.bets ?: game.draft.bets
            RoundEntryUiState(
                loading = false,
                entry = RoundEntryUi(
                    roundNumber = if (editNumber > 0) editNumber else game.progress.nextRoundNumber,
                    editing = editNumber > 0,
                    seats = seats,
                    variants = rules.variants,
                    papayooSuit = suit,
                    form = currentForm,
                    evaluation = RoundEntryLogic.evaluate(
                        currentForm,
                        rules.players,
                        rules.variants,
                        suit,
                        bets,
                    ),
                    saving = save.saving,
                    saved = save.saved,
                ),
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, RoundEntryUiState())

    init {
        viewModelScope.launch {
            val game = gameRepository.observeGame(gameId).first() ?: return@launch
            val initial = sourceRecord(game)?.let { RoundEntryForm.from(it) } ?: RoundEntryForm.from(game.entry)
            val ready = initial.copy(detailPlayer = initial.detailPlayer ?: rules(game).players.first())
            savedDraft = ready.toDraft()
            form.value = ready
            startAutoSave()
        }
    }

    /**
     * Enregistre la saisie à chaque modification. Une correction n'est pas concernée : la manche enregistrée reste
     * intacte tant qu'elle n'est pas validée.
     */
    private fun startAutoSave() {
        if (editNumber > 0) return
        autoSave = viewModelScope.launch {
            form.filterNotNull().collect { current ->
                val draft = current.toDraft()
                if (draft == savedDraft) return@collect
                // Quitter l'écran juste après une frappe ne doit pas la perdre.
                withContext(NonCancellable) { gameRepository.saveEntry(gameId, draft) }
                savedDraft = draft
            }
        }
    }

    /** Règles de la manche saisie : celles de la manche corrigée, ou celles de la prochaine manche. */
    private fun rules(game: SavedGame): RoundRules =
        if (editNumber > 0) game.progress.rounds[editNumber - 1].rules else game.progress.nextRound

    fun setMode(mode: EntryMode) = updateForm { it.copy(mode = mode) }

    /** Points des plis de [player] (saisie rapide). Chiffres seulement. */
    fun setTotal(player: PlayerId, text: String) =
        updateForm { it.copy(totals = it.totals + (player to digitsOnly(text, MAX_POINT_DIGITS))) }

    /** Désigne qui a ramassé le Papayoo (saisie rapide) ; toucher de nouveau le même joueur l'efface. */
    fun setPapayooHolder(player: PlayerId) =
        updateForm { it.copy(papayooHolder = player.takeUnless { p -> p == it.papayooHolder }) }

    fun setPayooOneHolder(player: PlayerId) =
        updateForm { it.copy(payooOneHolder = player.takeUnless { p -> p == it.payooOneHolder }) }

    /** Corrige le pari de [player] (correction uniquement) ; vide : pas de pari. Chiffres seulement. */
    fun setBet(player: PlayerId, text: String) = updateForm { current ->
        val bets = current.bets ?: return@updateForm current
        current.copy(bets = bets + (player to digitsOnly(text, MAX_POINT_DIGITS)))
    }

    fun selectDetailPlayer(player: PlayerId) = updateForm { it.copy(detailPlayer = player) }

    fun togglePayoo(payoo: Int) = updateForm { current ->
        val player = current.detailPlayer ?: return@updateForm current
        RoundEntryLogic.togglePayoo(current, player, payoo)
    }

    /** Attribue le Papayoo au joueur affiché (saisie détaillée), ou le retire s'il l'a déjà. */
    fun toggleDetailPapayoo() = updateForm { current ->
        val player = current.detailPlayer ?: return@updateForm current
        current.copy(detailPapayooHolder = player.takeUnless { it == current.detailPapayooHolder })
    }

    fun save() {
        val entry = uiState.value.entry
        val input = entry?.evaluation?.input?.takeIf { entry.evaluation.score != null }
        if (input == null || saveState.value.saving || saveState.value.saved) return
        saveState.value = SaveState(saving = true)
        viewModelScope.launch {
            // Une saisie enregistrée après la validation reviendrait dans la manche suivante.
            autoSave?.cancelAndJoin()
            val result = runCatching {
                if (editNumber > 0) {
                    gameRepository.replaceRound(gameId, editNumber, input)
                } else {
                    gameRepository.addRound(gameId, input)
                }
            }
            saveState.value = SaveState(saving = false, saved = result.isSuccess)
            if (result.isFailure) startAutoSave()
        }
    }

    private fun updateForm(change: (RoundEntryForm) -> RoundEntryForm) = form.update { current -> current?.let(change) }

    private fun sourceRecord(game: SavedGame) = if (editNumber > 0) game.records.getOrNull(editNumber - 1) else null

    private data class SaveState(val saving: Boolean = false, val saved: Boolean = false)

    companion object {
        /** Nom de l'argument de navigation : manche à corriger (0 : nouvelle manche). */
        const val ROUND_NUMBER = "roundNumber"
    }
}
