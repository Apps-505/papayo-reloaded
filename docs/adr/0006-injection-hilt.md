# 0006 — Injection de dépendances : Hilt

- Date : 2026-12-21
- Statut : remplacée par [0011](0011-kotlin-multiplatform.md) (Koin)

## Contexte

Les ViewModels ont besoin des dépôts (base Room), et les tests doivent pouvoir les remplacer par des doublures.

## Décision

Hilt (Dagger), avec KSP. Les liaisons sont dans `data/di/DataModule.kt` : interfaces `GameRepository`, `PlayerRepository`, `SettingsRepository` → implémentations Room. Les écrans récupèrent leur ViewModel par `hiltViewModel()`.

## Conséquences

- Les ViewModels se testent sur la JVM avec des dépôts factices (`app/src/test/.../testing/FakeRepositories.kt`), sans Hilt.
- Une future synchronisation se branchera en changeant la liaison dans `DataModule`, sans toucher aux écrans.
- Hilt dépend de `kotlin-metadata-jvm` : sa version est forcée sur celle de Kotlin (`app/build.gradle.kts`), sinon la compilation échoue dès qu'une version de Kotlin plus récente que celle connue de Hilt est utilisée. À retirer quand Hilt suivra.
