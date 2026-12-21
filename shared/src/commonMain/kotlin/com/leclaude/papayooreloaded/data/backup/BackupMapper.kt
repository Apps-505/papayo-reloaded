package com.leclaude.papayooreloaded.data.backup

import com.leclaude.papayooreloaded.data.db.VariantsColumns
import com.leclaude.papayooreloaded.data.db.VariantsMapper
import com.leclaude.papayooreloaded.domain.model.DealerRotation
import com.leclaude.papayooreloaded.domain.model.Player
import com.leclaude.papayooreloaded.domain.model.PlayerId
import com.leclaude.papayooreloaded.domain.model.RoundDraft
import com.leclaude.papayooreloaded.domain.model.RoundInput
import com.leclaude.papayooreloaded.domain.model.Suit
import com.leclaude.papayooreloaded.domain.model.Variants
import com.leclaude.papayooreloaded.domain.rules.FinishState
import com.leclaude.papayooreloaded.domain.rules.GameSetup
import com.leclaude.papayooreloaded.domain.rules.RoundRecord
import com.leclaude.papayooreloaded.domain.rules.SavedGame
import com.leclaude.papayooreloaded.domain.rules.SetupChange
import kotlinx.serialization.json.Json

/** Raison du refus d'un fichier à importer. */
enum class BackupError { NOT_A_BACKUP, NEWER_VERSION, INVALID_CONTENT }

