package com.leclaude.papayooreloaded.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.leclaude.papayooreloaded.data.db.PapayooDatabase
import com.leclaude.papayooreloaded.data.repository.DefaultGameRepository
import com.leclaude.papayooreloaded.data.repository.DefaultPlayerRepository
import com.leclaude.papayooreloaded.domain.model.BetPenalty
import com.leclaude.papayooreloaded.domain.model.BetVariant
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.EntryDraft
import com.leclaude.papayooreloaded.domain.model.PassRotation
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.model.VariantChoice
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.rules.GameEdit
import com.leclaude.papayooreloaded.domain.rules.GameLifecycle
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class GameRepositoryTest {

    private lateinit var database: PapayooDatabase
    private lateinit var games: DefaultGameRepository
    private lateinit var seating: List<PlayerId>
    private lateinit var players: DefaultPlayerRepository

    private val variants = Variants(
        grandSlam = true,
        bet = BetVariant(BetPenalty.Fixed(points = 20)),
        passRotation = PassRotation.LeftRight(withNoPassRound = true),
    )

    @Before
    fun setUp() = runTest {
        database = inMemoryDatabase()
        val time = FakeTimeSource()
        players = DefaultPlayerRepository(database.playerDao(), time)
        seating = listOf("Camille", "Paul", "Julie").map { players.addPlayer(it).getOrThrow().id }
        games = DefaultGameRepository(database, database.gameDao(), database.lastVariantsDao(), time)
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun round(a: Int, b: Int, c: Int, bets: Map<PlayerId, Int> = emptyMap()) = RoundInput(
        trickPoints = mapOf(seating[0] to a, seating[1] to b, seating[2] to c),
        papayooSuit = Suit.CLUBS,
        bets = bets,
    )

    private suspend fun game(id: Long): SavedGame = assertNotNull(games.observeGame(id).first())

    @Test
    fun createdGameKeepsSeatingTargetAndVariants() = runTest {
        val id = games.createGame(
            seating,
            target = 300,
            variantChoice = VariantChoice(enabled = true, variants = variants),
        )
        val saved = game(id)
        assertEquals(seating, saved.setup.players)
        assertEquals(300, saved.target)
        assertEquals(variants, saved.setup.variants)
        assertFalse(saved.isFinished)
    }

    @Test
    fun disabledVariantsAreRememberedButNotApplied() = runTest {
        val id = games.createGame(seating, 300, VariantChoice(enabled = false, variants = variants))
        assertEquals(Variants.NONE, game(id).setup.variants)
        assertEquals(VariantChoice(enabled = false, variants = variants), games.lastVariantChoice())
    }

    @Test
    fun noChoiceYetGivesTheDefault() = runTest {
        assertEquals(VariantChoice.DEFAULT, games.lastVariantChoice())
    }

    @Test
    fun roundsAreStoredWithBetsAndTheGameEndsAtTheTarget() = runTest {
        val id = games.createGame(seating, 200, VariantChoice(enabled = true, variants = variants))
        games.addRound(id, round(100, 50, 100, bets = mapOf(seating[1] to 50)))
        assertEquals(listOf(100, 0, 100), seating.map { game(id).progress.totals.getValue(it) })
        games.addRound(id, round(100, 50, 100))
        val saved = game(id)
        assertTrue(saved.isFinished)
        assertFalse(saved.finish!!.manual)
        assertEquals(setOf(seating[1]), saved.progress.winners)
        assertFailsWith<IllegalArgumentException> { games.addRound(id, round(100, 50, 100)) }
    }

    @Test
    fun invalidRoundsAreRefused() = runTest {
        val id = games.createGame(seating, 300, VariantChoice.DEFAULT)
        assertFailsWith<IllegalArgumentException> { games.addRound(id, round(100, 100, 40)) }
        assertTrue(game(id).records.isEmpty())
    }

    @Test
    fun correctingOrDeletingARoundRecomputesTheEnd() = runTest {
        val id = games.createGame(seating, 200, VariantChoice.DEFAULT)
        games.addRound(id, round(50, 50, 150))
        games.addRound(id, round(50, 50, 150))
        assertTrue(game(id).isFinished)

        games.replaceRound(id, number = 2, input = round(100, 120, 30))
        val corrected = game(id)
        assertFalse(corrected.isFinished)
        assertEquals(180, corrected.progress.totals.getValue(seating[2]))

        games.deleteLastRound(id)
        assertEquals(1, game(id).records.size)
    }

    @Test
    fun aGameCanBeFinishedEarlyAndResumed() = runTest {
        val id = games.createGame(seating, 300, VariantChoice.DEFAULT)
        games.addRound(id, round(50, 100, 100))
        games.finishGame(id)
        assertTrue(game(id).finish!!.manual)

        games.resumeGame(id)
        assertNull(game(id).finish)
        assertEquals(300, game(id).target)
    }

    @Test
    fun resumingAFinishedGameNeedsAHigherTarget() = runTest {
        val id = games.createGame(seating, 150, VariantChoice.DEFAULT)
        games.addRound(id, round(50, 50, 150))
        assertFailsWith<IllegalArgumentException> { games.resumeGame(id) }
        games.resumeGame(id, newTarget = 400)
        val resumed = game(id)
        assertFalse(resumed.isFinished)
        assertEquals(400, resumed.target)
        assertEquals(150, resumed.records.single().target)
    }

    @Test
    fun dealerSettingsAreStored() = runTest {
        val id = games.createGame(
            seating,
            target = 300,
            variantChoice = VariantChoice.DEFAULT,
            firstDealer = seating[2],
            dealerRotation = DealerRotation.COUNTERCLOCKWISE,
        )
        val setup = game(id).setup
        assertEquals(seating[2], setup.firstDealer)
        assertEquals(DealerRotation.COUNTERCLOCKWISE, setup.dealerRotation)
        assertEquals(seating[1], setup.dealer(2))
    }

    @Test
    fun theRoundDraftIsKeptUntilTheRoundIsAdded() = runTest {
        val id = games.createGame(seating, 300, VariantChoice(enabled = true, variants = variants))
        val draft = RoundDraft(papayooSuit = Suit.HEARTS, bets = mapOf(seating[0] to 50))
        games.saveDraft(id, draft)
        assertEquals(draft, game(id).draft)
        games.saveDraft(id, draft.copy(bets = mapOf(seating[1] to 20)))
        assertEquals(mapOf(seating[1] to 20), game(id).draft.bets)
        games.addRound(id, round(100, 50, 100))
        assertEquals(RoundDraft.EMPTY, game(id).draft)
    }

    @Test
    fun theRoundEntryIsKeptUntilTheRoundIsAdded() = runTest {
        val id = games.createGame(seating, 300, VariantChoice(enabled = true, variants = variants))
        val entry = EntryDraft(
            detailed = true,
            trickPoints = mapOf(seating[0] to 0, seating[1] to 120),
            papayooHolder = seating[1],
            payooOneHolder = seating[0],
            payoos = mapOf(seating[1] to setOf(1, 7, 20), seating[2] to setOf(2)),
            detailPapayooHolder = seating[2],
            detailPlayer = seating[1],
        )
        games.saveEntry(id, entry)
        assertEquals(entry, game(id).entry)
        // Le début de manche s'enregistre à part, sans toucher à la fin.
        games.saveDraft(id, RoundDraft(papayooSuit = Suit.HEARTS))
        assertEquals(entry, game(id).entry)
        // Une copie ne reprend pas la manche en cours.
        assertEquals(EntryDraft.EMPTY, game(games.duplicateGame(id, null)).entry)
        // Changer la cible garde la saisie, changer le donneur l'efface.
        val edit = GameEdit(seating, variants, seating[0], DealerRotation.CLOCKWISE, 400, emptyMap())
        games.editGame(id, edit)
        assertEquals(entry, game(id).entry)
        games.editGame(id, edit.copy(nextDealer = seating[1]))
        assertEquals(EntryDraft.EMPTY, game(id).entry)

        games.saveEntry(id, entry)
        games.addRound(id, round(100, 50, 100))
        assertEquals(EntryDraft.EMPTY, game(id).entry)
    }

    @Test
    fun deletingARoundErasesTheEntryOfAPlayerWhoNoLongerPlays() = runTest {
        val id = games.createGame(seating, 300, VariantChoice(enabled = true, variants = variants))
        games.addRound(id, round(100, 50, 100))
        games.saveEntry(id, EntryDraft(detailed = true, trickPoints = mapOf(seating[0] to 10)))
        games.deleteLastRound(id)
        assertEquals(mapOf(seating[0] to 10), game(id).entry.trickPoints)

        games.addRound(id, round(100, 50, 100))
        val sam = players.addPlayer("Sam").getOrThrow().id
        games.editGame(
            id,
            GameEdit(seating + sam, Variants.NONE, sam, DealerRotation.CLOCKWISE, 300, mapOf(sam to 83)),
        )
        games.saveEntry(id, EntryDraft(detailed = true, trickPoints = mapOf(sam to 10)))
        games.deleteLastRound(id)
        assertEquals(EntryDraft.EMPTY, game(id).entry)
    }

    @Test
    fun editingAGameStoresTheChangeForTheNextRound() = runTest {
        val id = games.createGame(seating, 300, VariantChoice(enabled = true, variants = variants))
        games.addRound(id, round(100, 50, 100))
        val sam = players.addPlayer("Sam").getOrThrow().id
        val newSeating = seating + sam
        games.saveDraft(id, RoundDraft(papayooSuit = Suit.HEARTS, bets = mapOf(seating[0] to 50)))
        games.editGame(
            id,
            GameEdit(newSeating, Variants.NONE, sam, DealerRotation.COUNTERCLOCKWISE, 400, mapOf(sam to 83)),
        )

        val edited = game(id)
        val change = edited.changes.single()
        assertEquals(2, change.beforeRound)
        assertEquals(newSeating, change.setup.players)
        assertEquals(mapOf(sam to 83), change.arrivals)
        assertEquals(300 to 400, change.previousTarget to change.target)
        assertEquals(400, edited.target)
        assertEquals(sam, edited.progress.nextRound.dealer)
        // Joueurs changés pendant une manche commencée : son début est effacé.
        assertEquals(RoundDraft.EMPTY, edited.draft)

        games.addRound(
            id,
            RoundInput(trickPoints = mapOf(seating[0] to 50, seating[1] to 50, seating[2] to 50, sam to 100)),
        )
        assertEquals(83 + 100, game(id).progress.totals.getValue(sam))
        // Sam joue désormais : une manche à trois joueurs est refusée.
        assertFailsWith<IllegalArgumentException> {
            games.addRound(id, round(100, 50, 100))
        }
    }

    @Test
    fun changingOnlyVariantsDuringARoundKeepsItsStart() = runTest {
        val id = games.createGame(seating, 300, VariantChoice(enabled = true, variants = variants))
        val draft = RoundDraft(papayooSuit = Suit.HEARTS, bets = mapOf(seating[0] to 50))
        games.saveDraft(id, draft)
        val edit =
            GameEdit(seating, variants.copy(grandSlam = false), seating[0], DealerRotation.CLOCKWISE, 300, emptyMap())
        games.editGame(id, edit)
        assertEquals(draft, game(id).draft)
        games.editGame(id, edit.copy(variants = Variants.NONE))
        assertEquals(RoundDraft(papayooSuit = Suit.HEARTS), game(id).draft)
        // Retour aux paramètres d'origine : plus aucun changement.
        games.editGame(id, edit.copy(variants = variants))
        assertEquals(emptyList(), game(id).changes)
    }

    @Test
    fun duplicateCopiesEveryRoundAsInherited() = runTest {
        val id = games.createGame(seating, 150, VariantChoice(enabled = true, variants = variants))
        games.addRound(id, round(50, 50, 150))
        val copyId = games.duplicateGame(id, newTarget = 500)

        val copy = game(copyId)
        assertEquals(id, copy.sourceGameId)
        assertEquals(500, copy.target)
        assertEquals(variants, copy.setup.variants)
        assertEquals(listOf(true), copy.records.map { it.inherited })
        assertEquals(game(id).progress.totals, copy.progress.totals)
        assertTrue(game(id).isFinished)
        assertEquals(listOf(copyId, id), games.observeGames().first().map { it.id })
    }

    @Test
    fun deletingAGameGivesBackItsOwnRoundsToItsCopies() = runTest {
        val id = games.createGame(seating, 150, VariantChoice(enabled = true, variants = variants))
        games.addRound(id, round(50, 50, 150))
        val copyId = games.duplicateGame(id, newTarget = 500)
        games.addRound(copyId, round(100, 100, 50))
        val secondCopyId = games.duplicateGame(copyId, newTarget = 600)

        games.deleteGame(id)

        assertEquals(null, games.observeGame(id).first())
        val copy = game(copyId)
        assertEquals(listOf(false, false), copy.records.map { it.inherited })
        assertEquals(null, copy.sourceGameId)
        // La seconde copie garde ses manches héritées : la première copie les compte déjà.
        assertEquals(listOf(true, true), game(secondCopyId).records.map { it.inherited })
        assertEquals(listOf(secondCopyId, copyId), games.observeGames().first().map { it.id })
    }

    @Test
    fun playingOrResumingAGameMakesItTheCurrentOne() = runTest {
        val first = games.createGame(seating, 300, VariantChoice(enabled = false, variants = variants))
        val second = games.createGame(seating, 300, VariantChoice(enabled = false, variants = variants))
        assertEquals(second, GameLifecycle.current(games.observeGames().first())?.id)

        games.addRound(first, round(50, 50, 150))
        assertEquals(first, GameLifecycle.current(games.observeGames().first())?.id)

        games.touchGame(second)
        assertEquals(second, GameLifecycle.current(games.observeGames().first())?.id)
    }
}
