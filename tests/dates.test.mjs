import { test } from 'node:test';
import assert from 'node:assert/strict';
import { addDays, daysBetween, isIsoDate, ageInfo, leapWindow, orientation, phaseState, referenceDate } from '../src/dates.js';
import { LEAPS, FUZZ_DAYS } from '../src/leaps.js';

test('isIsoDate erkennt echte Kalenderdaten', () => {
  assert.ok(isIsoDate('2024-02-29'));
  assert.ok(!isIsoDate('2023-02-29'));
  assert.ok(!isIsoDate('2024-2-1'));
  assert.ok(!isIsoDate(null));
});

test('Datumsrechnung ist unabhängig von der Zeitumstellung', () => {
  assert.equal(addDays('2026-03-28', 2), '2026-03-30');
  assert.equal(daysBetween('2026-10-24', '2026-10-26'), 2);
  assert.equal(addDays('2026-12-31', 1), '2027-01-01');
});

test('Bezugsdatum ist der errechnete Termin, wenn vorhanden', () => {
  assert.equal(referenceDate({ birthDate: '2026-01-01' }), '2026-01-01');
  assert.equal(referenceDate({ birthDate: '2026-01-01', dueDate: '2026-01-22' }), '2026-01-22');
});

test('Alter und korrigiertes Alter', () => {
  const a = ageInfo({ birthDate: '2026-01-01', dueDate: '2026-01-22' }, '2026-03-01');
  assert.equal(a.days, 59);
  assert.equal(a.weeks, 8);
  assert.equal(a.restDays, 3);
  assert.equal(a.corrected.weeks, 5);
  assert.equal(a.corrected.offsetDays, -21);
  assert.equal(ageInfo({ birthDate: '2026-01-01', dueDate: '2026-01-01' }, '2026-03-01').corrected, null);
});

test('Fenster: Kern in Lebenswochen, weiter Rand drumherum', () => {
  const w = leapWindow(LEAPS[0], '2026-01-01');
  assert.equal(w.core.start, '2026-02-05'); // 5 * 7 Tage
  assert.equal(w.core.end, '2026-02-18'); // Ende Woche 6
  assert.equal(daysBetween(w.broad.start, w.core.start), FUZZ_DAYS);
  assert.equal(daysBetween(w.core.end, w.broad.end), FUZZ_DAYS);
});

test('Katalog ist chronologisch und ohne Prozentfelder', () => {
  for (let i = 1; i < LEAPS.length; i++) assert.ok(LEAPS[i].startWeek > LEAPS[i - 1].endWeek);
  for (const l of LEAPS) {
    assert.ok(l.startWeek <= l.endWeek);
    assert.ok(l.noticed.length > 0);
  }
});

test('Orientierung: mitten in Phase 1', () => {
  const o = orientation({ birthDate: '2026-01-01' }, '2026-02-10');
  assert.deepEqual(o.around.map((i) => i.leap.id), ['leap-1']);
  assert.equal(o.next.leap.id, 'leap-2');
  assert.equal(o.pastCount, 0);
});

test('Orientierung: Frühgeborenes rechnet ab Termin', () => {
  const o = orientation({ birthDate: '2026-01-01', dueDate: '2026-02-12' }, '2026-02-10');
  assert.equal(o.around.length, 0);
  assert.equal(o.next.leap.id, 'leap-1');
});

test('Orientierung: Ränder dürfen sich überlappen', () => {
  // Phase 2 endet Woche 10 (+7 Tage), Phase 3 beginnt Woche 12 (-7 Tage).
  const o = orientation({ birthDate: '2026-01-01' }, addDays('2026-01-01', 11 * 7 + 2));
  assert.deepEqual(o.around.map((i) => i.leap.id), ['leap-2', 'leap-3']);
});

test('Orientierung: nach allen Phasen', () => {
  const o = orientation({ birthDate: '2024-01-01' }, '2026-01-01');
  assert.ok(o.finished);
  assert.equal(o.next, null);
});

test('phaseState', () => {
  const w = leapWindow(LEAPS[0], '2026-01-01');
  assert.equal(phaseState(w, '2026-01-02'), 'later');
  assert.equal(phaseState(w, w.broad.start), 'around');
  assert.equal(phaseState(w, w.broad.end), 'around');
  assert.equal(phaseState(w, addDays(w.broad.end, 1)), 'past');
});

test('Jede Phase hat ausführliche Texte, Tipps und Spielideen', async () => {
  const { LEAP_DETAILS } = await import('../src/leap-details.js');
  assert.deepEqual(Object.keys(LEAP_DETAILS).sort(), LEAPS.map((l) => l.id).sort());
  for (const [id, d] of Object.entries(LEAP_DETAILS)) {
    for (const key of ['description', 'experiences', 'support', 'play']) {
      assert.ok(Array.isArray(d[key]) && d[key].length >= 2, `${id}.${key}`);
    }
    // Keine Prozent- oder Vergleichssprache
    const text = JSON.stringify(d);
    assert.ok(!/%|Prozent|sollte jetzt|im Vergleich/.test(text), id);
  }
});
