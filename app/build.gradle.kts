plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.roborazzi)
}

// Clé de test : fournie par la CI (Secrets GitHub) via des variables d'environnement.
val debugKeystorePath: String? = System.getenv("DEBUG_KEYSTORE_PATH")

// Clé de publication : fournie par la CI (Secrets GitHub) via des variables d'environnement.
// En leur absence, la version release n'est pas signée.
val releaseKeystorePath: String? = System.getenv("RELEASE_KEYSTORE_PATH")

android {
    namespace = "com.leclaude.papayooreloaded"
    // Compose récent exige l'API 37.1 (version mineure d'Android 17).
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.leclaude.papayooreloaded"
        minSdk = 31
        targetSdk = 37
        // versionCode : nombre de commits, calculé par la CI (-Ppapayoo.versionCode) ; 1 en compilation locale. ADR 0018.
        versionCode = providers.gradleProperty("papayoo.versionCode").map(String::toInt).getOrElse(1)
        // versionName : étiquette vX.Y.Z à la release (-Ppapayoo.version), sinon la valeur de gradle.properties.
        versionName = providers.gradleProperty("papayoo.version").get()

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        // Clé de test fixe, fournie par la CI (Secrets GitHub DEBUG_KEYSTORE_*), jamais committée :
        // une nouvelle version s'installe par-dessus l'ancienne sans désinstallation.
        // Sans ces variables (machine locale, PR Dependabot), la clé de debug générée par la machine est utilisée.
        // Ne sert qu'aux versions de test ; une publication exige une clé secrète distincte.
        if (debugKeystorePath != null) {
            getByName("debug") {
                storeFile = file(debugKeystorePath)
                storePassword = System.getenv("DEBUG_KEYSTORE_PASSWORD")
                keyAlias = "androiddebugkey"
                keyPassword = System.getenv("DEBUG_KEYSTORE_PASSWORD")
            }
        }
        if (releaseKeystorePath != null) {
            create("release") {
                storeFile = file(releaseKeystorePath)
                storePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("RELEASE_KEY_ALIAS")
                keyPassword = System.getenv("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            if (releaseKeystorePath != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    sourceSets {
        // Les schémas Room exportés servent aux tests de migration.
        getByName("androidTest").assets.directories.add("$rootDir/shared/schemas")
    }

    testOptions {
        // Ressources Android (polices, chaînes) disponibles dans les tests Robolectric.
        unitTests.isIncludeAndroidResources = true
    }

    lint {
        // Tout avertissement du lint Android fait échouer la compilation.
        warningsAsErrors = true
        abortOnError = true
        // Les mises à jour de versions sont proposées par Dependabot, pas par le lint.
        disable += setOf("GradleDependency", "AndroidGradlePluginVersion", "OldTargetApi", "NewerVersionAvailable")
    }
}

roborazzi {
    // Captures de référence des tests d'écran, enregistrées dans le dépôt.
    outputDir.set(file("src/test/snapshots"))
}

dependencies {
    implementation(project(":shared"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.reorderable)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.androidx.sqlite.framework)

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.koin.compose.viewmodel)

    implementation(libs.kotlinx.coroutines.android)
    // Fuseau horaire : type utilisé par les fonctions communes appelées ici (nom du fichier de sauvegarde).
    implementation(libs.kotlinx.datetime)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.koin.test)
    // Lecture des ressources Compose (icônes) dans les tests.
    testImplementation(libs.compose.mp.resources)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)

    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.room3.testing)
    androidTestImplementation(libs.kotlin.test.junit)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}
