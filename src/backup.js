/**
 * Sicherung als JSON-Datei.
 *
 * Format 3 (Webapp) enthält Profil, Einstellungen und Tagebucheinträge; Fotos
 * stehen optional als Data-URL direkt im Eintrag. Format 4 ergänzt
 * Geschlecht (nur für die Wachstumskurve), Messwerte und Notfallkontakte. Beim Import werden auch die
 * Formate 1 und 2 der früheren Android-App gelesen (JSON oder ZIP mit Fotos).
 * Die Datei wird immer vollständig geprüft, bevor irgendetwas ersetzt wird.
 */
import { isIsoDate, daysBetween } from './dates.js';
import { isKnownTag } from './tags.js';
import { validateMeasurement } from './growth.js';
import { POISON_CENTERS } from './health.js';
import { isZip, readZip } from './zip.js';

export const BACKUP_FORMAT = 'baby-leap-tracker-backup';
export const BACKUP_VERSION = 4;

const MAX_NAME = 60;
const MAX_NOTE = 2000;
const MAX_ENTRIES = 3000;
const MAX_PHOTO_CHARS = 4_000_000;

export class BackupError extends Error {}

export function buildBackup({ profile, settings, entries, measurements = [] }, { includePhotos = true, now = new Date() } = {}) {
  return {
    format: BACKUP_FORMAT,
    version: BACKUP_VERSION,
    exportedAt: now.toISOString(),
    profile: {
      babyName: profile.babyName || null,
      birthDate: profile.birthDate,
      dueDate: profile.dueDate || null,
      sex: profile.sex || null,
    },
    settings: {
      diaryEnabled: !!settings?.diaryEnabled,
      doctorName: settings?.doctorName || '',
      doctorPhone: settings?.doctorPhone || '',
      poisonCenterId: settings?.poisonCenterId || '',
    },
    measurements: [...measurements]
      .sort((a, b) => a.date.localeCompare(b.date))
      .map((m) => ({ date: m.date, weightKg: m.weightKg ?? null, lengthCm: m.lengthCm ?? null, headCm: m.headCm ?? null })),
    entries: [...entries]
      .sort((a, b) => a.date.localeCompare(b.date))
      .map((e) => ({
        date: e.date,
        tags: e.tags ?? [],
        note: e.note ?? '',
        photo: includePhotos ? e.photo ?? null : null,
      })),
  };
}

/**
 * Liest eine Sicherungsdatei (JSON oder ZIP der Android-App).
 * @param {Uint8Array} bytes
 * @param {string} today ISO-Datum für die Plausibilitätsprüfung
 */
export async function parseBackupFile(bytes, today) {
  if (!bytes || bytes.length === 0) throw new BackupError('Die ausgewählte Datei ist leer.');
  if (isZip(bytes)) {
    let files;
    try {
      files = await readZip(bytes);
    } catch (e) {
      throw new BackupError(e.message);
    }
    const json = files.get('backup.json');
    if (!json) throw new BackupError('In der ZIP-Datei fehlt backup.json.');
    const photos = new Map();
    for (const [name, data] of files) {
      if (name.startsWith('photos/')) photos.set(name.slice(7), data);
    }
    return parseBackupText(new TextDecoder().decode(json), today, photos);
  }
  return parseBackupText(new TextDecoder().decode(bytes), today);
}

