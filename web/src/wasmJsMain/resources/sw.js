// Service worker : version hors ligne du site. Tous les fichiers listés dans offline-files.json sont mis en cache
// à l'installation ; ensuite, le site est servi depuis le cache, réseau en secours.
// VERSION est remplacée au build par une empreinte des fichiers : elle change à chaque nouvelle version du site,
// ce qui déclenche l'installation de la nouvelle version (bandeau « Nouvelle version disponible »).
const VERSION = '__PAPAYOO_VERSION__'
const CACHE = 'papayoo-' + VERSION

self.addEventListener('install', (event) => {
    event.waitUntil((async () => {
        const read = async (file) => (await fetch(file, { cache: 'no-store' })).json()
        const [files, icons] = await Promise.all([read('offline-files.json'), read('offline-icons.json')])
        const cache = await caches.open(CACHE)
        // Les images sont réunies dans offline-icons.json ; chacune garde sa propre adresse dans le cache.
        await Promise.all([
            cache.addAll(files.filter((file) => !(file in icons)).map((file) => new Request(file, { cache: 'reload' }))),
            ...Object.entries(icons).map(([file, content]) =>
                cache.put(file, new Response(content, { headers: { 'Content-Type': 'application/xml' } }))),
        ])
    })())
})

self.addEventListener('activate', (event) => {
    event.waitUntil((async () => {
        for (const key of await caches.keys()) {
            if (key.startsWith('papayoo-') && key !== CACHE) await caches.delete(key)
        }
        await self.clients.claim()
    })())
})

// Le bouton « Recharger » demande à la nouvelle version de prendre la main.
self.addEventListener('message', (event) => {
    if (event.data === 'skipWaiting') self.skipWaiting()
})

self.addEventListener('fetch', (event) => {
    const request = event.request
    if (request.method !== 'GET' || new URL(request.url).origin !== self.location.origin) return
    event.respondWith((async () => {
        const cache = await caches.open(CACHE)
        const cached = await cache.match(request, { ignoreSearch: true }) ||
            (request.mode === 'navigate' ? await cache.match('index.html') : undefined)
        if (!cached) return fetch(request)
        // Réponse recopiée : sans adresse propre, elle garde celle de la requête. Indispensable pour les workers
        // de SQLite, qui lisent leurs paramètres dans leur adresse (?vfs=opfs) alors que le cache l'ignore.
        return new Response(cached.body, { status: cached.status, statusText: cached.statusText, headers: cached.headers })
    })())
})
