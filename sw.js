/*
 * Service Worker: hält die App offline verfügbar. Er speichert nur die
 * eigenen Dateien und stellt keine Netzwerkanfragen an fremde Server.
 * Bei Änderungen an den Dateien VERSION erhöhen.
 */
const VERSION = 'v2.1.0';
const FILES = [
  './',
  'index.html',
  'styles.css',
  'app.js',
  'manifest.webmanifest',
  'icons/icon.svg',
  'icons/icon-192.png',
  'icons/icon-512.png',
  'src/leaps.js',
  'src/leap-details.js',
  'src/dates.js',
  'src/tags.js',
  'src/backup.js',
  'src/zip.js',
  'src/storage.js',
];

self.addEventListener('install', (event) => {
  event.waitUntil(caches.open(VERSION).then((c) => c.addAll(FILES)).then(() => self.skipWaiting()));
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
    caches.match(event.request, { ignoreSearch: true }).then((hit) => hit || fetch(event.request)),
  );
});
