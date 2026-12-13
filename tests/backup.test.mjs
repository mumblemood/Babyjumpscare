import { test } from 'node:test';
import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { mkdtempSync, readFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { buildBackup, parseBackupText, parseBackupFile, BackupError } from '../src/backup.js';

const TODAY = '2026-12-13';
const enc = (s) => new TextEncoder().encode(s);

const android = {
  format: 'baby-leap-tracker-backup',
  version: 2,
  exportedAt: '2026-12-02T12:00:00Z',
  profile: { babyName: 'Merle', birthDate: '2026-01-01' },
  checkIns: [
    { date: '2026-02-23', signs: ['clinginess', 'sleep'], note: 'Abends unruhig', photoFileName: 'a.jpg' },
    { date: '2026-02-24', signs: [], note: '' },
  ],
};

test('Rundreise Format 4', () => {
  const data = {
    profile: { babyName: 'Ida', birthDate: '2026-01-01', dueDate: '2026-01-10', sex: 'female' },
    settings: { diaryEnabled: true, doctorName: 'Dr. Beispiel', doctorPhone: '030 123456', poisonCenterId: 'berlin' },
    measurements: [{ date: '2026-02-01', weightKg: 4.2, lengthCm: 54, headCm: null }],
    entries: [
      { date: '2026-03-02', tags: ['calm'], note: 'schön', photo: 'data:image/jpeg;base64,AAAA' },
      { date: '2026-03-01', tags: [], note: '', photo: null },
    ],
  };
  const doc = buildBackup(data, { now: new Date('2026-12-13T10:00:00Z') });
  assert.equal(doc.version, 4);
  assert.equal(doc.entries[0].date, '2026-03-01');
  const back = parseBackupText(JSON.stringify(doc), TODAY);
  assert.deepEqual(back.profile, data.profile);
  assert.equal(back.entries[1].photo, 'data:image/jpeg;base64,AAAA');
  assert.deepEqual(back.settings, data.settings);
  assert.deepEqual(back.measurements, data.measurements);

  const noPhotos = buildBackup(data, { includePhotos: false });
  assert.ok(noPhotos.entries.every((e) => e.photo === null));
});

test('Android-JSON (Format 2) wird gelesen, fehlende Fotos gezählt', () => {
  const r = parseBackupText(JSON.stringify(android), TODAY);
  assert.equal(r.profile.dueDate, null);
  assert.deepEqual(r.measurements, []);
  assert.deepEqual(r.entries[0].tags, ['clinginess', 'sleep']);
  assert.equal(r.missingPhotos, 1);
  assert.equal(r.settings.diaryEnabled, true);
});

test('Android-ZIP mit Foto wird gelesen', async () => {
  const dir = mkdtempSync(join(tmpdir(), 'zip-'));
  const out = join(dir, 'b.zip');
  const py = `
import zipfile, sys, json
with zipfile.ZipFile(sys.argv[1], 'w', zipfile.ZIP_DEFLATED) as z:
    z.writestr('backup.json', sys.argv[2])
    z.writestr('photos/a.jpg', bytes([0xff, 0xd8, 0xff, 0xd9]))
`;
  execFileSync('python3', ['-I', '-c', py, out, JSON.stringify(android)]);
  const r = await parseBackupFile(new Uint8Array(readFileSync(out)), TODAY);
  assert.equal(r.missingPhotos, 0);
  assert.equal(r.entries[0].photo, 'data:image/jpeg;base64,/9j/2Q==');
});

test('Fehlerfälle werden abgelehnt', async () => {
  const bad = (doc) => assert.throws(() => parseBackupText(JSON.stringify(doc), TODAY), BackupError);
  assert.throws(() => parseBackupText('kein json', TODAY), BackupError);
  bad({ format: 'anders', version: 1 });
  bad({ ...android, version: 99 });
  bad({ ...android, profile: { birthDate: '2027-01-01' } });
  bad({ ...android, checkIns: [{ date: '2025-12-31', signs: [] }] });
  bad({ ...android, checkIns: [{ date: '2026-02-01', signs: ['xyz'] }] });
  bad({ ...android, checkIns: [{ date: '2026-02-01' }, { date: '2026-02-01' }] });
  bad({ format: 'baby-leap-tracker-backup', version: 3, profile: { birthDate: '2026-01-01' }, entries: [{ date: '2026-02-01', photo: 'javascript:alert(1)' }] });
  bad({ format: 'baby-leap-tracker-backup', version: 4, profile: { birthDate: '2026-01-01' }, measurements: [{ date: '2026-02-01', weightKg: 4200 }] });
  bad({ format: 'baby-leap-tracker-backup', version: 4, profile: { birthDate: '2026-01-01', sex: 'x' } });
  await assert.rejects(parseBackupFile(new Uint8Array(), TODAY), BackupError);
});
