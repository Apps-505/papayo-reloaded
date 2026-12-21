# 0003 — Règles du jeu et variantes retenues

- Date : 2026-12-20
- Statut : acceptée

> Les règles en vigueur sont tenues à jour dans [docs/REGLES.md](../REGLES.md) ; cet ADR garde la décision d'origine.

## Règles de base

- 3 à 8 joueurs. Distribution :

| Joueurs | Cartes retirées | Cartes par joueur | Écart |
|---|---|---|---|
| 3 | aucune | 20 | 5 |
| 4 | aucune | 15 | 5 |
| 5 | aucune | 12 | 4 |
| 6 | aucune | 10 | 3 |
| 7 | les quatre « 1 » des couleurs | 8 | 3 |
| 8 | les quatre « 1 » des couleurs | 7 | 3 |

- Les Payoos (1 à 20) valent leur nombre de points ; le Papayoo (7 de la couleur tirée au dé) vaut 40. Une manche vaut toujours 250 points de plis.
- Sans rotation, l'écart se donne au voisin de gauche.
- Le premier donneur est choisi à la création de la partie ; la distribution tourne ensuite dans le sens horaire (par défaut) ou anti-horaire.
- La couleur du Papayoo (dé) et le détenteur du Papayoo sont facultatifs à la saisie ; le détenteur du Payoo 1 est obligatoire avec la variante « Payoo 1 bonus ».
- La partie s'arrête dès qu'un joueur atteint ou dépasse la cible ; le plus petit score gagne. Les ex æquo sont possibles : ils partagent la place, la suivante est sautée.
- Une partie peut être déclarée terminée avant la cible : le classement est celui du moment.
- Une partie terminée peut être reprise ; si la cible est atteinte, on la relève.
- Une partie peut être dupliquée : la copie reprend toutes les manches, qui ne comptent qu'une fois dans les statistiques.

## Variantes

Un interrupteur général les désactive toutes ; réactivées, elles reprennent les derniers réglages utilisés.

| Variante | Règle |
|---|---|
| Grand Chelem | Un joueur ramasse tous les Payoos et le Papayoo : il marque 0, chacun des autres 250. Avec Payoo 1 bonus, il garde son −10. |
| Payoo 1 bonus | Le 1 garde sa valeur (+1) et donne en plus −10 à qui le ramasse. |
| Pari | Facultatif, par joueur et par manche : on annonce ses points de plis. Réussi : l'annonce en négatif. Raté : pénalité égale à l'annonce, ou fixe (20 par défaut), au choix en début de partie. |
| Écart tournant | Gauche ↔ droite : gauche, droite, gauche… (jamais en face) ; en option, le cycle devient gauche, droite, manche sans écart. Rotation progressive : gauche, gauche +1, gauche +2… jusqu'au voisin de droite, puis une manche sans écart. |
| Score exact | Tomber pile sur la cible divise le score par deux (arrondi inférieur) ; la partie continue. |

## Précisions validées le 2026-12-20

1. **Pari pendant un Grand Chelem** : le pari est jugé sur les points de plis réellement ramassés (0 pour les autres, 250 pour l'auteur), avant le remplacement par 0 / 250.
2. **Pari réussi** : comparaison avec les points de plis, avant le bonus du Payoo 1.
3. **Annonce de 0 réussie** : rapporte −0, donc rien.
4. **Classement avec ex æquo** : deux premiers ex æquo, puis troisième (et non deuxième).
5. **Statistiques** : calculées sur le résultat de manche (après Grand Chelem, bonus et paris) ; « manche à 0 » = aucun point de plis ramassé ; victoires et places sur les parties terminées seulement.
