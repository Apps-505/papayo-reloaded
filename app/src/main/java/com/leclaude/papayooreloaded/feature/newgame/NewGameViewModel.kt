package com.leclaude.papayooreloaded.feature.newgame

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leclaude.papayooreloaded.data.repository.GameRepository
import com.leclaude.papayooreloaded.data.repository.PlayerNameError
import com.leclaude.papayooreloaded.data.repository.PlayerRepository
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.Variants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewGameViewModel @Inject constructor(
    private val playerRepository: PlayerRepository,
    private val gameRepository: GameRepository,
) : ViewModel() {

    private val state = MutableStateFlow(NewGameUiState())
    val uiState: StateFlow<NewGameUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            val choice = gameRepository.lastVariantChoice()
            state.update { it.copy(variantChoice = choice) }
        }
        viewModelScope.launch {
            playerRepository.observePlayers().collect { players -> state.update { it.copy(knownPlayers = players) } }
        }
    }

    fun seat(playerId: PlayerId) = state.update { current ->
        val player = current.availablePlayers.firstOrNull { it.id == playerId } ?: return@update current
        current.copy(seated = current.seated + player)
    }

    fun unseat(playerId: PlayerId) = state.update { current ->
        current.copy(
            seated = current.seated.filterNot { it.id == playerId },
            firstDealer = current.firstDealer.takeUnless { it == playerId },
        )
    }

    /** Choisit le joueur qui distribue la première manche (parmi les joueurs placés). */
    fun setFirstDealer(playerId: PlayerId) = state.update { current ->
        if (current.seated.any { it.id == playerId }) current.copy(firstDealer = playerId) else current
    }

    fun setDealerRotation(rotation: DealerRotation) = state.update { it.copy(dealerRotation = rotation) }

    /** Déplace [playerId] à la place occupée par [targetId] (glisser-déposer). */
    fun moveSeat(playerId: PlayerId, targetId: PlayerId) = state.update { current ->
        val from = current.seated.indexOfFirst { it.id == playerId }
        val to = current.seated.indexOfFirst { it.id == targetId }
        if (from < 0 || to < 0) return@update current
        val reordered = current.seated.toMutableList().apply { add(to, removeAt(from)) }
        current.copy(seated = reordered)
    }

    /** Déplace [playerId] d'une place ([offset] = −1 vers le haut, +1 vers le bas). */
    fun shiftSeat(playerId: PlayerId, offset: Int) {
        val seated = state.value.seated
        val index = seated.indexOfFirst { it.id == playerId }
        val target = seated.getOrNull(index + offset) ?: return
        moveSeat(playerId, target.id)
    }

    /** Ouvre ou ferme la fenêtre « Nouveau joueur ». */
    fun showNewPlayerDialog(show: Boolean) = state.update { it.copy(newPlayerDialog = show, nameError = null) }

    /** Crée le joueur et le place à la table ; en cas d'erreur, la fenêtre reste ouverte avec le message. */
    fun addNewPlayer(name: String) {
        viewModelScope.launch {
            playerRepository.addPlayer(name)
                .onSuccess { player ->
                    state.update {
                        it.copy(
                            seated = it.seated + player,
                            knownPlayers = (it.knownPlayers + player).distinctBy { known -> known.id },
                            newPlayerDialog = false,
                            nameError = null,
                        )
                    }
                }
                .onFailure { error ->
                    val nameError = when (error) {
                        is PlayerNameError.AlreadyUsed -> NameError.Taken(error.name)
                        else -> NameError.Blank
                    }
                    state.update { it.copy(nameError = nameError) }
                }
        }
    }

    fun setTarget(target: Int) = state.update { current ->
        if (target in 1..NewGameUiState.MAX_TARGET) current.copy(target = target) else current
    }

    fun setVariantsEnabled(enabled: Boolean) = state.update {
        it.copy(variantChoice = it.variantChoice.copy(enabled = enabled))
    }

    fun setVariants(variants: Variants) = state.update {
        it.copy(variantChoice = it.variantChoice.copy(variants = variants))
    }

    fun start() {
        val current = state.value
        val firstDealer = current.firstDealer
        if (!current.canStart || firstDealer == null) return
        state.update { it.copy(creating = true) }
        viewModelScope.launch {
            val gameId = runCatching {
                gameRepository.createGame(
                    seating = current.seated.map { it.id },
                    target = current.target,
                    variantChoice = current.variantChoice,
                    firstDealer = firstDealer,
                    dealerRotation = current.dealerRotation,
                )
            }.getOrNull()
            state.update { it.copy(creating = false, createdGameId = gameId) }
        }
    }
}
