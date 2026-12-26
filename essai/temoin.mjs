import { start } from '../web/smoke/phones/server.mjs'
import { spawn } from 'node:child_process'
import { LIRE, ecrire } from './lire.mjs'
await start('essai', 8125); const d = spawn('safaridriver', ['-p', '4460']); await new Promise((r) => setTimeout(r, 6000))
const q = async (m, p, b) => (await (await fetch('http://localhost:4460' + p, { method: m, body: b && JSON.stringify(b) })).json()).value
const s = '/session/' + (await q('POST', '/session', { capabilities: { alwaysMatch: { browserName: 'safari' } } })).sessionId
await q('POST', s + '/url', { url: 'http://localhost:8125/triangle.html' })
ecrire('triangle', await q('POST', s + '/execute/async', { args: [], script: `const done=arguments[arguments.length-1];(async()=>{${LIRE}})().then(done,(e)=>done(null))` }))
await q('DELETE', s); d.kill(); process.exit()
