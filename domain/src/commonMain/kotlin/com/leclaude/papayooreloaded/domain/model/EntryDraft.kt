package com.leclaude.papayooreloaded.domain.model

/**
 * Saisie de fin de manche pas encore validée. Enregistrée pour survivre à la fermeture de l'application
 * ou au rechargement de la page ; effacée quand la manche est validée.
 *
 * @property detailed saisie détaillée (Payoos cochés) plutôt que rapide (points des plis).
 * @property trickPoints points déjà saisis (saisie rapide).
 * @property papayooHolder joueur qui a ramassé le Papayoo (saisie rapide).
 * @property payooOneHolder joueur qui a ramassé le Payoo 1 (saisie rapide).
 * @property payoos Payoos cochés par joueur (saisie détaillée).
 * @property detailPapayooHolder joueur qui a le Papayoo en saisie détaillée.
 * @property detailPlayer joueur affiché en saisie détaillée.
 */
data class EntryDraft(
    val detailed: Boolean = false,
    val trickPoints: Map<PlayerId, Int> = emptyMap(),
    val papayooHolder: PlayerId? = null,
    val payooOneHolder: PlayerId? = null,
    val payoos: Map<PlayerId, Set<Int>> = emptyMap(),
    val detailPapayooHolder: PlayerId? = null,
    val detailPlayer: PlayerId? = null,
) {
    /** Joueurs cités dans la saisie. */
    val players: Set<PlayerId>
        get() = trickPoints.keys + payoos.keys +
            listOfNotNull(papayooHolder, payooOneHolder, detailPapayooHolder, detailPlayer)

    /** Vrai si aucun point ni aucune carte n'est saisi (le mode et le joueur affiché ne comptent pas). */
    val isEmpty: Boolean
        get() = trickPoints.isEmpty() && payoos.values.all { it.isEmpty() } &&
            papayooHolder == null && payooOneHolder == null && detailPapayooHolder == null

    companion object {
        val EMPTY = EntryDraft()
    }
}
