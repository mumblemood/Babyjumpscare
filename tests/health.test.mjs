import { test } from 'node:test';
import assert from 'node:assert/strict';
import { lmsValue, bandAt, growthAgeMonths, series, validateMeasurement } from '../src/growth.js';
import { WHO_LMS } from '../src/growth-data.js';
import { addMonths } from '../src/dates.js';
import { uSchedule, vaccinationSchedule, rsvAdvice, isPreterm, POISON_CENTERS, ILLNESSES, telHref } from '../src/health.js';

test('WHO-Tabellen: bekannte Medianwerte', () => {
  assert.equal(WHO_LMS.weight.male[0][1], 3.3464);
  assert.equal(WHO_LMS.weight.female[0][1], 3.2322);
  assert.equal(WHO_LMS.length.male[24][1], 87.8161);
  for (const ind of ['weight', 'length', 'head']) {
    for (const sex of ['female', 'male']) assert.equal(WHO_LMS[ind][sex].length, 25);
  }
});

test('LMS-Band entspricht den WHO-z-Score-Tabellen', () => {
  // WHO wfa boys 0 Monate: -2 SD = 2.5 kg, +2 SD = 4.4 kg (gerundet)
  const b = bandAt('weight', 'male', 0);
  assert.equal(b.low.toFixed(1), '2.5');
  assert.equal(b.high.toFixed(1), '4.4');
  // WHO lhfa boys 24 Monate: -2 SD = 81.7, +2 SD = 93.9
  const l = bandAt('length', 'male', 24);
  assert.equal(l.low.toFixed(1), '81.7');
  assert.equal(l.high.toFixed(1), '93.9');
  assert.equal(lmsValue([1, 50, 0.04], 0), 50);
  assert.ok(Math.abs(lmsValue([0, 10, 0.1], 1) - 10 * Math.exp(0.1)) < 1e-9);
});

test('Wachstumsalter: korrigiert bei Frühgeborenen, sonst ab Geburt', () => {
  assert.equal(growthAgeMonths({ birthDate: '2026-01-01' }, '2026-01-01'), 0);
  assert.ok(growthAgeMonths({ birthDate: '2026-01-01', dueDate: '2026-02-01' }, '2026-02-01') === 0);
  // Nur wenige Tage zu früh: ab Geburt
  assert.equal(growthAgeMonths({ birthDate: '2026-01-01', dueDate: '2026-01-09' }, '2026-01-01'), 0);
  // Übertragen: ab Geburt
  assert.equal(growthAgeMonths({ birthDate: '2026-02-01', dueDate: '2026-01-25' }, '2026-02-01'), 0);
});

test('Messreihe und Plausibilitätsprüfung', () => {
  const p = { birthDate: '2026-01-01' };
  const s = series(p, [{ date: '2026-03-01', weightKg: 5 }, { date: '2026-02-01', weightKg: 4.1, lengthCm: 54 }], 'weight');
  assert.deepEqual(s.map((x) => x.value), [4.1, 5]);
  assert.equal(validateMeasurement({ date: 'x', weightKg: 4200 }) !== null, true);
  assert.equal(validateMeasurement({ date: 'x' }) !== null, true);
  assert.equal(validateMeasurement({ date: 'x', lengthCm: 60 }), null);
});

test('addMonths begrenzt auf Monatsende', () => {
  assert.equal(addMonths('2026-01-31', 1), '2026-02-28');
  assert.equal(addMonths('2026-11-15', 3), '2027-02-15');
});

test('U-Untersuchungen ab Geburt', () => {
  const u = uSchedule('2026-01-01', '2026-01-25');
  const byId = Object.fromEntries(u.map((x) => [x.id, x]));
  assert.deepEqual([byId.U2.start, byId.U2.end], ['2026-01-03', '2026-01-10']);
  assert.deepEqual([byId.U3.start, byId.U3.end], ['2026-01-22', '2026-02-04']);
  assert.deepEqual([byId.U4.start, byId.U4.end], ['2026-03-01', '2026-04-30']);
  assert.deepEqual([byId.U6.start, byId.U6.end], ['2026-10-01', '2026-12-31']);
  assert.equal(byId.U2.state, 'past');
  assert.equal(byId.U3.state, 'now');
  assert.equal(byId.U4.state, 'later');
  assert.equal(u.length, 10);
});

test('Impfkalender: Frühgeborenen-Dosis nur bei Frühgeburt', () => {
  const term = vaccinationSchedule({ birthDate: '2026-01-01', dueDate: '2026-01-05' }, '2026-01-02');
  const pre = vaccinationSchedule({ birthDate: '2026-01-01', dueDate: '2026-02-01' }, '2026-01-02');
  assert.equal(pre.length, term.length + 1);
  assert.ok(isPreterm({ birthDate: '2026-01-01', dueDate: '2026-01-23' }));
  assert.ok(!isPreterm({ birthDate: '2026-01-01', dueDate: '2026-01-22' }));
  assert.equal(term.find((v) => v.at.months === 2).date, '2026-03-01');
  assert.ok(!JSON.stringify(term).includes('Meningokokken C'));
});

test('RSV-Hinweis nach Geburtsmonat', () => {
  assert.match(rsvAdvice('2026-11-03'), /bald nach der Geburt/);
  assert.match(rsvAdvice('2026-06-03'), /September bis November 2026/);
});

test('Notfall und Krankheiten vollständig', () => {
  assert.equal(POISON_CENTERS.length, 7);
  assert.equal(telHref('030 19240'), 'tel:03019240');
  for (const i of ILLNESSES) {
    for (const k of ['name', 'summary', 'source']) assert.ok(i[k], `${i.id}.${k}`);
    for (const k of ['signs', 'help', 'doctor', 'emergency']) assert.ok(Array.isArray(i[k]), `${i.id}.${k}`);
    assert.ok(!/Perzentil|%/.test(JSON.stringify(i)));
  }
});
