# 0005 — Interface : thème, polices, navigation, tests d'écran

- Date : 2026-12-20
- Statut : acceptée

## Décisions

- **Couleurs dynamiques** d'Android 12+ (tirées du fond d'écran), clair ou sombre selon le téléphone. Le choix clair / sombre / comme le téléphone se fait sur l'accueil (menu à trois choix), sans écran Paramètres tant qu'il n'y a que ce réglage ; il est enregistré dans la base. La palette des maquettes (vert et corail) sert aux aperçus et aux tests d'écran.
- **Polices des maquettes**, intégrées à l'application en version variable (une seule police par famille, toutes les graisses) : Space Grotesk pour les titres et les scores, Inter pour le texte. Licence SIL OFL 1.1 (`docs/licenses/`). Poids : environ 1 Mo.
- **Navigation Compose** avec des destinations typées (`@Serializable`).
- **Écrans sans état** (`<Nom>Screen`) alimentés par un ViewModel (`<Nom>Route`), pour les tester et les capturer sans injection de dépendances.
- **Placement des joueurs** par glisser-déposer (bibliothèque Reorderable), avec les actions « Monter » / « Descendre » pour TalkBack.
- **Tests d'écran Roborazzi** sur la JVM (Robolectric), sans émulateur. Les captures de référence sont dans `app/src/test/snapshots/` ; la CI compare chaque capture à sa référence.

## Conséquences

- Mettre à jour les références après une modification volontaire de l'interface : workflow « Screenshot references » (onglet Actions › Run workflow), qui enregistre et committe les nouvelles captures.
- Les captures sont produites sur la machine Linux de la CI : c'est la seule source des références.
