// Usage : node run.mjs iphone|chrome|app|local [dossier du site]
// local : sans téléphone, avec Chrome réglé comme un téléphone (rapide, pour mettre au point le scénario).
import { start } from './server.mjs'
import { play } from './scenario.mjs'

const [target, root = '../../build/dist/wasmJs/productionExecutable'] = process.argv.slice(2)
const port = 8123
const url = `http://localhost:${port}/`
let phone
// Un simulateur bloqué ne doit pas retenir la CI jusqu'à sa limite, qui effacerait le journal.
setTimeout(async () => {
    console.error(`::error::${target} : essai abandonné après 10 minutes`)
    // Session fermée si possible : sinon, le pilote de Safari peut refuser l'essai suivant.
    await Promise.race([phone?.close(), new Promise((resolve) => setTimeout(resolve, 20000))]).catch(() => {})
    process.exit(1)
}, 600000).unref()

if (process.env.ECHEC_VOULU) setTimeout(() => { console.error('échec voulu, coupure nette'); process.exit(1) }, 100000)
const server = await start(root, port)
try {
    if (target === 'iphone') phone = await (await import('./iphone.mjs')).openIphone(url)
    else if (target === 'app') phone = await (await import('./app.mjs')).openApp()
    else phone = await (await import('./chrome.mjs'))[target === 'local' ? 'openLocalChrome' : 'openChrome'](url)
    await play(phone, server)
    console.log(`\n${target} : OK`)
} catch (error) {
    console.error(`::error::${target} : ${error.message} ${error.cause ?? ''}`)
    process.exitCode = 1
} finally {
    await phone?.close().catch(() => {})
    await server.stop().catch(() => {})
}
process.exit()
