/**
 * Kalendarische Datumsrechnung auf ISO-Daten (JJJJ-MM-TT).
 *
 * Alles läuft über UTC-Mitternacht, damit Sommer-/Winterzeit keinen Tag
 * verschiebt. Uhrzeiten spielen nirgends eine Rolle.
 */
import { LEAPS, FUZZ_DAYS } from './leaps.js';

const DAY_MS = 86_400_000;
const ISO_RE = /^(\d{4})-(\d{2})-(\d{2})$/;

/** Prüft, ob [value] ein echtes Kalenderdatum im Format JJJJ-MM-TT ist. */
export function isIsoDate(value) {
  if (typeof value !== 'string') return false;
  const m = ISO_RE.exec(value);
  if (!m) return false;
  const d = new Date(Date.UTC(+m[1], +m[2] - 1, +m[3]));
  return d.getUTCFullYear() === +m[1] && d.getUTCMonth() === +m[2] - 1 && d.getUTCDate() === +m[3];
}

function toDays(iso) {
  if (!isIsoDate(iso)) throw new Error(`Ungültiges Datum: ${iso}`);
  const [y, m, d] = iso.split('-').map(Number);
  return Date.UTC(y, m - 1, d) / DAY_MS;
}

function fromDays(days) {
  return new Date(days * DAY_MS).toISOString().slice(0, 10);
}

export function addDays(iso, n) {
  return fromDays(toDays(iso) + n);
}

/**
 * Kalendermonate addieren. Gibt es den Tag im Zielmonat nicht (31. → Februar),
 * wird auf den letzten Tag des Monats begrenzt.
 */
export function addMonths(iso, n) {
  const [y, m, d] = iso.split('-').map(Number);
  const total = y * 12 + (m - 1) + n;
  const ty = Math.floor(total / 12);
  const tm = total % 12;
  const last = new Date(Date.UTC(ty, tm + 1, 0)).getUTCDate();
  return `${String(ty).padStart(4, '0')}-${String(tm + 1).padStart(2, '0')}-${String(Math.min(d, last)).padStart(2, '0')}`;
}

/** Tage von [a] bis [b] (positiv, wenn b später liegt). */
export function daysBetween(a, b) {
  return toDays(b) - toDays(a);
}

/** Heutiges Datum in der lokalen Zeitzone des Geräts. */
export function todayIso(now = new Date()) {
  const y = now.getFullYear();
  const m = String(now.getMonth() + 1).padStart(2, '0');
  const d = String(now.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

/**
 * Bezugsdatum für die Phasen: der errechnete Termin, wenn bekannt, sonst der
 * Geburtstag. Das Modell rechnet ab dem Termin; bei früh oder spät geborenen
 * Kindern macht das mehrere Wochen aus.
 */
export function referenceDate(profile) {
  return profile.dueDate && isIsoDate(profile.dueDate) ? profile.dueDate : profile.birthDate;
}

/** Alter in Wochen und Tagen, plus korrigiertes Alter, wenn ein Termin bekannt ist. */
export function ageInfo(profile, today) {
  const days = daysBetween(profile.birthDate, today);
  const result = { days, weeks: Math.floor(days / 7), restDays: days % 7, corrected: null };
  if (profile.dueDate && profile.dueDate !== profile.birthDate) {
    const cd = daysBetween(profile.dueDate, today);
    result.corrected = {
      days: cd,
      weeks: Math.floor(cd / 7),
      offsetDays: daysBetween(profile.dueDate, profile.birthDate),
    };
  }
  return result;
}

/**
 * Zeitfenster einer Phase für ein Bezugsdatum.
 *
 * `core` ist das Fenster laut Modell, `broad` dasselbe Fenster mit weichem
 * Rand. Die Oberfläche nennt immer `broad`, damit keine Punktgenauigkeit
 * vorgetäuscht wird.
 */
export function leapWindow(leap, reference) {
  const coreStart = addDays(reference, leap.startWeek * 7);
  const coreEnd = addDays(reference, leap.endWeek * 7 + 6);
  return {
    core: { start: coreStart, end: coreEnd },
    broad: { start: addDays(coreStart, -FUZZ_DAYS), end: addDays(coreEnd, FUZZ_DAYS) },
  };
}

/**
 * Grobe Einordnung von heute.
 *
 * - `around`: Phasen, deren weites Fenster heute einschließt (können sich am
 *   Rand überlappen).
 * - `next`: die nächste Phase, die noch nicht begonnen hat.
 * - `pastCount`: Anzahl der Phasen, deren weites Fenster vorbei ist.
 *
 * Es gibt bewusst keine Wahrscheinlichkeiten oder Prozentwerte.
 */
export function orientation(profile, today, leaps = LEAPS) {
  const ref = referenceDate(profile);
  const items = leaps.map((leap) => ({ leap, window: leapWindow(leap, ref) }));
  const around = items.filter(
    ({ window: w }) => daysBetween(w.broad.start, today) >= 0 && daysBetween(today, w.broad.end) >= 0,
  );
  const next = items.find(({ window: w }) => daysBetween(today, w.broad.start) > 0) ?? null;
  const pastCount = items.filter(({ window: w }) => daysBetween(w.broad.end, today) > 0).length;
  return { reference: ref, items, around, next, pastCount, finished: pastCount === leaps.length };
}

/** Status einer Phase relativ zu heute, für die Liste. */
export function phaseState(window, today) {
  if (daysBetween(window.broad.end, today) > 0) return 'past';
  if (daysBetween(window.broad.start, today) >= 0) return 'around';
  return 'later';
}
