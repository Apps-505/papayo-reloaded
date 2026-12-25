# 0025. Design commun aux applis d'Apps-505

- Statut : Acceptée (remplace les couleurs de [0005](0005-interface.md))
- Date : 2026-12-25

## Contexte

Le propriétaire a fixé un design commun à ses applis (`regles/design.md` du repo standards). Papayoo s'en écartait : couleurs tirées du fond d'écran du téléphone, fond gris clair, accueil vide sans illustration, textes avec « vous ».

## Décision

- Couleurs fixes, les mêmes sur Android et sur le web. Fond teinté de vert (`#F0F8F3`), cartes blanches, commandes en vert (`#1F5C4A`), action principale en orange (`#C4420E`) ; fond brun très foncé (`#1B1718`) en affichage sombre.
- Accueil sans partie : illustration, titre, explication et bouton.
- Textes en français neutres.
- Fond choisi par le propriétaire parmi quatre, montrés sur les vrais écrans : crème, teinte de l'appli, blanc, rose pâle.

## Conséquences

- L'appli a la même apparence sur tous les téléphones ; elle ne s'accorde plus au fond d'écran.
- Un test vérifie que chaque texte a un contraste d'au moins 4,5 avec son fond.
- Les couleurs du chargement de la version web (`styles.css`, manifeste) sont à garder égales à celles du thème.
