# Règles fonctionnelles

Référence vivante des règles appliquées par l'application. Toute évolution de règle met à jour ce fichier dans le même commit que le code, et le [CHANGELOG](../CHANGELOG.md). Les décisions d'origine et leur justification sont dans les [ADR](adr/README.md) (notamment [0003](adr/0003-regles-du-jeu.md)) ; en cas d'écart, ce fichier fait foi.

Le code qui applique ces règles est dans le module `domain` (`rules/`), couvert par les tests de `domain/src/commonTest`.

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

### Icônes des joueurs

- Chaque joueur a une icône, affichée dans sa pastille de couleur (à la place de l'initiale) partout dans l'appli.
- Icônes : Fluent Emoji de Microsoft, style **Flat** ; tous les **animaux**, toutes les **plantes** et tous les **objets** (catégories Unicode).
- **Création d'un joueur** : une icône est tirée au hasard parmi celles qu'aucun joueur n'a ; si toutes sont prises, parmi toutes. Elle est montrée dans la fenêtre « Nouveau joueur » et peut être changée avant de valider.
- **Joueurs créés avant les icônes** : une icône leur est tirée au hasard (mêmes règles) au premier démarrage de la nouvelle version.
- **Changer d'icône** : en touchant l'icône du joueur dans l'onglet Joueurs, dans ses statistiques ou dans la fenêtre « Nouveau joueur ». Le choix manuel peut reprendre une icône déjà prise.
- **Sélecteur** : onglets Animaux, Plantes, Objets ; une recherche par nom ou mot-clé (français ou anglais, sans tenir compte des majuscules ni des accents) porte sur toutes les catégories.
- **Import d'une sauvegarde** : un joueur déjà présent (même nom) garde son icône ; un joueur créé par l'import prend celle du fichier, ou une icône tirée au hasard si le fichier n'en a pas (ancienne sauvegarde) ou si elle est inconnue.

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
- Plusieurs parties peuvent être en cours. La **partie en cours** (accueil, statistiques) est celle utilisée en dernier : création, reprise, début de manche, manche ajoutée, corrigée ou supprimée.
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
- La fin de manche est aussi enregistrée au fil de la saisie, dans les deux modes : on la retrouve en revenant sur l'écran, même après la fermeture de l'appli. Elle est effacée quand la manche est validée. Une correction non validée n'est pas gardée : la manche enregistrée reste intacte.
- Fin de manche, deux modes :
  - saisie rapide : points des plis de chacun (chiffres seulement, clavier numérique) ;
  - saisie détaillée : Payoos et Papayoo cochés par joueur.
- **Points restants** : un compteur au-dessus de la saisie part de 250 et descend jusqu'à 0 (« Reste : 177 »). Il reste visible quand l'écran défile. En cas de dépassement : « 12 points de trop ».
- **Dernier score** (saisie rapide) : quand il ne manque qu'un joueur, les points restants s'affichent en gris dans sa case ; un appui les valide. Si les 250 points sont atteints et que plusieurs cases sont vides, 0 est proposé dans chacune. Rien n'est rempli sans appui, et rien n'est proposé en cas de dépassement.
- Toute manche enregistrée peut être corrigée : points, détenteurs, paris.
- La dernière manche peut être supprimée. Un changement de paramètres prévu après elle est supprimé aussi.

### Modifier une partie en cours

Bouton ✎ de l'écran de la partie (pas sur une partie terminée : elle se reprend d'abord, depuis son écran ou l'historique). La modification vaut **à partir de la prochaine manche** ; une manche terminée garde toujours ses règles, y compris si on la corrige.

- **Cible** : au-dessus du plus haut score des joueurs présents ensuite (scores d'arrivée compris) ; une cible déjà atteinte est refusée. Elle peut changer pendant une manche commencée sans effacer son début.
- **Variantes** : peuvent changer même pendant une manche commencée (couleur du Papayoo ou paris saisis) ; elles s'appliquent alors à cette manche. Son début est gardé, sans les paris si ceux-ci sont désactivés.
- **Joueurs** (de 3 à 8) :
  - **arrivée** : le joueur démarre avec un score d'arrivée, proposé à la moyenne des scores des joueurs présents (arrondie à l'entier le plus proche) et modifiable. Ce score n'est pas une manche : il ne compte pas dans ses statistiques ;
  - **départ** : ses manches restent dans le tableau, le graphe et ses statistiques ; il sort du classement (affiché à part, avec son score au départ) ;
  - **retour** d'un joueur parti : il reçoit un nouveau score d'arrivée, comme un nouveau joueur ;
  - **ordre autour de la table** : modifiable ; l'écart et la rotation du donneur suivent le nouvel ordre.
- **Donneur et sens** : on choisit le donneur de la prochaine manche et le sens de rotation ; les donneurs des manches jouées ne changent pas.
- **Cycle de l'écart** : il repart du début quand la rotation de l'écart ou le nombre de joueurs change ; sinon il continue.
- **Manche commencée** : changer les joueurs, leur ordre, le donneur ou le sens efface ce qui est saisi (couleur du Papayoo, paris, points), après confirmation ; changer les variantes ou la cible le garde.
- **Trace** : une ligne dans le tableau des manches, avant la manche concernée (ex. « Avant la manche 5 : cible 350 → 500 ; Léa arrive (212 pts) »).
- Deux modifications avant la même manche n'en font qu'une ; revenir aux paramètres d'avant la supprime.
- Une partie dupliquée garde les changements de l'originale.

### Graphe de progression

- Une courbe par joueur : son score avant la première manche, puis après chaque manche. Un joueur qui arrive démarre à son score d'arrivée ; une absence interrompt la courbe.
- **Échelle par défaut** : le haut du graphe est le plus haut score atteint dans la partie (toutes les courbes, joueurs partis compris), plus 10 %. La cible, hors du cadre, est rappelée en haut (« Cible 500 ↑ »).
- **Bouton « Voir la cible »** : élargit l'échelle jusqu'à la cible (ligne pointillée) ; « Zoomer sur les scores » revient à la vue par défaut. Ce choix n'est pas mémorisé : la partie s'ouvre toujours sur la vue par défaut.
- Dès que le plus haut score atteint 80 % de la cible (ou s'il n'y a aucun score positif), le graphe montre directement la cible et le bouton est masqué. Si la cible est dépassée, l'échelle va jusqu'au plus haut score.

## 6. Statistiques

- Deux portées :
  - **toutes les parties** : les manches copiées dans une partie dupliquée ne comptent qu'une fois ;
  - **partie en cours** (celle de l'accueil) : toutes ses manches, copiées comprises ; onglet grisé s'il n'y a pas de partie en cours ou si le joueur n'y figure pas.
- Calculées sur le résultat de manche (après Grand Chelem, bonus et paris) : moyenne, médiane, écart type, meilleure et pire manche (avec la date de la partie).
- Répartition des résultats de manche par tranches : ≤ 0, 1–20, 21–40, 41–60, 61–80, 81–120, 121 et plus.
- « Manche à 0 » : aucun point de plis ramassé.
- « Papayoo ramassé » : pourcentage calculé sur les seules manches où le détenteur du Papayoo a été saisi.
- Paris réussis : sur les manches où le joueur a parié.
- Victoires, place moyenne, score final moyen et places des 10 dernières parties : sur les parties terminées seulement (toutes les parties), où le joueur est encore présent à la fin.
- Un joueur arrivé ou parti en cours de partie : seules les manches qu'il a jouées comptent.

## 7. Sauvegarde

- Menu ⋮ de l'accueil : **Exporter dans un dossier** (sélecteur Android) ou **Partager une sauvegarde** (mail, messagerie, Drive…). Le fichier JSON contient tous les joueurs et toutes les parties, manches et début de manche en cours compris (mais pas la saisie de fin de manche non validée).
- **Importer une sauvegarde** : le fichier est entièrement vérifié avant tout changement ; un fichier abîmé, d'une autre appli ou d'une version plus récente est refusé, rien n'est importé.
  - **Anciennes sauvegardes** : une sauvegarde faite par une version précédente de l'appli (ou du site) reste toujours importable, même après une évolution du format.
  - Application vide : import direct.
  - Données déjà présentes, au choix :
    - **Fusionner** : les joueurs sont rapprochés par leur nom (sans tenir compte des majuscules), les autres sont créés ; une partie déjà présente (même date de création, mêmes joueurs aux mêmes places) est ignorée, même si le fichier en contient une version plus avancée ;
    - **Remplacer** : les joueurs et parties actuels sont effacés, puis le fichier est importé. Les réglages (thème, dernières variantes) sont gardés.
- **Rappel** (bandeau sur l'accueil) : 30 jours après le dernier export, ou après la première partie s'il n'y en a jamais eu, et seulement s'il y a du nouveau depuis. « Plus tard » le reporte de 7 jours. Partager compte comme un export.
  - Supprimé tant que la sauvegarde automatique est active (fichier choisi, appli Android ou Chrome/Edge).

### Sauvegarde en fin de partie (lot 3, validé le 22/12/2026)

- À la fin d'une partie (cible atteinte ou arrêt manuel), une sauvegarde complète (même contenu que l'export) est faite ou proposée.
- **Appli Android, Chrome et Edge** : sauvegarde **automatique** qui réécrit toujours le même fichier.
  - Le fichier est choisi à la **première fin de partie** (fenêtre de choix), puis modifiable dans le menu ⋮. Le choisir dans le menu ⋮ écrit une sauvegarde tout de suite.
  - « Plus tard » sur le choix du fichier : la question revient à la fin de partie suivante.
  - Sur le web, après chaque rechargement de la page, le navigateur redemande une fois l'autorisation d'écrire dans ce fichier (un appui).
  - Si l'écriture échoue (fichier supprimé, autorisation retirée) : message « Sauvegarde impossible » avec un bouton pour choisir un autre fichier.
  - Écriture qui échoue : la sauvegarde précédente n'est pas perdue. Écriture coupée par l'arrêt de l'application : terminée à la prochaine ouverture (Android).
- **Safari et Firefox** (pas de réécriture possible) : à chaque fin de partie, fenêtre « Enregistrer une sauvegarde ? » (Enregistrer / Plus tard) ; chaque enregistrement télécharge un nouveau fichier. Case « Ne plus proposer », réactivable dans le menu ⋮.
- Après chaque sauvegarde de fin de partie, un message bref le confirme : « Sauvegarde enregistrée ».
- **Version web** : export (téléchargement ou fichier choisi), import (choix d'un fichier) et partage (menu de partage du téléphone, si le navigateur le permet) depuis le menu ⋮.

### Restauration au démarrage

- Web et Android : à l'ouverture, si l'application ne contient **aucune donnée** (ni joueur ni partie), elle propose de restaurer une sauvegarde (choix d'un fichier) ou de commencer sans.
- « Commencer sans » : la proposition ne revient plus jamais ; l'import reste dans le menu ⋮.

## 8. Version web : installation, hors ligne, versions

- **Installation** sur l'écran d'accueil (Android et iPhone) : entrée « Installer l'appli » du menu ⋮ (sur iPhone : mode d'emploi « Partager › Sur l'écran d'accueil »), masquée une fois l'appli installée. Orientation libre.
- **Hors ligne** : une fois chargé, le site fonctionne sans réseau, icônes des joueurs comprises (toutes téléchargées à la première visite).
- **Protection des données** : le site demande au navigateur de ne pas effacer ses données ; s'il refuse, un message discret, une seule fois sur l'accueil : « Sauvegardes régulières conseillées ». Il reste affiché jusqu'à l'appui sur OK, puis ne revient plus.
- **Base impossible à ouvrir** (erreur, ou pas de réponse après 75 secondes) : l'appli est remplacée par le message « Impossible d'ouvrir les parties », avec un bouton **Réessayer** qui recharge la page. Rien ne serait enregistré autrement.
- **Affichage coupé par le navigateur** (mémoire insuffisante, retour d'arrière-plan, surtout sur iPhone) : la page se recharge seule et rouvre le même écran. La saisie d'une nouvelle manche est retrouvée ; une correction non validée est perdue.
- **À propos** (menu ⋮, web et Android) : version, licences et politique de confidentialité ([`PRIVACY.md`](../PRIVACY.md)), ouverte dans le navigateur. Une fonction qui change les données utilisées, les autorisations ou l'accès à Internet met à jour `PRIVACY.md`, en français et en anglais, avec sa date.
- **Nouvelle version** : bandeau « Nouvelle version disponible » avec un bouton Recharger, refermable ; la nouvelle version s'applique de toute façon à la prochaine ouverture.

## 9. Apparence

Règles communes aux applis d'Apps-505 ([design](https://github.com/Apps-505/standards/blob/main/regles/design.md), § 12).

- Fond vert très pâle (brun très foncé en affichage sombre), cartes arrondies, commandes en vert, action principale en orange. Les couleurs ne suivent pas le fond d'écran du téléphone.
- Thème : comme le téléphone (par défaut), clair ou sombre, au choix dans le menu ⋮ de l'accueil.
- Boutons, les mêmes sur tous les écrans ([ADR 0029](adr/0029-boutons-communs.md)) :
  - orange, grand et sur toute la largeur : l'action principale, une seule par écran ;
  - vert : l'action la plus utile d'une carte (« Reprendre ») ;
  - contour : les autres actions (« Dupliquer », « Terminer la partie maintenant ») ;
  - rouge : ce qui supprime des données, toujours après confirmation.
- Emplacement des boutons : en dernier dans un formulaire et sur une partie en cours ; sous le classement d'une partie terminée. Une partie se supprime seulement depuis l'historique.
- Accueil sans aucune partie : une illustration, une phrase d'explication et le bouton « Nouvelle partie ».
- Textes en français neutres, sans « tu » ni « vous ».
