// Test de fumée de la version web, lancé par la CI sur le site produit (web/build/dist/wasmJs/productionExecutable).
// Sert le site avec les en-têtes de _headers, l'ouvre dans Chrome sans écran et vérifie :
// - aucune erreur JavaScript ni erreur dans la console ;
// - la page est isolée (nécessaire à la base SQLite) ;
// - la base papayoo.db est créée dans l'espace de fichiers privé du site (OPFS) et survit au rechargement.
// Capture d'écran : smoke-screenshot.png.
import { createServer } from 'node:http'
import { readdir, readFile } from 'node:fs/promises'
import { extname, join, normalize } from 'node:path'
import { chromium } from 'playwright'

const root = process.argv[2] ?? '../build/dist/wasmJs/productionExecutable'
const port = 8123
const types = {
    '.html': 'text/html; charset=utf-8',
    '.js': 'text/javascript',
    '.mjs': 'text/javascript',
    '.wasm': 'application/wasm',
    '.css': 'text/css',
    '.json': 'application/json',
    '.ttf': 'font/ttf',
    '.xml': 'application/xml',
    '.cvr': 'application/octet-stream',
}

const server = createServer(async (req, res) => {
    const path = decodeURIComponent(new URL(req.url, 'http://localhost').pathname)
    const file = join(root, normalize(path === '/' ? '/index.html' : path))
    try {
        const body = await readFile(file)
        res.writeHead(200, {
            'Content-Type': types[extname(file)] ?? 'application/octet-stream',
            'Cross-Origin-Opener-Policy': 'same-origin',
            'Cross-Origin-Embedder-Policy': 'require-corp',
        })
        res.end(body)
    } catch {
        res.writeHead(404)
        res.end()
    }
})
console.log(`Site : ${(await readdir(root)).join(', ')}`)
await new Promise((resolve) => server.listen(port, resolve))

const problems = []
const browser = await chromium.launch({ channel: 'chrome' })
const page = await browser.newPage({ viewport: { width: 412, height: 915 } })
page.on('pageerror', (e) => problems.push(`Erreur JavaScript : ${e.message}`))
page.on('console', (m) => {
    console.log(`[console.${m.type()}] ${m.text()}`)
    // Les ressources introuvables sont signalées avec leur adresse par l'écouteur « response ».
    if (m.type() === 'error' && !m.text().startsWith('Failed to load resource')) problems.push(`Console : ${m.text()}`)
})
page.on('response', (r) => {
    if (r.status() >= 400) problems.push(`Ressource introuvable (${r.status()}) : ${r.url()}`)
})
page.on('requestfailed', (r) => problems.push(`Requête échouée : ${r.url()}`))

const opfsFiles = () => page.evaluate(async () => {
    const names = []
    for await (const name of (await navigator.storage.getDirectory()).keys()) names.push(name)
    return names
})

async function waitForDatabase() {
    for (let i = 0; i < 60; i++) {
        if ((await opfsFiles()).some((n) => n.startsWith('papayoo.db'))) return true
        await page.waitForTimeout(500)
    }
    return false
}

try {
    await page.goto(`http://localhost:${port}/`)
    if (!(await page.evaluate(() => crossOriginIsolated))) problems.push('Page non isolée (en-têtes COOP/COEP)')
    if (!(await waitForDatabase())) problems.push('Base papayoo.db absente de l\'OPFS')
    console.log(`OPFS : ${(await opfsFiles()).join(', ')}`)
    await page.waitForTimeout(3000)
    await page.screenshot({ path: 'smoke-screenshot.png' })

    await page.reload()
    await page.waitForTimeout(5000)
    if (!(await waitForDatabase())) problems.push('Base papayoo.db perdue après rechargement')
    console.log(`Adresse après chargement : ${page.url()}`)
} finally {
    await browser.close()
    server.close()
}

if (problems.length) {
    console.error(`\n${problems.length} problème(s) :\n- ${problems.join('\n- ')}`)
    process.exit(1)
}
console.log('\nVersion web : OK')
