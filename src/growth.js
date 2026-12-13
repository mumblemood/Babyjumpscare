/**
 * Wachstumsverlauf im WHO-Band.
 *
 * Bewusst ohne Perzentil-Zahl, ohne Rang und ohne Mittellinie: Die App zeigt
 * nur ein breites Band (±2 Standardabweichungen, darin liegen etwa 95 % der
 * gesunden Kinder) und den eigenen Verlauf. Entscheidend ist, ob ein Kind
 * seiner eigenen Kurve ungefähr folgt, nicht wo es im Vergleich steht.
 */
import { WHO_LMS } from './growth-data.js';
import { daysBetween } from './dates.js';

export const INDICATORS = {
  weight: { label: 'Gewicht', unit: 'kg', field: 'weightKg', min: 0.5, max: 30, step: 0.01 },
  length: { label: 'Länge', unit: 'cm', field: 'lengthCm', min: 30, max: 120, step: 0.1 },
  head: { label: 'Kopfumfang', unit: 'cm', field: 'headCm', min: 20, max: 60, step: 0.1 },
};

/** Durchschnittliche Monatslänge, wie sie die WHO für die Umrechnung nutzt. */
const DAYS_PER_MONTH = 30.4375;
export const MAX_MONTHS = 24;

/** Wert bei z-Score [z] aus LMS (Cole-Methode). */
export function lmsValue([L, M, S], z) {
  return L === 0 ? M * Math.exp(S * z) : M * (1 + L * S * z) ** (1 / L);
}

function lmsAt(indicator, sex, months) {
  const table = WHO_LMS[indicator]?.[sex];
  if (!table) throw new Error(`Unbekannter Indikator oder Geschlecht: ${indicator}/${sex}`);
  const m = Math.min(Math.max(months, 0), MAX_MONTHS);
  const i = Math.min(Math.floor(m), MAX_MONTHS - 1);
  const t = m - i;
  return table[i].map((v, k) => v + (table[i + 1][k] - v) * t);
}

/** Unter- und Obergrenze des Bandes (±2 SD) für ein Alter in Monaten. */
export function bandAt(indicator, sex, months) {
  const lms = lmsAt(indicator, sex, months);
  return { low: lmsValue(lms, -2), high: lmsValue(lms, 2) };
}

/**
 * Alter für die Wachstumskurve in Monaten. Bei Frühgeborenen (vor der
 * 37. Schwangerschaftswoche, also mehr als 3 Wochen vor dem Termin) wird ab
 * Termin gerechnet (korrigiertes Alter), wie es in der Kinderheilkunde in den
 * ersten zwei Jahren üblich ist. Sonst zählt der Geburtstag.
 */
export function growthAgeMonths(profile, date) {
  const corrected = profile.dueDate && daysBetween(profile.birthDate, profile.dueDate) > 21;
  const ref = corrected ? profile.dueDate : profile.birthDate;
  return daysBetween(ref, date) / DAYS_PER_MONTH;
}

/** Messpunkte eines Indikators, chronologisch, nur innerhalb 0–24 Monate. */
export function series(profile, measurements, indicator) {
  const field = INDICATORS[indicator].field;
  return measurements
    .filter((m) => typeof m[field] === 'number')
    .map((m) => ({ date: m.date, months: growthAgeMonths(profile, m.date), value: m[field] }))
    .filter((p) => p.months >= 0 && p.months <= MAX_MONTHS)
    .sort((a, b) => a.date.localeCompare(b.date));
}

/**
 * Prüft Messwerte auf Tippfehler (z. B. Gramm statt Kilogramm). Liefert eine
 * Fehlermeldung oder `null`.
 */
export function validateMeasurement(m) {
  for (const def of Object.values(INDICATORS)) {
    const v = m[def.field];
    if (v == null) continue;
    if (typeof v !== 'number' || !Number.isFinite(v) || v < def.min || v > def.max) {
      return `${def.label} muss zwischen ${def.min} und ${def.max} ${def.unit} liegen.`;
    }
  }
  if (m.weightKg == null && m.lengthCm == null && m.headCm == null) {
    return 'Bitte mindestens einen Wert eintragen.';
  }
  return null;
}
