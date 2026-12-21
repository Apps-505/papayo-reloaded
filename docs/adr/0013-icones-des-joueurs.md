# 0013 — Icônes des joueurs

- Date : 2026-12-21
- Statut : acceptée

## Contexte

Chaque joueur reçoit une icône (règles dans `REGLES.md`, « Icônes des joueurs »). Les emojis du système ne conviennent pas : rendu différent sur Android et iPhone, et aucune police emoji dans la version web (Compose ne dispose pas des polices du navigateur).

## Décision

- **Images intégrées** : Fluent Emoji (Microsoft, licence MIT), style Flat, groupes Unicode « Animals & Nature » et « Objects » (412 icônes), converties en images vectorielles Compose (`composeResources/drawable/icon_*.xml`, ~1,6 Mo de sources). Sur le web, chaque image est chargée à la demande.
- **Générateur** (`tools/player-icons`) : produit les images et le catalogue `PlayerIconCatalog.kt` (identifiant, catégorie Animaux / Plantes / Objets d'après les sous-groupes Unicode, noms et mots-clés français et anglais d'emojibase-data, licence MIT). Le catalogue et les images sont versionnés ; le générateur n'est relancé que pour une mise à jour.
- **Identifiant stable** (`dog_face`) enregistré avec le joueur (colonne `players.icon`, schéma version 5) et dans les sauvegardes (`BackupPlayer.icon`, champ facultatif du format version 2, qui n'avait pas encore été publié). Une icône du catalogue n'est jamais renommée ni retirée.
- **Affichage** : l'application fournit l'icône de chaque joueur par son nom (`LocalPlayerIcons`, les noms étant uniques) ; `PlayerAvatar` l'affiche dans la pastille de couleur, ou l'initiale à défaut. Les états d'écran n'ont pas à transporter l'icône.
- **Joueurs existants** : icône tirée au démarrage (`PlayerRepository.assignMissingIcons`), et non dans la migration (le tirage au hasard n'a pas sa place dans une migration de schéma).

## Conséquences

- Appli et site un peu plus lourds (images vectorielles compressées dans l'APK).
- Un test vérifie que chaque icône se lit ; un autre que le tirage évite les icônes prises.
