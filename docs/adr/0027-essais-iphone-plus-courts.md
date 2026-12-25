# 0027. Essais sur iPhone simulé moins fréquents et plus courts

- Statut : Acceptée (complète l'[ADR 0024](0024-essais-sur-telephones-simules.md))
- Date : 2026-12-25

## Contexte

Sur les 16 derniers essais iPhone terminés, démarrer le simulateur prenait 5 à 12 minutes, plus que la partie jouée, et 9 ont échoué : parfois un vrai défaut, parfois un simulateur bloqué. Chaque échec obligeait à tout recommencer.

## Décision

Choix du propriétaire (2026-12-25) :

- **Moins souvent** : l'iPhone est essayé avant chaque publication et avant de fusionner une PR qui touche le code propre au web. Pour la base, les sauvegardes et les dépendances en version majeure, l'essai Android suffit : case « Essai sur iPhone » décochée au lancement.
- **Second essai sans redémarrer** : après un échec, la partie est rejouée une fois sur le même simulateur (`web/smoke/phones/iphone.sh`). Un succès au second essai seulement est signalé par un avertissement ; l'agent lit l'échec du premier avant de conclure.
- **Démarrage pendant la compilation** : le job iPhone n'attend plus la compilation pour démarrer le simulateur ; il attend ensuite le site compilé (`wait-site.sh`).

## Conséquences

- Un défaut propre à l'iPhone, venu de la base ou d'une dépendance, peut n'apparaître qu'avant la publication.
- Le job iPhone est vert après un second essai réussi : l'avertissement est à lire, il peut cacher un défaut qui n'arrive pas à chaque fois.
- Compilation en échec : le simulateur a démarré pour rien.
