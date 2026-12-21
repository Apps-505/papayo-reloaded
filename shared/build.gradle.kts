import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

// Code commun à l'appli Android et à la version web : données (Room 3), dépôts, sauvegarde.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room3)
}

kotlin {
    jvmToolchain(17)

    android {
        namespace = "com.leclaude.papayooreloaded.shared"
        compileSdk {
            version = release(37) {
                minorApiLevel = 1
            }
        }
        minSdk = 31
    }

    // Navigateur (WebAssembly) : la base web arrive au lot 2 ; le code commun doit déjà compiler pour cette cible.
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":domain"))
            api(libs.androidx.room3.runtime)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

dependencies {
    add("kspAndroid", libs.androidx.room3.compiler)
    add("kspWasmJs", libs.androidx.room3.compiler)
}

room3 {
    // Schémas exportés : tests de migration (appli Android) et migrations automatiques.
    schemaDirectory("$projectDir/schemas")
}
