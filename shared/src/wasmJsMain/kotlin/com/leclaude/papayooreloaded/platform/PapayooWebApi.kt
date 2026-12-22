@file:OptIn(ExperimentalWasmJsInterop::class)

package com.leclaude.papayooreloaded.platform

import kotlin.js.Promise

/** Pont vers les API du navigateur, défini dans papayoo-web.js (objet global `papayooWeb`). */
@Suppress("TooManyFunctions") // Reflet exact de l'objet JavaScript.
external interface PapayooWebApi : JsAny {
    fun canAutoSave(): Boolean

    fun pickExport(name: String): Promise<JsString?>

    fun pickAuto(name: String): Promise<JsString?>

    fun pickImport(): Promise<JsString?>

    fun write(id: String, text: String): Promise<JsString>

    fun requestAutoPermission(): Promise<JsBoolean>

    fun read(id: String): Promise<JsString?>

    fun shareable(text: String, name: String): String

    fun share(id: String, title: String): Promise<JsAny?>

    fun installOption(): String

    fun nextInstallOption(): Promise<JsString>

    fun install(): Promise<JsAny?>

    fun waitForUpdate(): Promise<JsBoolean>

    fun applyUpdate()

    fun persist(): Promise<JsString>
}

/** L'objet global `papayooWeb` (chargé par index.html avant l'appli). */
external val papayooWeb: PapayooWebApi
