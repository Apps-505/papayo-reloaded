import { start } from '../web/smoke/phones/server.mjs'
import { spawn, execFileSync } from 'node:child_process'
const sleep = (ms) => new Promise((r) => setTimeout(r, ms))
await start(process.argv[2], 8123); await start('../essai', 8124).catch(() => {}); await start('essai', 8125)
spawn('safaridriver', ['-p', '4444'], { stdio: 'inherit' }); await sleep(6000)
const q = async (m, p, b) => (await (await fetch('http://localhost:4444' + p, { method: m, body: b && JSON.stringify(b) })).json()).value
const o = await q('POST', '/session', { capabilities: { alwaysMatch: { browserName: 'safari' } } }); const s = '/session/' + o.sessionId
await q('POST', s + '/window/rect', { x: 0, y: 0, width: 500, height: 900 })
const pages = { triangle: 'http://localhost:8125/triangle.html', temoinprod: 'https://codicem-i-s.github.io/safari-wasm-repro/production/', temoinroute: 'https://codicem-i-s.github.io/safari-wasm-repro/development/all-routed.html', papayoo: 'http://localhost:8123/' }
for (const [n, u] of Object.entries(pages)) {
    await q('POST', s + '/url', { url: u }); await sleep(12000)
    console.log('INFO', n, JSON.stringify(await q('POST', s + '/execute/sync', { args: [], script: `const f=[];const w=(r)=>{for(const e of r.querySelectorAll('*')){if(e.tagName==='CANVAS'){const g=e.getContext('webgl2');const i=g&&g.getExtension('WEBGL_debug_renderer_info');f.push([e.width,e.height,!!g,g&&g.isContextLost(),g&&g.getError(),i&&g.getParameter(i.UNMASKED_RENDERER_WEBGL)])}if(e.shadowRoot)w(e.shadowRoot)}};w(document);return {f,vis:document.visibilityState,t:document.body.innerText.slice(0,300)}` })))
    // Image prise dans la zone de dessin elle-même, dans la même trame que le dessin.
    await q('POST', s + '/timeouts', { script: 20000 })
    const png = await q('POST', s + '/execute/async', { args: [], script: `const done=arguments[arguments.length-1];let c;const w=(r)=>{for(const e of r.querySelectorAll('*')){if(e.tagName==='CANVAS')c=c||e;if(e.shadowRoot)w(e.shadowRoot)}};w(document);if(!c)return done('');let best='',n=0;const f=()=>{c.dispatchEvent(new PointerEvent('pointermove',{clientX:100+n*3,clientY:200+n*5,bubbles:true}));if(n===20)window.dispatchEvent(new Event('resize'));const d=c.toDataURL('image/jpeg',0.4);if(d.length>best.length)best=d;++n<90?requestAnimationFrame(f):done(best)};requestAnimationFrame(f)` })
    console.log(`IMG:dessin-${n}:${String(png?.error ?? png).split(',').pop()}`)
    execFileSync('screencapture', ['-x', '-R', '0,25,500,900', `voir-${n}.png`])
}
process.exit()