class BackupException(val error: BackupError, message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Contenu d'un fichier, vérifié et converti dans le domaine.
 * Les identifiants des joueurs et des parties sont ceux du fichier.
 */
data class BackupContent(val players: List<Player>, val games: List<SavedGame>)

/** Conversion entre les données de l'application et le fichier de sauvegarde. */
object BackupMapper {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(players: List<Player>, games: List<SavedGame>, exportedAt: Long): String =
        json.encodeToString(BackupFile.serializer(), toFile(players, games, exportedAt))

    /** Lit et vérifie un fichier ; lève une [BackupException] s'il ne peut pas être importé. */
    fun decode(text: String): BackupContent {
        val file = guard(BackupError.NOT_A_BACKUP) { json.decodeFromString(BackupFile.serializer(), text) }
        check(file.format == BackupFile.FORMAT, BackupError.NOT_A_BACKUP) { "Format ${file.format}" }
        check(file.version <= BackupFile.CURRENT_VERSION, BackupError.NEWER_VERSION) { "Version ${file.version}" }
        return guard(BackupError.INVALID_CONTENT) { toContent(file) }
    }

    private fun check(condition: Boolean, error: BackupError, message: () -> String) {
        if (!condition) throw BackupException(error, message())
    }

    /** Convertit les erreurs de lecture ou de contrôle en [BackupException]. */
    private fun <T> guard(error: BackupError, block: () -> T): T = try {
        block()
    } catch (e: IllegalArgumentException) {
        // Comprend les erreurs de lecture JSON (SerializationException).
        throw BackupException(error, e.message.orEmpty(), e)
    } catch (e: IllegalStateException) {
        throw BackupException(error, e.message.orEmpty(), e)
    }

    fun toFile(players: List<Player>, games: List<SavedGame>, exportedAt: Long) = BackupFile(
        exportedAt = exportedAt,
        players = players.map { BackupPlayer(it.id.value, it.name, it.icon) },
        games = games.map(::toBackupGame),
    )

    private fun toBackupGame(game: SavedGame): BackupGame = BackupGame(
        id = game.id,
        createdAt = game.createdAt,
        lastActivityAt = game.lastActivityAt,
        target = game.target,
        finishedAt = game.finish?.at,
        finishedManually = game.finish?.manual ?: false,
        sourceGameId = game.sourceGameId,
        seats = game.setup.players.map { it.value },
        firstDealer = game.setup.firstDealer.value,
        dealerRotation = game.setup.dealerRotation.name,
        variants = toBackupVariants(game.setup.variants),
        rounds = game.records.map { record ->
            val input = record.input
            BackupRound(
                target = record.target,
                inherited = record.inherited,
                papayooSuit = input.papayooSuit?.name,
                papayooHolder = input.papayooHolder?.value,
                payooOneHolder = input.payooOneHolder?.value,
                scores = input.trickPoints.map { (player, points) ->
                    BackupScore(player.value, points, input.bets[player])
                },
            )
        },
        draft = game.draft.takeIf { !it.isEmpty }?.let { draft ->
            BackupDraft(draft.papayooSuit?.name, draft.bets.map { (player, bet) -> BackupBet(player.value, bet) })
        },
        changes = game.changes.map { change ->
            BackupChange(
                beforeRound = change.beforeRound,
                seats = change.setup.players.map { it.value },
                nextDealer = change.setup.firstDealer.value,
                dealerRotation = change.setup.dealerRotation.name,
                variants = toBackupVariants(change.setup.variants),
                arrivals = change.arrivals.map { (player, score) -> BackupArrival(player.value, score) },
                previousTarget = change.previousTarget,
                target = change.target,
            )
        },
    )

    private fun toBackupVariants(variants: Variants): BackupVariants {
        val columns = VariantsMapper.toColumns(variants)
        return BackupVariants(
            grandSlam = columns.grandSlam,
            payooOneBonus = columns.payooOneBonus,
            betPenalty = columns.betPenalty,
            betPenaltyPoints = columns.betPenaltyPoints,
            passRotation = columns.passRotation,
            passNoPassRound = columns.passNoPassRound,
            exactScore = columns.exactScore,
        )
    }

    private fun toVariants(variants: BackupVariants): Variants = VariantsMapper.toDomain(
        VariantsColumns(
            grandSlam = variants.grandSlam,
            payooOneBonus = variants.payooOneBonus,
            betPenalty = variants.betPenalty,
            betPenaltyPoints = variants.betPenaltyPoints,
            passRotation = variants.passRotation,
            passNoPassRound = variants.passNoPassRound,
            exactScore = variants.exactScore,
        ),
    )

    private fun toContent(file: BackupFile): BackupContent {
        val names = file.players.map { it.name.trim() }
        require(names.none { it.isEmpty() }) { "Nom de joueur vide" }
        require(names.map { it.lowercase() }.toSet().size == names.size) { "Noms de joueurs en double" }
        require(file.players.map { it.id }.toSet().size == file.players.size) { "Identifiants de joueurs en double" }
        require(file.games.map { it.id }.toSet().size == file.games.size) { "Identifiants de parties en double" }
        val known = file.players.map { it.id }.toSet()
        return BackupContent(
            players = file.players.map { Player(PlayerId(it.id), it.name.trim(), it.icon) },
            games = file.games.map { toGame(it, known) },
        )
    }

    private fun toGame(game: BackupGame, knownPlayers: Set<Long>): SavedGame {
        require(game.seats.all { it in knownPlayers }) { "Partie ${game.id} : joueur inconnu" }
        require(game.target > 0) { "Partie ${game.id} : cible invalide" }
        val setup = GameSetup(
            players = game.seats.map(::PlayerId),
            variants = toVariants(game.variants),
            firstDealer = PlayerId(game.firstDealer),
            dealerRotation = DealerRotation.valueOf(game.dealerRotation),
        )
        val changes = game.changes.map { change ->
            require(change.seats.all { it in knownPlayers }) { "Partie ${game.id} : joueur inconnu" }
            SetupChange(
                beforeRound = change.beforeRound,
                setup = GameSetup(
                    players = change.seats.map(::PlayerId),
                    variants = toVariants(change.variants),
                    firstDealer = PlayerId(change.nextDealer),
                    dealerRotation = DealerRotation.valueOf(change.dealerRotation),
                ),
                arrivals = change.arrivals.associate { PlayerId(it.player) to it.score },
                previousTarget = change.previousTarget,
                target = change.target,
            )
        }
        val records = game.rounds.map { round ->
            val input = RoundInput(
                trickPoints = round.scores.associate { PlayerId(it.player) to it.trickPoints },
                papayooSuit = round.papayooSuit?.let(Suit::valueOf),
                papayooHolder = round.papayooHolder?.let(::PlayerId),
                payooOneHolder = round.payooOneHolder?.let(::PlayerId),
                bets = round.scores.mapNotNull { score -> score.bet?.let { PlayerId(score.player) to it } }.toMap(),
            )
            RoundRecord(input, round.target, round.inherited)
        }
        val saved = SavedGame(
            id = game.id,
            createdAt = game.createdAt,
            setup = setup,
            records = records,
            target = game.target,
            finish = game.finishedAt?.let { FinishState(it, game.finishedManually) },
            sourceGameId = game.sourceGameId,
            draft = game.draft?.let { draft ->
                RoundDraft(
                    draft.papayooSuit?.let(Suit::valueOf),
                    draft.bets.associate {
                        PlayerId(it.player) to it.bet
                    },
                )
            } ?: RoundDraft.EMPTY,
            lastActivityAt = maxOf(game.lastActivityAt, game.createdAt),
            changes = changes,
        )
        // Rejoue la partie : chaque manche est vérifiée avec ses propres règles (joueurs, variantes),
        // chaque changement avec les joueurs présents à ce moment.
        runCatching {
            saved.progress
        }.onFailure { throw IllegalArgumentException("Partie ${game.id} : ${it.message}", it) }
        return saved
    }
}
