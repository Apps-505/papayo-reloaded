# Guide d'utilisation

## Installer l'application

Une fois installée, l'appli apparaît sous le nom **Papayoo +** sur l'écran d'accueil du téléphone.

### Version web

- Ouvrir https://papayoo-reloaded.pages.dev. Sur Android (Chrome) : menu ⋮ de l'accueil → **Installer l'appli**. Sur iPhone (Safari) : bouton Partager → **Sur l'écran d'accueil**.
- Ancienne icône ou ancien nom après une mise à jour : Android les remplace de lui-même, parfois après plusieurs jours. Sur iPhone, il faut supprimer l'appli puis la réinstaller : **exporter une sauvegarde avant**, car les parties peuvent être effacées.
- Une fois chargée, elle fonctionne sans réseau. Quand une nouvelle version est en ligne, un bandeau propose de **Recharger** ; sinon elle s'applique à la prochaine ouverture.

### Appli Android

1. Sur GitHub, onglet **Actions** → dernier passage vert de « Android CI » → artefact `papayoo-reloaded-debug-apk`, ou la dernière **Release**.
2. Ouvrir le fichier `.apk` sur le téléphone et autoriser l'installation depuis cette source.
3. Une nouvelle version s'installe par-dessus l'ancienne, sans perdre les données.

## Jouer une partie

1. **Accueil** → « Nouvelle partie ». Le menu ⋮ en haut à droite choisit le thème (comme le téléphone, clair ou sombre) et gère les sauvegardes ; **À propos** y donne la version, les licences et la politique de confidentialité.
2. **Nouvelle partie** :
   - touchez les joueurs connus pour les placer, ou « Nouveau joueur » ;
   - placez-les dans le sens des aiguilles d'une montre (glisser la poignée ≡) ;
   - touchez l'icône cartes (éventail) du joueur qui distribue en premier : elle devient orange et « Donneur » s'affiche sous son nom ; puis choisissez le sens de rotation ;
   - choisissez le score cible et les variantes, puis « Commencer la partie ».
3. **Partie** → « Lancer la manche ».
4. **Début de manche** : l'écran indique qui distribue et à qui chacun donne ses cartes. Touchez la couleur donnée par le dé (ou « Lancer le dé »), et notez les paris. Tout est enregistré aussitôt : on peut fermer l'application pendant la manche.
5. **Fin de manche** :
   - *Total* : tapez les points des plis de chacun, indiquez qui a ramassé le Payoo 1 (variante) et, si vous voulez, le Papayoo. Pour le dernier joueur, touchez le nombre en gris dans sa case : c'est ce qui reste ;
   - *Détail* : pour chaque joueur, cochez ses Payoos et attribuez le Papayoo ;
   - le résultat de chacun s'affiche ; le compteur « Reste » descend de 250 à 0 ; « Valider la manche » quand il est à 0.
6. **Partie** : classement, graphe (touchez une courbe ou un nom pour le détail), tableau des manches (touchez une manche pour la corriger, paris compris), flèche de retour en haut pour supprimer la dernière manche, « Terminer la partie maintenant » pour arrêter avant la cible.

## Historique

- Onglet **Historique** en bas de l'écran : toutes les parties, les plus récentes d'abord. Recherche par joueur ou par date (« Léa déc »), filtre Toutes / En cours / Terminées.
- **Reprendre** : ouvre une partie en cours, qui devient celle de l'accueil ; rouvre une partie terminée. Si la cible était atteinte, choisissez la nouvelle cible (+50, +100, +250 ou une valeur libre).
- **Dupliquer** : nouvelle partie qui reprend toutes les manches ; choisissez sa cible.
- Les deux boutons sont aussi sur l'écran d'une partie terminée, sous le classement. Partie en cours : « Dupliquer » est en bas de son écran, et on la reprend simplement en jouant.
- Menu ⋮ → **Supprimer la partie** (après confirmation).

## Statistiques

- Onglet **Joueurs** → un joueur ; ou, dans une partie, touchez un joueur du classement.
- « Partie en cours » ou « Toutes les parties » ; « Changer » pour passer à un autre joueur.

## Sauvegarder ses parties

- Menu ⋮ de l'accueil → **Exporter dans un dossier…** (Téléchargements, Drive…) ou **Partager une sauvegarde** (mail, messagerie…).
- Sur un autre téléphone (ou après réinstallation) : menu ⋮ → **Importer une sauvegarde…**, puis **Fusionner** (ajoute ce qui manque) ou **Remplacer** (repart du fichier).
- **À chaque fin de partie** : sur l'appli Android, Chrome et Edge, la sauvegarde est automatique dans un fichier choisi à la première fin de partie (à changer par menu ⋮ → **Fichier de sauvegarde automatique…**) ; dans le navigateur, il faut parfois toucher **Autoriser** une fois après un redémarrage. Sur Safari et Firefox, l'appli propose d'**Enregistrer** un fichier (case « Ne plus proposer » ; à réactiver dans le menu ⋮).
- Sur une appli vide (nouveau téléphone, nouveau navigateur), l'accueil propose de **Restaurer** une sauvegarde.
- Version web, message « Impossible d'ouvrir les parties » : vérifiez la connexion, fermez les autres onglets de l'appli, puis touchez **Réessayer**.
- Un bandeau rappelle de sauvegarder 30 jours après la dernière fois, s'il y a du nouveau et que la sauvegarde automatique n'est pas en place ; « Plus tard » le reporte d'une semaine.

## Règles prises en charge

Voir [les règles fonctionnelles](REGLES.md).
