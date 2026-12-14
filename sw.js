/*
 * Service Worker: hält die App offline verfügbar. Er speichert nur die
 * eigenen Dateien und stellt keine Netzwerkanfragen an fremde Server.
 *
 * Strategie „Netz zuerst“: Online kommt immer die aktuelle Fassung vom Server
 * (am HTTP-Cache vorbei), offline die zuletzt gespeicherte. So bleibt keine
 * installierte App auf einem alten Stand hängen.
 * VERSION setzt der Veröffentlichungs-Workflow automatisch auf den Commit.
 */
const VERSION = 'v2.2.0';
const FILES = [
  './',
  'index.html',
  'styles.css',
  'app.js',
  'manifest.webmanifest',
  'icons/icon.svg',
  'icons/logo.svg',
  'icons/icon-192.png',
  'icons/icon-512.png',
  'src/leaps.js',
  'src/leap-details.js',
  'src/dates.js',
  'src/tags.js',
  'src/backup.js',
  'src/zip.js',
  'src/growth.js',
  'src/growth-data.js',
  'src/health.js',
  'src/health-view.js',
  'src/emergency.js',
  'src/storage.js',
];

self.addEventListener('install', (event) => {
  // cache: 'reload' umgeht den HTTP-Cache, sonst landen evtl. alte Dateien im neuen Cache.
  event.waitUntil(
    caches
      .open(VERSION)
      .then((c) => c.addAll(FILES.map((f) => new Request(f, { cache: 'reload' }))))
      .then(() => self.skipWaiting()),
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches
      .keys()
      .then((keys) => Promise.all(keys.filter((k) => k !== VERSION).map((k) => caches.delete(k))))
      .then(() => self.clients.claim()),
  );
});

self.addEventListener('fetch', (event) => {
  const url = new URL(event.request.url);
  if (event.request.method !== 'GET' || url.origin !== self.location.origin) return;
  event.respondWith(
    fetch(event.request, { cache: 'no-cache' })
      .then((res) => {
        if (res.ok) {
          const copy = res.clone();
          caches.open(VERSION).then((c) => c.put(event.request, copy));
        }
        return res;
      })
      .catch(() =>
        caches.match(event.request, { ignoreSearch: true }).then((hit) => hit || caches.match('index.html')),
      ),
  );
});
