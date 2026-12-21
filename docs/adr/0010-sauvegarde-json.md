# 0010 — Sauvegarde : export et import JSON

- Date : 2026-12-21
- Statut : acceptée

## Contexte

Les données ne vivent que sur le téléphone. La sauvegarde automatique d'Android ne couvre ni le changement de téléphone sans compte Google, ni le partage des parties avec un autre joueur.

## Décision

- **Format** : un fichier JSON lisible (`BackupFile`), avec `format` et `version`. Les identifiants ne servent qu'à relier les éléments à l'intérieur du fichier ; les codes texte sont ceux de la base. Lecture tolérante (champs inconnus ignorés) ; un fichier d'une version plus récente est refusé.
- **Export** : sélecteur de document Android (`CreateDocument`, aucune permission) ou feuille de partage (copie dans le cache, `FileProvider`).
- **Import** : sélecteur `OpenDocument` ; le fichier est entièrement converti et vérifié par les règles du domaine avant toute écriture, puis importé en une transaction. Fusion ou remplacement au choix quand des données existent (règles dans `REGLES.md`).
- **Rappel** sur l'accueil, calculé par une fonction pure (`BackupReminder`) ; dates dans `app_settings`.
- Les accès aux fichiers passent par une interface (`BackupFileStore`) manipulant des adresses texte, pour tester la logique sur la JVM sans Android.

## Conséquences

- Une partie modifiée sur deux téléphones n'est pas fusionnée manche par manche : la version locale est gardée.
- Changer le format impose d'incrémenter `BackupFile.CURRENT_VERSION` et de savoir relire les versions précédentes.

## Rétrocompatibilité (ajout du 2026-12-21)

Toute sauvegarde produite par une version publiée doit rester importable.

- `app/src/test/resources/backups/` contient un fichier de référence par version du format (`v1.json`, `v2.json`…), jamais modifié ensuite.
- `BackupCompatibilityTest` vérifie que chaque version reste importable, et que le format produit aujourd'hui est exactement celui de la version courante : un changement de format non déclaré fait échouer la CI.
- Évolution du format : ajouter des champs facultatifs (avec valeur par défaut) garde la version ; tout autre changement l'incrémente, ajoute le fichier de référence de la nouvelle version et une conversion de la version précédente vers la nouvelle à la lecture (enchaînées v1 → v2 → v3…), testée sur les fichiers de référence.
