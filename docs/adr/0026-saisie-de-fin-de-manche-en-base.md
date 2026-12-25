# 0026. Saisie de fin de manche enregistrée en base

- Statut : Acceptée
- Date : 2026-12-25

## Contexte

L'[ADR 0009](0009-saisie-en-cours-en-base.md) gardait la saisie de fin de manche en mémoire. Sur le web, le navigateur peut couper l'affichage : la page se recharge et les points tapés étaient perdus (constaté sur un iPhone simulé).

## Décision

- La saisie d'une nouvelle manche est enregistrée à chaque modification (table `draft_scores`, colonne `games.draft_detailed`), dans les deux modes, sur Android et sur le web. Elle est effacée quand la manche est validée.
- Quitter l'écran sans valider la garde.
- La correction d'une manche enregistrée reste en mémoire : la manche n'est modifiée qu'à la validation.
- Modifier la partie suit la règle du début de manche ([ADR 0012](0012-modifier-une-partie.md)) : saisie gardée si seules la cible ou les variantes changent, effacée sinon.
- Les sauvegardes exportées ne la contiennent pas : leur format ne change pas.

## Conséquences

- Plus rien n'est à retaper après un rechargement ou la fermeture de l'appli, sauf une correction en cours.
- Une frappe faite dans l'instant qui précède la coupure peut manquer, le temps de l'écriture.
- Supprimer la dernière manche garde la saisie en cours, sauf si un joueur saisi ne joue plus.
- Une partie dupliquée ou importée ne reprend pas la saisie.
- Écarté : le stockage du navigateur (`sessionStorage`), qui ne servirait qu'au web et disparaît avec l'onglet.
