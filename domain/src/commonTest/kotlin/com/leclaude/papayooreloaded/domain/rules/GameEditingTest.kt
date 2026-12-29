package com.leclaude.papayooreloaded.domain.rules

import com.leclaude.papayooreloaded.domain.fixtures.CAMILLE
import com.leclaude.papayooreloaded.domain.fixtures.FIVE_PLAYERS
import com.leclaude.papayooreloaded.domain.fixtures.FOUR_PLAYERS
import com.leclaude.papayooreloaded.domain.fixtures.JULIE
import com.leclaude.papayooreloaded.domain.fixtures.LEA
import com.leclaude.papayooreloaded.domain.fixtures.PAUL
import com.leclaude.papayooreloaded.domain.fixtures.SAM
import com.leclaude.papayooreloaded.domain.fixtures.round5
import com.leclaude.papayooreloaded.domain.model.BetPenalty
import com.leclaude.papayooreloaded.domain.model.BetVariant
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.EntryDraft
import com.leclaude.papayooreloaded.domain.model.PassRotation
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.stats.GameForStats
import com.leclaude.papayooreloaded.domain.stats.PlayerStats
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameEditingTest {

    private val bets = Variants(bet = BetVariant(BetPenalty.Fixed()))
    private val setup = GameSetup(FIVE_PLAYERS, Variants.NONE, firstDealer = CAMILLE)

    /** Deux manches à 5 joueurs : Camille 30, Paul 60, Julie 90, Sam 120, Léa 200. */
    private val game = SavedGame(
        id = 1,
        createdAt = 0,
        setup = setup,
        records = listOf(
            RoundRecord(round5(10, 30, 40, 60, 110), target = 350),
            RoundRecord(round5(20, 30, 50, 60, 90), target = 350),
        ),
        target = 350,
        finish = null,
    )

    private fun edit(
        players: List<PlayerId> = FIVE_PLAYERS,
        variants: Variants = Variants.NONE,
        dealer: PlayerId = JULIE,
        rotation: DealerRotation = DealerRotation.CLOCKWISE,
        target: Int = 350,
        arrivals: Map<PlayerId, Int> = emptyMap(),
    ) = GameEdit(players, variants, dealer, rotation, target, arrivals)

    /** Ce que fait le dépôt : remplace le changement prévu pour la prochaine manche et enregistre la cible. */
    private fun SavedGame.edited(edit: GameEdit) = copy(
        changes = changes.filter { it.beforeRound != records.size + 1 } + listOfNotNull(GameEditing.change(edit, this)),
        target = edit.target,
    )

    private fun round4(vararg points: Int, players: List<PlayerId> = FOUR_PLAYERS) =
        RoundInput(trickPoints = players.zip(points.toList()).toMap())

    @Test
    fun nothing_changed_records_no_change() {
        assertNull(GameEditing.change(edit(), game))
    }

    @Test
    fun new_variants_apply_from_the_next_round_and_past_rounds_keep_their_rules() {
        val edited = game.edited(edit(variants = bets))
        val next = RoundRecord(round5(10, 20, 30, 40, 150, bets = mapOf(CAMILLE to 10)), target = 350)
        val progress = edited.copy(records = edited.records + next).progress
        assertEquals(Variants.NONE, progress.rounds[1].rules.variants)
        assertEquals(bets, progress.rounds[2].rules.variants)
        // Pari réussi : la manche de Camille vaut 10 − 10 = 0.
        assertEquals(30, progress.totals.getValue(CAMILLE))
        // Correction d'une ancienne manche : ses règles (sans paris) refusent toujours un pari.
        assertEquals(listOf(RoundError.BetsNotAllowed), RoundScorer.validate(next.input, FIVE_PLAYERS, Variants.NONE))
    }

    @Test
    fun an_arriving_player_starts_with_the_given_score_proposed_as_the_rounded_average() {
        assertEquals(100, GameEditing.defaultArrivalScore(game.progress))
        val players = FIVE_PLAYERS + PlayerId(6)
        val edited = game.edited(edit(players = players, arrivals = mapOf(PlayerId(6) to 100)))
        assertEquals(100, edited.progress.totals.getValue(PlayerId(6)))
        assertEquals(players, edited.progress.nextRound.players)
        assertEquals(players, edited.progress.allPlayers)
        // Score d'arrivée obligatoire pour un nouveau joueur, interdit pour un joueur déjà présent.
        assertEquals(listOf(EditError.Arrivals), GameEditing.validate(edit(players = players), game))
        assertEquals(listOf(EditError.Arrivals), GameEditing.validate(edit(arrivals = mapOf(CAMILLE to 0)), game))
    }

    @Test
    fun a_player_who_leaves_keeps_his_rounds_but_leaves_the_ranking() {
        val edited = game.edited(edit(players = FOUR_PLAYERS))
        val progress = edited.copy(records = edited.records + RoundRecord(round4(50, 50, 50, 100), 350)).progress
        assertEquals(FOUR_PLAYERS.toSet(), progress.totals.keys)
        assertEquals(mapOf(LEA to 200), progress.departed)
        assertEquals(FIVE_PLAYERS, progress.allPlayers)
        assertEquals(4, progress.ranking.size)
        assertEquals(FOUR_PLAYERS, progress.rounds[2].rules.players)

        val stats = PlayerStats.of(LEA, listOf(GameForStats(progress, finished = true)))
        assertEquals(2, stats.roundScores?.count)
        assertEquals(1, stats.gamesPlayed)
        assertEquals(0, stats.gamesFinished)
    }

    @Test
    fun a_player_who_comes_back_gets_a_new_arrival_score() {
        val left = game.edited(edit(players = FOUR_PLAYERS))
        val played = left.copy(records = left.records + RoundRecord(round4(50, 50, 50, 100), 350))
        assertEquals(listOf(EditError.Arrivals), GameEditing.validate(edit(dealer = SAM), played))
        val back = played.edited(edit(dealer = SAM, arrivals = mapOf(LEA to 120)))
        assertEquals(120, back.progress.totals.getValue(LEA))
        assertTrue(back.progress.departed.isEmpty())
    }

    @Test
    fun the_chosen_dealer_deals_the_next_round_then_rotation_goes_on() {
        assertEquals(JULIE, game.progress.nextRound.dealer)
        val edited = game.edited(edit(dealer = LEA, rotation = DealerRotation.COUNTERCLOCKWISE))
        assertEquals(LEA, edited.progress.nextRound.dealer)
        val after = edited.copy(records = edited.records + RoundRecord(round5(50, 50, 50, 50, 50), 350)).progress
        assertEquals(SAM, after.nextRound.dealer)
        // Les donneurs des manches jouées ne changent pas.
        assertEquals(listOf(CAMILLE, PAUL, LEA), after.rounds.map { it.rules.dealer })
    }

    @Test
    fun changing_only_the_target_keeps_dealers_and_the_pass_cycle() {
        val progressive = game.copy(setup = setup.copy(variants = Variants(passRotation = PassRotation.Progressive)))
        val edited = progressive.edited(
            edit(variants = Variants(passRotation = PassRotation.Progressive), target = 500),
        )
        assertEquals(progressive.progress.nextRound, edited.progress.nextRound)
        assertEquals(500, edited.target)
        val change = edited.changes.single()
        assertEquals(350, change.previousTarget)
        assertEquals(500, change.target)
    }

    @Test
    fun the_pass_cycle_restarts_when_the_rotation_or_the_number_of_players_changes() {
        assertEquals(3, game.progress.nextRound.passRound)
        val rotation = game.edited(edit(variants = Variants(passRotation = PassRotation.Progressive)))
        assertEquals(1, rotation.progress.nextRound.passRound)
        val players = game.edited(edit(players = FOUR_PLAYERS))
        assertEquals(1, players.progress.nextRound.passRound)
    }

    @Test
    fun the_target_must_stay_above_the_highest_score_of_the_players_present() {
        assertEquals(listOf(EditError.TargetTooLow(201)), GameEditing.validate(edit(target = 200), game))
        // Léa partie : son score ne compte plus.
        assertEquals(emptyList(), GameEditing.validate(edit(players = FOUR_PLAYERS, target = 121), game))
        val arrival = edit(players = FIVE_PLAYERS + PlayerId(6), arrivals = mapOf(PlayerId(6) to 300), target = 300)
        assertEquals(listOf(EditError.TargetTooLow(301)), GameEditing.validate(arrival, game))
    }

    @Test
    fun player_count_dealer_and_finished_games_are_checked() {
        assertTrue(EditError.PlayerCount in GameEditing.validate(edit(players = listOf(CAMILLE, PAUL)), game))
        assertTrue(EditError.DealerAbsent in GameEditing.validate(edit(players = FOUR_PLAYERS, dealer = LEA), game))
        val finished = game.copy(finish = FinishState(1, manual = true))
        assertEquals(listOf(EditError.Finished), GameEditing.validate(edit(target = 400), finished))
        assertFailsWith<IllegalArgumentException> { GameEditing.change(edit(target = 10), game) }
    }

    @Test
    fun a_second_edit_before_the_same_round_replaces_the_first_one() {
        val first = game.edited(edit(players = FIVE_PLAYERS + PlayerId(6), arrivals = mapOf(PlayerId(6) to 100)))
        assertEquals(game, GameEditing.base(first).copy(changes = emptyList()))
        val second = first.edited(edit(variants = bets))
        assertEquals(FIVE_PLAYERS, second.progress.setup.players)
        assertEquals(bets, second.progress.setup.variants)
        assertEquals(1, second.changes.size)
        // Revenir aux paramètres d'origine supprime le changement.
        assertTrue(second.edited(edit()).changes.isEmpty())
    }

    @Test
    fun a_started_round_keeps_its_draft_when_only_variants_or_target_change() {
        val started = game.copy(draft = RoundDraft(Suit.HEARTS, mapOf(CAMILLE to 20)))
        assertEquals(started.draft, GameEditing.draftAfter(edit(variants = bets), started))
        assertEquals(
            RoundDraft(Suit.HEARTS),
            GameEditing.draftAfter(edit(variants = Variants(grandSlam = true)), started),
        )
        // La cible ne touche pas au début de manche.
        assertEquals(started.draft, GameEditing.draftAfter(edit(variants = bets, target = 400), started))
        assertEquals(RoundDraft.EMPTY, GameEditing.draftAfter(edit(players = FOUR_PLAYERS), started))
        val entered = game.copy(entry = EntryDraft(trickPoints = mapOf(CAMILLE to 20)))
        assertTrue(entered.isRoundStarted)
        assertEquals(entered.entry, GameEditing.entryAfter(edit(variants = bets, target = 400), entered))
        assertEquals(EntryDraft.EMPTY, GameEditing.entryAfter(edit(players = FOUR_PLAYERS), entered))
        assertFalse(GameEditing.keepsDraft(edit(dealer = SAM), started))
        assertFalse(GameEditing.keepsDraft(edit(rotation = DealerRotation.COUNTERCLOCKWISE), started))
    }

    @Test
    fun changes_must_follow_the_rounds() {
        val change = SetupChange(beforeRound = 5, setup = setup)
        assertFailsWith<IllegalArgumentException> { GameEngine.progress(setup, game.records, 350, listOf(change)) }
        assertFailsWith<IllegalArgumentException> { SetupChange(beforeRound = 0, setup = setup) }
    }

    /** Vérifie que le refus vient bien de la vérification dont le message contient [reason]. */
    private fun assertRefused(reason: String, block: () -> Unit) {
        val message = assertFailsWith<IllegalArgumentException> { block() }.message.orEmpty()
        assertTrue(reason in message, message)
    }

    @Test
    fun inconsistent_changes_are_refused() {
        fun replay(vararg changes: SetupChange) = GameEngine.progress(setup, game.records, 350, changes.toList())
        assertRefused("même manche") { replay(SetupChange(2, setup), SetupChange(2, setup)) }
        assertRefused("Score d'arrivée") { replay(SetupChange(2, setup, arrivals = mapOf(PlayerId(6) to 10))) }
        assertRefused("Score d'arrivée") { replay(SetupChange(2, setup.copy(players = FIVE_PLAYERS + PlayerId(6)))) }
        assertRefused("Cible avant et après") { SetupChange(2, setup, previousTarget = 300) }
        assertRefused("Cible avant et après") { SetupChange(2, setup, target = 350) }
    }

    @Test
    fun a_change_is_found_by_the_round_it_precedes() {
        val change = SetupChange(beforeRound = 2, setup = setup)
        val progress = GameEngine.progress(setup, game.records, 350, listOf(change))
        assertEquals(change, progress.changeBefore(2))
        assertNull(progress.changeBefore(1))
    }
}
