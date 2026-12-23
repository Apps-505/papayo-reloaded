import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

// Code commun à l'appli Android et à la version web : données (Room 3), dépôts, sauvegarde, écrans (Compose Multiplatform).
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room3)
}

/** Génère AppInfo.kt : la version (`papayoo.version` de gradle.properties), affichée dans « À propos ». */
val generateAppInfo = tasks.register("generateAppInfo") {
    val version = providers.gradleProperty("papayoo.version")
    val output = layout.buildDirectory.dir("generated/appinfo/commonMain/kotlin")
    inputs.property("version", version)
    outputs.dir(output)
    doLast {
        val file = output.get().file("com/leclaude/papayooreloaded/AppInfo.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package com.leclaude.papayooreloaded
            |
            |/** Fichier généré par la tâche Gradle generateAppInfo : ne pas modifier. */
            |object AppInfo {
            |    const val VERSION = "${version.get()}"
            |}
            |
            """.trimMargin(),
        )
    }
}

kotlin {
    jvmToolchain(17)

    compilerOptions {
        // Classes expect/actual (constructeur de la base Room), encore en bêta dans Kotlin.
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    android {
        namespace = "com.leclaude.papayooreloaded.shared"
        compileSdk {
            version = release(37) {
                minorApiLevel = 1
            }
        }
        minSdk = 31
        // Ressources Compose (textes, polices, icônes) empaquetées pour Android.
        androidResources.enable = true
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
            implementation(libs.kotlinx.datetime)
            implementation(libs.compose.mp.runtime)
            implementation(libs.compose.mp.foundation)
            implementation(libs.compose.mp.ui)
            implementation(libs.compose.mp.material3)
            implementation(libs.compose.mp.resources)
            implementation(libs.jetbrains.navigation.compose)
            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.reorderable)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
        }
        wasmJsMain.dependencies {
            implementation(libs.kotlinx.browser)
        }
        // Version de l'application, générée depuis gradle.properties (AppInfo.VERSION).
        commonMain {
            kotlin.srcDir(generateAppInfo)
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

compose.resources {
    // Classe Res publique : utilisée aussi par les tests de l'appli Android.
    packageOfResClass = "com.leclaude.papayooreloaded.resources"
    publicResClass = true
}
