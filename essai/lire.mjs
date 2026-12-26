// Lit les points dessinés dans la première zone de dessin de la page (réduits de moitié), puis les écrit compressés dans le journal.
import { deflateSync } from 'node:zlib'
export const LIRE = `
    let c; const w = (r) => { for (const e of r.querySelectorAll('*')) { if (e.tagName === 'CANVAS') c = c || e; if (e.shadowRoot) w(e.shadowRoot) } }; w(document)
    if (!c) return null
    await new Promise((r) => setTimeout(r, 1000))
    const g = c.getContext('webgl2'); const W = g.drawingBufferWidth, H = g.drawingBufferHeight
    const b = g.getParameter(g.READ_FRAMEBUFFER_BINDING); const pb = g.getParameter(g.PIXEL_PACK_BUFFER_BINDING)
    g.bindFramebuffer(g.READ_FRAMEBUFFER, null); g.bindBuffer(g.PIXEL_PACK_BUFFER, null)
    const p = new Uint8Array(W * H * 4); g.readPixels(0, 0, W, H, g.RGBA, g.UNSIGNED_BYTE, p)
    g.bindFramebuffer(g.READ_FRAMEBUFFER, b); g.bindBuffer(g.PIXEL_PACK_BUFFER, pb)
    const X = W >> 1, Y = H >> 1; let s = ''
    for (let y = 0; y < Y; y++) for (let x = 0; x < X; x++) { const i = ((H - 1 - 2 * y) * W + 2 * x) * 4; s += String.fromCharCode(p[i], p[i + 1], p[i + 2]) }
    return { X, Y, e: g.getError(), keep: g.getContextAttributes().preserveDrawingBuffer, s: btoa(s) }`
export function ecrire(nom, r) {
    if (!r) return console.log('POINTS', nom, 'aucune zone')
    console.log('POINTS', nom, r.X, r.Y, 'erreur', r.e, 'garde', r.keep)
    const z = deflateSync(Buffer.from(r.s, 'base64'), { level: 9 }).toString('base64')
    for (let i = 0; i < z.length; i += 30000) console.log(`PIX:${nom}:${r.X}:${r.Y}:${z.slice(i, i + 30000)}`)
}
