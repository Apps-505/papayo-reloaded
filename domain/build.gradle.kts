// Module domaine : Kotlin pur, sans dépendance Android.
// Contient les règles du Papayoo et le calcul des statistiques.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kover)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

dependencies {
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
}

kover {
    reports {
        verify {
            rule {
                // Les règles du jeu doivent rester presque entièrement couvertes.
                minBound(90)
            }
        }
    }
}
