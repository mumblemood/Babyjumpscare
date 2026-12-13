/**
 * Lokale Ablage in IndexedDB. Nichts verlässt das Gerät.
 *
 * Stores:
 * - `meta`: Schlüssel `profile` und `settings`
 * - `entries`: Tagebucheinträge, Schlüssel ist das ISO-Datum
 */
const DB_NAME = 'baby-leap-tracker';
const DB_VERSION = 1;

let dbPromise = null;

function open() {
  if (!dbPromise) {
    dbPromise = new Promise((resolve, reject) => {
      const req = indexedDB.open(DB_NAME, DB_VERSION);
      req.onupgradeneeded = () => {
        const db = req.result;
        if (!db.objectStoreNames.contains('meta')) db.createObjectStore('meta');
        if (!db.objectStoreNames.contains('entries')) db.createObjectStore('entries', { keyPath: 'date' });
      };
      req.onsuccess = () => resolve(req.result);
      req.onerror = () => reject(req.error);
    });
  }
  return dbPromise;
}

function done(tx) {
  return new Promise((resolve, reject) => {
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
    tx.onabort = () => reject(tx.error);
  });
}

function result(req) {
  return new Promise((resolve, reject) => {
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

export const DEFAULT_SETTINGS = { diaryEnabled: false };

export async function loadAll() {
  const db = await open();
  const tx = db.transaction(['meta', 'entries'], 'readonly');
  const [profile, settings, entries] = await Promise.all([
    result(tx.objectStore('meta').get('profile')),
    result(tx.objectStore('meta').get('settings')),
    result(tx.objectStore('entries').getAll()),
  ]);
  return { profile: profile ?? null, settings: { ...DEFAULT_SETTINGS, ...settings }, entries };
}

export async function saveProfile(profile) {
  const db = await open();
  const tx = db.transaction(['meta', 'entries'], 'readwrite');
  tx.objectStore('meta').put(profile, 'profile');
  // Einträge vor dem (ggf. korrigierten) Geburtstag entfernen.
  tx.objectStore('entries').delete(IDBKeyRange.upperBound(profile.birthDate, true));
  await done(tx);
}

export async function saveSettings(settings) {
  const db = await open();
  const tx = db.transaction('meta', 'readwrite');
  tx.objectStore('meta').put(settings, 'settings');
  await done(tx);
}

export async function saveEntry(entry) {
  const db = await open();
  const tx = db.transaction('entries', 'readwrite');
  tx.objectStore('entries').put(entry);
  await done(tx);
}

export async function deleteEntry(date) {
  const db = await open();
  const tx = db.transaction('entries', 'readwrite');
  tx.objectStore('entries').delete(date);
  await done(tx);
}

/** Ersetzt alles in einer einzigen Transaktion (Import). */
export async function replaceAll({ profile, settings, entries }) {
  const db = await open();
  const tx = db.transaction(['meta', 'entries'], 'readwrite');
  const meta = tx.objectStore('meta');
  const store = tx.objectStore('entries');
  meta.put(profile, 'profile');
  meta.put(settings, 'settings');
  store.clear();
  for (const e of entries) store.put(e);
  await done(tx);
}

export async function clearAll() {
  const db = await open();
  const tx = db.transaction(['meta', 'entries'], 'readwrite');
  tx.objectStore('meta').clear();
  tx.objectStore('entries').clear();
  await done(tx);
}
