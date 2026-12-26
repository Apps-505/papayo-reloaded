# 0029. Boutons communs à tous les écrans

- Statut : Acceptée (complète [0025](0025-design-commun.md))
- Date : 2026-12-26

## Contexte

Chaque écran dessinait ses boutons. L'inventaire a relevé quatre hauteurs (44, 48, 52 et 56), quatre arrondis, « Dupliquer » tantôt à contour, tantôt en simple texte, et « Supprimer » qui n'était pas en rouge alors que « Remplacer » l'était.

## Décision

Les boutons viennent de `ui/components/Buttons.kt` ; un écran n'utilise plus `Button` ni `OutlinedButton` directement.

| Bouton | Usage | Apparence |
|---|---|---|
| `MainButton` | Action principale de l'écran, une seule par écran : Nouvelle partie, Lancer la manche, Valider la manche | Orange, 56 dp de haut au moins, arrondi 16 dp, toute la largeur |
| `ActionButton` | Action la plus utile d'une carte ou d'un message : Reprendre, Exporter | Vert, 48 dp, arrondi 12 dp |
| `SecondaryButton` | Autre action possible : Dupliquer, Terminer, Nouveau joueur | Contour, 48 dp, arrondi 12 dp |
| `DestructiveTextButton` | Dans une fenêtre, action qui supprime des données pour de bon : Supprimer, Remplacer | Texte rouge |
| `TextButton` (Material) | Autres boutons d'une fenêtre, action facultative d'une carte ou d'un bandeau : Annuler, Plus tard | Texte vert |

Emplacement :

- **En haut de l'écran** : flèche Retour à gauche, icônes d'action à droite.
- **Formulaire** (nouvelle partie, modification, début et fin de manche) : action principale en dernier, après tous les champs.
- **Partie en cours** : actions en bas, après les manches, l'une sous l'autre. On y joue la suite, comme dans un formulaire.
- **Partie terminée** : « Reprendre » et « Dupliquer » sous le classement, côte à côte. Il n'y a plus rien à saisir, et les boutons se voient sans défiler. Cet écart avec la partie en cours est voulu par le propriétaire.
- **Carte** : actions en bas de la carte ; la plus utile à gauche.
- **Fenêtre** : « Annuler » ou « Plus tard » avant l'action.

Suppression : une action qui efface des données est en rouge et demande une confirmation. Une partie ne se supprime que depuis le menu ⋮ de l'historique, pas depuis son écran, pour éviter les erreurs.

Écarté : une barre d'actions fixe en bas de l'écran, qui prendrait de la place en permanence.

## Conséquences

- Changer l'apparence d'un type de bouton se fait à un seul endroit, pour Android et le web.
- Un nouvel écran choisit un bouton dans le tableau ; un besoin non couvert complète cette fiche.
- Les choix ressemblant à des boutons (cible, couleur du Papayoo, Payoos, interrupteurs) ne sont pas concernés.
