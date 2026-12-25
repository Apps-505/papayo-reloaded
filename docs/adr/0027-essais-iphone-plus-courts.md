# 0027. Essais sur iPhone simulé moins fréquents et plus courts

- Statut : Acceptée (complète l'[ADR 0024](0024-essais-sur-telephones-simules.md))
- Date : 2026-12-25

## Contexte

Sur les 16 derniers essais iPhone terminés, démarrer le simulateur prenait 5 à 12 minutes, plus que la partie jouée, et 9 ont échoué : parfois un vrai défaut, parfois un simulateur bloqué. Chaque échec obligeait à tout recommencer.

## Décision

Choix du propriétaire (2026-12-25) :

- **Moins souvent** : l'iPhone est essayé avant chaque publication et avant de fusionner une PR qui touche le code propre au web. Pour la base, les sauvegardes et les dépendances en version majeure, l'essai Android suffit : case « Essai sur iPhone » décochée au lancement.
- **Second essai réservé aux pannes du simulateur** : page non chargée en trois minutes (une auparavant), commande sans réponse ou Safari qui ne s'ouvre pas. La partie est alors rejouée une fois, sans données, sur le même simulateur (`web/smoke/phones/run.mjs`), avec un avertissement ; l'agent lit l'échec du premier essai avant de conclure. Une erreur de l'appli reste un échec immédiat.
- **Un seul pilote** : `safaridriver` est gardé d'un essai à l'autre, car il redémarre mal ; il n'est relancé que s'il s'arrête ou se bloque.
- **Démarrage pendant la compilation** : le job iPhone n'attend plus la compilation pour démarrer le simulateur ; il attend ensuite le site compilé (`wait-site.sh`).

## Conséquences

- Un défaut propre à l'iPhone, venu de la base ou d'une dépendance, peut n'apparaître qu'avant la publication.
- Le job iPhone est vert après un second essai réussi : l'avertissement est à lire, un blocage passager de l'appli peut ressembler à une panne.
- Compilation en échec : le simulateur a démarré pour rien.
