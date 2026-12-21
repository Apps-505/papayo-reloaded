package com.leclaude.papayooreloaded.domain.model

/** Sens dans lequel la distribution passe d'un joueur à l'autre, choisi à la création de la partie. */
enum class DealerRotation {
    /** Sens des aiguilles d'une montre : vers la gauche, dans l'ordre des joueurs placés. */
    CLOCKWISE,

    /** Sens inverse : vers la droite. */
    COUNTERCLOCKWISE,
}