export function parseBackupText(text, today, zipPhotos = null) {
  let doc;
  try {
    doc = JSON.parse(text);
  } catch {
    throw new BackupError('Die Datei ist keine gültige Sicherung (kein JSON).');
  }
  if (!doc || doc.format !== BACKUP_FORMAT) {
    throw new BackupError('Die Datei ist keine Sicherung dieser App.');
  }
  if (!Number.isInteger(doc.version) || doc.version < 1) {
    throw new BackupError('Die Sicherungsversion ist ungültig.');
  }
  if (doc.version > BACKUP_VERSION) {
    throw new BackupError(`Die Sicherung stammt aus einer neueren Version (Format ${doc.version}).`);
  }

  const p = doc.profile ?? {};
  if (!isIsoDate(p.birthDate)) throw new BackupError('Das Geburtsdatum fehlt oder ist ungültig.');
  if (daysBetween(p.birthDate, today) < 0) throw new BackupError('Das Geburtsdatum liegt in der Zukunft.');
  if (p.babyName != null && (typeof p.babyName !== 'string' || p.babyName.length > MAX_NAME)) {
    throw new BackupError(`Der Name ist länger als ${MAX_NAME} Zeichen.`);
  }
  if (p.dueDate != null && !isIsoDate(p.dueDate)) throw new BackupError('Der errechnete Termin ist ungültig.');
  if (p.dueDate && Math.abs(daysBetween(p.birthDate, p.dueDate)) > 120) {
    throw new BackupError('Errechneter Termin und Geburtstag liegen unplausibel weit auseinander.');
  }
  if (p.sex != null && p.sex !== 'female' && p.sex !== 'male') throw new BackupError('Das Geschlecht ist ungültig.');
  const profile = { babyName: p.babyName || null, birthDate: p.birthDate, dueDate: p.dueDate || null, sex: p.sex || null };

  const raw = doc.version >= 3 ? doc.entries ?? [] : doc.checkIns ?? [];
  if (!Array.isArray(raw)) throw new BackupError('Die Einträge sind beschädigt.');
  if (raw.length > MAX_ENTRIES) throw new BackupError('Die Sicherung enthält zu viele Einträge.');

  const seen = new Set();
  let missingPhotos = 0;
  const entries = raw.map((e) => {
    if (!e || !isIsoDate(e.date)) throw new BackupError('Ein Eintrag hat ein ungültiges Datum.');
    if (seen.has(e.date)) throw new BackupError(`Der ${e.date} ist doppelt vorhanden.`);
    seen.add(e.date);
    if (daysBetween(profile.birthDate, e.date) < 0 || daysBetween(e.date, today) < 0) {
      throw new BackupError(`Der Eintrag vom ${e.date} liegt außerhalb von Geburt bis heute.`);
    }
    const tags = doc.version >= 3 ? e.tags ?? [] : e.signs ?? [];
    if (!Array.isArray(tags) || !tags.every((t) => typeof t === 'string' && isKnownTag(t))) {
      throw new BackupError(`Der Eintrag vom ${e.date} enthält unbekannte Stichworte.`);
    }
    const note = e.note ?? '';
    if (typeof note !== 'string' || note.length > MAX_NOTE) {
      throw new BackupError(`Die Notiz vom ${e.date} ist zu lang.`);
    }

    let photo = null;
    if (doc.version >= 3 && e.photo != null) {
      if (typeof e.photo !== 'string' || !/^data:image\/(jpeg|png|webp);base64,/.test(e.photo)) {
        throw new BackupError(`Das Foto vom ${e.date} ist ungültig.`);
      }
      if (e.photo.length > MAX_PHOTO_CHARS) throw new BackupError(`Das Foto vom ${e.date} ist zu groß.`);
      photo = e.photo;
    } else if (doc.version < 3 && e.photoFileName) {
      const name = String(e.photoFileName);
      if (name.includes('/') || name.includes('\\')) {
        throw new BackupError(`Der Fotoname vom ${e.date} ist ungültig.`);
      }
      const data = zipPhotos?.get(name);
      if (data) photo = `data:image/jpeg;base64,${toBase64(data)}`;
      else missingPhotos++;
    }
    return { date: e.date, tags: [...new Set(tags)], note, photo };
  });

  const rawM = doc.version >= 4 ? doc.measurements ?? [] : [];
  if (!Array.isArray(rawM) || rawM.length > MAX_ENTRIES) throw new BackupError('Die Messwerte sind beschädigt.');
  const seenM = new Set();
  const measurements = rawM.map((m) => {
    if (!m || !isIsoDate(m.date) || seenM.has(m.date)) throw new BackupError('Ein Messwert hat ein ungültiges oder doppeltes Datum.');
    seenM.add(m.date);
    if (daysBetween(profile.birthDate, m.date) < 0 || daysBetween(m.date, today) < 0) {
      throw new BackupError(`Der Messwert vom ${m.date} liegt außerhalb von Geburt bis heute.`);
    }
    const clean = { date: m.date, weightKg: m.weightKg ?? null, lengthCm: m.lengthCm ?? null, headCm: m.headCm ?? null };
    const err = validateMeasurement(clean);
    if (err) throw new BackupError(`Messwert vom ${m.date}: ${err}`);
    return clean;
  });

  const s = doc.settings ?? {};
  const str = (v, max) => (typeof v === 'string' ? v.slice(0, max) : '');
  const settings = {
    // Wer Einträge mitbringt, nutzt das Tagebuch offensichtlich.
    diaryEnabled: s.diaryEnabled ?? entries.length > 0,
    doctorName: str(s.doctorName, 80),
    doctorPhone: str(s.doctorPhone, 40).replace(/[^\d+ ()/-]/g, ''),
    poisonCenterId: POISON_CENTERS.some((c) => c.id === s.poisonCenterId) ? s.poisonCenterId : '',
  };
  return { profile, settings, entries, measurements, missingPhotos, sourceVersion: doc.version };
}

function toBase64(bytes) {
  let bin = '';
  for (let i = 0; i < bytes.length; i += 0x8000) {
    bin += String.fromCharCode(...bytes.subarray(i, i + 0x8000));
  }
  return btoa(bin);
}
