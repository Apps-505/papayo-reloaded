package com.leclaude.papayooreloaded.feature.newgame

import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.VariantChoice
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.testing.FakeGameRepository
import com.leclaude.papayooreloaded.testing.FakePlayerRepository
import com.leclaude.papayooreloaded.testing.MainDispatcherRule
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NewGameViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val camille = Player(PlayerId(1), "Camille")
    private val paul = Player(PlayerId(2), "Paul")
    private val julie = Player(PlayerId(3), "Julie")
    private val remembered = VariantChoice(enabled = false, variants = Variants(grandSlam = true))

    private val players = FakePlayerRepository(listOf(camille, paul, julie))
    private val games = FakeGameRepository(lastChoice = remembered)

    // Créé à la première utilisation, une fois le dispatcher de test installé par la règle.
    private val viewModel by lazy { NewGameViewModel(players, games) }

    private val state get() = viewModel.uiState.value

    @Test
    fun `known players and the last variant choice are loaded`() {
        assertEquals(listOf(camille, paul, julie), state.availablePlayers)
        assertEquals(remembered, state.variantChoice)
        assertEquals(NewGameUiState.DEFAULT_TARGET, state.target)
    }

    @Test
    fun `seating moves a player from the available list to the table`() {
        viewModel.seat(paul.id)
        viewModel.seat(camille.id)
        assertEquals(listOf(paul, camille), state.seated)
        assertEquals(listOf(julie), state.availablePlayers)
        viewModel.unseat(paul.id)
        assertEquals(listOf(camille), state.seated)
    }

    @Test
    fun `seats can be reordered by drag and by accessibility actions`() {
        listOf(camille, paul, julie).forEach { viewModel.seat(it.id) }
        viewModel.moveSeat(julie.id, camille.id)
        assertEquals(listOf(julie, camille, paul), state.seated)
        viewModel.shiftSeat(julie.id, 1)
        assertEquals(listOf(camille, julie, paul), state.seated)
        viewModel.shiftSeat(camille.id, -1)
        assertEquals(listOf(camille, julie, paul), state.seated)
    }

    @Test
    fun `a new player is created and seated, errors keep the dialog open`() {
        viewModel.showNewPlayerDialog(true)
        viewModel.addNewPlayer("PAUL")
        assertEquals(NameError.Taken("PAUL"), state.nameError)
        assertTrue(state.newPlayerDialog)
        viewModel.addNewPlayer("   ")
        assertEquals(NameError.Blank, state.nameError)
        viewModel.addNewPlayer(" Léa ")
        assertEquals("Léa", state.seated.single().name)
        assertFalse(state.newPlayerDialog)
        assertNull(state.nameError)
    }

    @Test
    fun `the game starts only with 3 to 8 players`() {
        viewModel.seat(camille.id)
        viewModel.seat(paul.id)
        assertFalse(state.canStart)
        viewModel.start()
        assertTrue(games.created.isEmpty())
        viewModel.seat(julie.id)
        assertFalse(state.canStart)
        viewModel.setFirstDealer(julie.id)
        assertTrue(state.canStart)
    }

    @Test
    fun `the first dealer must be seated and is cleared when removed`() {
        viewModel.setFirstDealer(paul.id)
        assertNull(state.firstDealer)
        viewModel.seat(paul.id)
        viewModel.setFirstDealer(paul.id)
        assertEquals(paul.id, state.firstDealer)
        viewModel.unseat(paul.id)
        assertNull(state.firstDealer)
    }

    @Test
    fun `starting creates the game with seating, target and variant choice`() {
        listOf(julie, camille, paul).forEach { viewModel.seat(it.id) }
        viewModel.setFirstDealer(camille.id)
        viewModel.setDealerRotation(DealerRotation.COUNTERCLOCKWISE)
        viewModel.setTarget(500)
        viewModel.setVariantsEnabled(true)
        viewModel.setVariants(Variants(exactScore = true))
        viewModel.start()
        val created = games.created.single()
        val (seating, target, choice) = created
        assertEquals(camille.id, created.firstDealer)
        assertEquals(DealerRotation.COUNTERCLOCKWISE, created.dealerRotation)
        assertEquals(listOf(julie.id, camille.id, paul.id), seating)
        assertEquals(500, target)
        assertEquals(VariantChoice(enabled = true, variants = Variants(exactScore = true)), choice)
        assertEquals(1L, state.createdGameId)
        assertFalse(state.canStart)
    }

    @Test
    fun `invalid targets are ignored`() {
        viewModel.setTarget(0)
        viewModel.setTarget(10_000)
        assertEquals(NewGameUiState.DEFAULT_TARGET, state.target)
    }

    @Test
    fun `typed targets are parsed`() {
        assertEquals(420, NewGameUiState.parseTarget(" 420 "))
        assertNull(NewGameUiState.parseTarget("abc"))
        assertNull(NewGameUiState.parseTarget("0"))
        assertNull(NewGameUiState.parseTarget("10000"))
    }
}
