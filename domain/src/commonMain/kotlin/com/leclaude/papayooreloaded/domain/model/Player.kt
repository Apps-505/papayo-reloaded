package com.leclaude.papayooreloaded.domain.model

/**
 * Un joueur connu de l'application, proposé à chaque nouvelle partie.
 * [icon] : identifiant de son icône (catalogue de l'application), null s'il n'en a pas encore.
 */
data class Player(val id: PlayerId, val name: String, val icon: String? = null)
