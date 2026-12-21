package com.leclaude.papayooreloaded.feature.editgame

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.repository.PlayerNameError
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import com.leclaude.papayooreloaded.feature.game.GameViewModel
import com.leclaude.papayooreloaded.feature.newgame.NameError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Écran « Modifier la partie » : la saisie reste locale jusqu'à l'enregistrement. */
class EditGameViewModel(
    savedStateHandle: SavedStateHandle,
    private val playerRepository: PlayerRepository,
    private val gameRepository: GameRepository,
) : ViewModel() {

    private val gameId: Long = requireNotNull(savedStateHandle.get<Long>(GameViewModel.GAME_ID)) { "gameId manquant" }

    private val form = MutableStateFlow<EditGameForm?>(null)
    private val screen = MutableStateFlow(EditGameUiState(loading = false))
    private var game: SavedGame? = null

    val uiState: StateFlow<EditGameUiState> =
        combine(gameRepository.observeGame(gameId), playerRepository.observePlayers(), form, screen) {
                current,
                known,
                currentForm,
                local,
            ->
            game = current
            if (current == null || currentForm == null) return@combine EditGameUiState(loading = true)
            local.copy(loading = false, edit = EditGameLogic.map(currentForm, current, known))
        }.stateIn(viewModelScope, SharingStarted.Eagerly, EditGameUiState())

    init {
        viewModelScope.launch {
            val current = gameRepository.observeGame(gameId).first() ?: return@launch
            form.value = EditGameLogic.initialForm(current)
        }
    }

    fun seat(playerId: PlayerId) = updateForm { it.copy(seated = it.seated + playerId) }

    /** Retire un joueur ; s'il devait distribuer, le donneur est à choisir de nouveau. */
    fun unseat(playerId: PlayerId) = updateForm {
        it.copy(seated = it.seated - playerId, dealer = it.dealer.takeIf { dealer -> dealer != playerId })
    }

    /** Déplace [playerId] d'une place ([offset] = −1 vers le haut, +1 vers le bas). */
    fun shiftSeat(playerId: PlayerId, offset: Int) = updateForm { current ->
        val index = current.seated.indexOf(playerId)
        val target = index + offset
        if (index < 0 || target !in current.seated.indices) return@updateForm current
        current.copy(seated = current.seated.toMutableList().apply { add(target, removeAt(index)) })
    }

    fun moveSeat(playerId: PlayerId, targetId: PlayerId) = updateForm { current ->
        val from = current.seated.indexOf(playerId)
        val to = current.seated.indexOf(targetId)
        if (from < 0 || to < 0) return@updateForm current
        current.copy(seated = current.seated.toMutableList().apply { add(to, removeAt(from)) })
    }

    fun setArrival(playerId: PlayerId, text: String) = updateForm {
        it.copy(arrivals = it.arrivals + (playerId to text.filter(Char::isDigit).take(MAX_SCORE_DIGITS)))
    }

    fun setDealer(playerId: PlayerId) = updateForm { it.copy(dealer = playerId) }

    fun setRotation(rotation: DealerRotation) = updateForm { it.copy(rotation = rotation) }

    fun setTarget(text: String) = updateForm { it.copy(target = text.filter(Char::isDigit).take(MAX_SCORE_DIGITS)) }

    fun setVariantsEnabled(enabled: Boolean) = updateForm {
        it.copy(variantChoice = it.variantChoice.copy(enabled = enabled))
    }

    fun setVariants(variants: Variants) = updateForm {
        it.copy(variantChoice = it.variantChoice.copy(variants = variants))
    }

    fun showNewPlayerDialog(show: Boolean) = screen.update { it.copy(newPlayerDialog = show, nameError = null) }

    /** Crée le joueur et le fait arriver dans la partie ; en cas d'erreur, la fenêtre reste ouverte. */
    fun addNewPlayer(name: String, icon: String? = null) {
        viewModelScope.launch {
            playerRepository.addPlayer(name, icon)
                .onSuccess { player ->
                    seat(player.id)
                    screen.update { it.copy(newPlayerDialog = false, nameError = null) }
                }
                .onFailure { error ->
                    val nameError = when (error) {
                        is PlayerNameError.AlreadyUsed -> NameError.Taken(error.name)
                        else -> NameError.Blank
                    }
                    screen.update { it.copy(nameError = nameError) }
                }
        }
    }

    /** Enregistre la modification ; l'écran se ferme ensuite. */
    fun save() {
        val current = game ?: return
        val edit = form.value?.let { EditGameLogic.toEdit(it, current) } ?: return
        screen.update { it.copy(saving = true) }
        viewModelScope.launch {
            val ok = runCatching { gameRepository.editGame(gameId, edit) }.isSuccess
            screen.update { it.copy(saving = false, saved = ok) }
        }
    }

    private fun updateForm(change: (EditGameForm) -> EditGameForm) = form.update { it?.let(change) }

    private companion object {
        const val MAX_SCORE_DIGITS = 4
    }
}
