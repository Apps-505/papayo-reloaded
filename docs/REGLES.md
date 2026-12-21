# Règles fonctionnelles

Référence vivante des règles appliquées par l'application. Toute évolution de règle met à jour ce fichier dans le même commit que le code, et le [CHANGELOG](../CHANGELOG.md). Les décisions d'origine et leur justification sont dans les [ADR](adr/README.md) (notamment [0003](adr/0003-regles-du-jeu.md)) ; en cas d'écart, ce fichier fait foi.

Le code qui applique ces règles est dans le module `domain` (`rules/`), couvert par les tests de `domain/src/test`.

## 1. Joueurs et distribution

- 3 à 8 joueurs, placés dans le sens des aiguilles d'une montre.

| Joueurs | Cartes retirées | Cartes par joueur | Écart |
|---|---|---|---|
| 3 | aucune | 20 | 5 |
| 4 | aucune | 15 | 5 |
| 5 | aucune | 12 | 4 |
| 6 | aucune | 10 | 3 |
| 7 | les quatre « 1 » des couleurs | 8 | 3 |
| 8 | les quatre « 1 » des couleurs | 7 | 3 |

- Le premier donneur est choisi obligatoirement à la création de la partie.
- La distribution tourne ensuite dans le sens horaire (par défaut) ou anti-horaire, au choix à la création.
- Sans la variante « Écart tournant », l'écart se donne au voisin de gauche.

## 2. Points d'une manche

- Les Payoos (1 à 20) valent leur nombre de points ; le Papayoo (7 de la couleur tirée au dé) vaut 40.
- Une manche vaut toujours 250 points de plis : la saisie n'est validée que si le total fait 250.
- La couleur du Papayoo est facultative.
- Qui a ramassé le Papayoo est facultatif en saisie rapide. S'il est indiqué, ce joueur doit avoir au moins 40 points.
- Qui a ramassé le Payoo 1 est obligatoire avec la variante « Payoo 1 bonus ». Ce joueur doit avoir au moins 1 point.

## 3. Fin de partie et classement

- La partie s'arrête dès qu'un joueur atteint ou dépasse la cible ; le plus petit score gagne.
- Ex æquo possibles : ils partagent la place, la suivante est sautée (1, 1, 3).
- Une partie peut être déclarée terminée avant la cible : le classement est celui du moment.
- Plusieurs parties peuvent être en cours. La **partie en cours** (accueil, statistiques) est celle utilisée en dernier : création, reprise depuis l'historique, début de manche, manche ajoutée, corrigée ou supprimée.
- Une partie terminée peut être reprise :
  - arrêtée avant la cible, elle reprend telle quelle ;
  - cible atteinte, on en choisit une nouvelle : actuelle +50, +100, +250, ou valeur libre ; elle doit dépasser tous les scores.
- Une partie peut être dupliquée : la copie reprend toutes les manches, qui ne comptent qu'une fois dans les statistiques. La cible de la copie est toujours demandée (mêmes choix, plus « garder la cible actuelle » si elle est encore valable).
- Une partie peut être supprimée (avec confirmation) : ses manches et ses statistiques disparaissent. Si elle avait été dupliquée, les manches qu'elle avait jouées elle-même comptent désormais dans ses copies directes, pour rester comptées une fois.

## 4. Variantes

Un interrupteur général les désactive toutes. Réactivées, elles reprennent les derniers réglages utilisés.

### Grand Chelem

Un joueur ramasse tous les Payoos et le Papayoo : il marque 0, chacun des autres 250. Avec « Payoo 1 bonus », il garde son −10.

### Payoo 1 bonus

Le 1 garde sa valeur (+1) et donne en plus −10 à qui le ramasse.

### Pari

- Facultatif, par joueur et par manche : on annonce ses points de plis au début de la manche.
- Annonce juste : l'annonce compte en négatif. Une annonce de 0 réussie rapporte −0, donc rien.
- Annonce ratée : pénalité ajoutée au score, choisie à la création de la partie :
  - égale à l'annonce ;
  - ou fixe, paramétrable de 0 à 250 (20 par défaut ; 0 = pas de pénalité).
- Le pari est jugé sur les points de plis, avant le bonus du Payoo 1.
- Pendant un Grand Chelem, il est jugé sur les points réellement ramassés, avant le remplacement par 0 / 250.
- Une annonce doit être comprise entre 0 et 250.
- Les paris d'une manche enregistrée peuvent être corrigés : ajoutés, modifiés ou retirés.

### Écart tournant

- **Gauche ↔ droite** : gauche, droite, gauche… (jamais en face). En option, le cycle devient gauche, droite, manche sans écart.
- **Rotation progressive** : gauche, gauche +1, gauche +2… jusqu'au voisin de droite, puis une manche sans écart.

### Score exact

Tomber pile sur la cible divise le score par deux (arrondi inférieur) ; la partie continue.

## 5. Saisie et correction

- Le début de manche (couleur du Papayoo, paris) est enregistré au fil de la saisie ; il est effacé quand la manche est validée.
- Fin de manche, deux modes :
  - saisie rapide : points des plis de chacun ;
  - saisie détaillée : Payoos et Papayoo cochés par joueur.
- Toute manche enregistrée peut être corrigée : points, détenteurs, paris.
- La dernière manche peut être supprimée.

## 6. Statistiques

- Deux portées :
  - **toutes les parties** : les manches copiées dans une partie dupliquée ne comptent qu'une fois ;
  - **partie en cours** (celle de l'accueil) : toutes ses manches, copiées comprises ; onglet grisé s'il n'y a pas de partie en cours ou si le joueur n'y figure pas.
- Calculées sur le résultat de manche (après Grand Chelem, bonus et paris) : moyenne, médiane, écart type, meilleure et pire manche (avec la date de la partie).
- Répartition des résultats de manche par tranches : ≤ 0, 1–20, 21–40, 41–60, 61–80, 81–120, 121 et plus.
- « Manche à 0 » : aucun point de plis ramassé.
- « Papayoo ramassé » : pourcentage calculé sur les seules manches où le détenteur du Papayoo a été saisi.
- Paris réussis : sur les manches où le joueur a parié.
- Victoires, place moyenne, score final moyen et places des 10 dernières parties : sur les parties terminées seulement (toutes les parties).

## 7. Sauvegarde

- Menu ⋮ de l'accueil : **Exporter dans un dossier** (sélecteur Android) ou **Partager une sauvegarde** (mail, messagerie, Drive…). Le fichier JSON contient tous les joueurs et toutes les parties, manches et début de manche en cours compris.
- **Importer une sauvegarde** : le fichier est entièrement vérifié avant tout changement ; un fichier abîmé, d'une autre appli ou d'une version plus récente est refusé, rien n'est importé.
  - **Anciennes sauvegardes** : une sauvegarde faite par une version précédente de l'appli (ou du site) reste toujours importable, même après une évolution du format.
  - Application vide : import direct.
  - Données déjà présentes, au choix :
    - **Fusionner** : les joueurs sont rapprochés par leur nom (sans tenir compte des majuscules), les autres sont créés ; une partie déjà présente (même date de création, mêmes joueurs aux mêmes places) est ignorée, même si le fichier en contient une version plus avancée ;
    - **Remplacer** : les joueurs et parties actuels sont effacés, puis le fichier est importé. Les réglages (thème, dernières variantes) sont gardés.
- **Rappel** (bandeau sur l'accueil) : 30 jours après le dernier export, ou après la première partie s'il n'y en a jamais eu, et seulement s'il y a du nouveau depuis. « Plus tard » le reporte de 7 jours. Partager compte comme un export.
