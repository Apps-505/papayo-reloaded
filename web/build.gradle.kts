import groovy.json.JsonOutput
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import java.security.MessageDigest

// Version web (navigateur, WebAssembly) : point d'entrée, pilote SQLite du navigateur, page HTML.
// L'interface et la logique viennent du module shared.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        // Nom des fichiers produits : papayoo.js (chargé par index.html).
        outputModuleName.set("papayoo")
        browser {
            commonWebpackConfig {
                outputFileName = "papayoo.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        wasmJsMain.dependencies {
            implementation(project(":shared"))
            implementation(libs.androidx.room3.runtime)
            implementation(libs.androidx.sqlite.web)
            implementation(libs.kotlinx.browser)
            implementation(libs.compose.mp.runtime)
            implementation(libs.compose.mp.ui)
            implementation(libs.compose.mp.resources)
            implementation(libs.jetbrains.navigation.compose)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            // Web Worker SQLite (module npm local) et sa dépendance SQLite WASM.
            implementation(npm("sqlite-wasm-worker", layout.projectDirectory.dir("worker").asFile))
        }
    }
}

// Ressources dans src/commonMain/composeResources. La classe Res n'est générée d'office que si la bibliothèque
// de ressources est une dépendance de commonMain ; ici elle est dans wasmJsMain, d'où « always ».
compose.resources {
    packageOfResClass = "com.leclaude.papayooreloaded.web.resources"
    generateResClass = always
}

// Version hors ligne : liste des fichiers du site à mettre en cache (offline-files.json) et empreinte de ces fichiers
// dans sw.js. Une nouvelle empreinte fait installer la nouvelle version par le navigateur (voir sw.js).
val siteDirectory = layout.buildDirectory.dir("dist/wasmJs/productionExecutable")
tasks.named("wasmJsBrowserDistribution") {
    doLast {
        val site = siteDirectory.get().asFile
        val excluded = setOf("sw.js", "offline-files.json", "offline-icons.json", "_headers")
        val files = site.walkTopDown()
            .filter { it.isFile && it.name !in excluded }
            .map { it.relativeTo(site).invariantSeparatorsPath }
            .sorted()
            .toList()
        val digest = MessageDigest.getInstance("SHA-256")
        files.forEach { path ->
            digest.update(path.toByteArray())
            digest.update(site.resolve(path).readBytes())
        }
        val version = digest.digest().joinToString("") { "%02x".format(it) }.take(16)
        site.resolve("offline-files.json").writeText(
            files.joinToString(prefix = "[\n", separator = ",\n", postfix = "\n]\n") { "  \"$it\"" },
        )
        // Les centaines de petites images tiennent dans un seul fichier : une requête au lieu d'une par image.
        val icons = files.filter { "/drawable/" in it && it.endsWith(".xml") }
        site.resolve("offline-icons.json").writeText(
            JsonOutput.toJson(icons.associateWith { site.resolve(it).readText() }),
        )
        val worker = site.resolve("sw.js")
        worker.writeText(worker.readText().replace("__PAPAYOO_VERSION__", version))
        logger.lifecycle("Version hors ligne : ${files.size} fichiers, empreinte $version")
    }
}
