/**
 * Vorsorge, Impfungen, Notfall und häufige Kinderkrankheiten.
 *
 * Alle Inhalte stammen aus offiziellen deutschen Quellen (siehe
 * docs/QUELLEN.md, Abschnitt „Gesundheit“) und sind vorsichtig
 * zusammengefasst. Sie ersetzen keine ärztliche Beratung. Bei Änderungen der
 * Empfehlungen (STIKO jährlich im Januar) hier und in QUELLEN.md anpassen.
 */
import { addDays, addMonths, daysBetween } from './dates.js';

export const HEALTH_DISCLAIMER =
  'Diese Informationen ersetzen keine ärztliche Beratung. Im Zweifel lieber einmal mehr in der Kinderarztpraxis anrufen.';

/* ---------- U-Untersuchungen ---------- */

/**
 * Zeiträume laut Bundesgesundheitsministerium (Kinder-Richtlinie des G-BA).
 * Gerechnet ab dem tatsächlichen Geburtstag, nicht ab dem Termin.
 * `from`/`to` als Tage oder Monate nach der Geburt, `to` inklusive.
 */
export const U_EXAMS = [
  { id: 'U1', when: 'direkt nach der Geburt', from: { days: 0 }, to: { days: 0 } },
  { id: 'U2', when: '3. bis 10. Lebenstag', from: { days: 2 }, to: { days: 9 } },
  { id: 'U3', when: '4. bis 5. Lebenswoche', from: { days: 21 }, to: { days: 34 } },
  { id: 'U4', when: '3. bis 4. Lebensmonat', from: { months: 2 }, to: { months: 4, minusDay: true } },
  { id: 'U5', when: '6. bis 7. Lebensmonat', from: { months: 5 }, to: { months: 7, minusDay: true } },
  { id: 'U6', when: '10. bis 12. Lebensmonat', from: { months: 9 }, to: { months: 12, minusDay: true } },
  { id: 'U7', when: '21. bis 24. Lebensmonat', from: { months: 20 }, to: { months: 24, minusDay: true } },
  { id: 'U7a', when: '34. bis 36. Lebensmonat', from: { months: 33 }, to: { months: 36, minusDay: true } },
  { id: 'U8', when: '46. bis 48. Lebensmonat', from: { months: 45 }, to: { months: 48, minusDay: true } },
  { id: 'U9', when: '60. bis 64. Lebensmonat', from: { months: 59 }, to: { months: 64, minusDay: true } },
];

function offset(birthDate, spec) {
  if (spec.days != null) return addDays(birthDate, spec.days);
  const d = addMonths(birthDate, spec.months);
  return spec.minusDay ? addDays(d, -1) : d;
}

/** U-Untersuchungen mit konkreten Daten und Status relativ zu heute. */
export function uSchedule(birthDate, today) {
  return U_EXAMS.map((u) => {
    const start = offset(birthDate, u.from);
    const end = offset(birthDate, u.to);
    const state = daysBetween(end, today) > 0 ? 'past' : daysBetween(start, today) >= 0 ? 'now' : 'later';
    return { ...u, start, end, state };
  });
}

/* ---------- Impfungen ---------- */

/**
 * Standardimpfungen für Säuglinge und Kleinkinder nach STIKO-Impfkalender
 * 2026 (Epidemiologisches Bulletin 4/2026). Seit 2026 entfällt die
 * MenC-Impfung mit 12 Monaten.
 */
export const VACCINATIONS = [
  {
    at: { weeks: 6 },
    label: 'ab 6 Wochen',
    items: [
      'Rotaviren: Schluckimpfung, je nach Impfstoff 2 oder 3 Dosen im Abstand von mindestens 4 Wochen. Die Serie muss früh beginnen und bis zur 24. bzw. 32. Lebenswoche abgeschlossen sein.',
    ],
  },
  {
    at: { months: 2 },
    label: 'mit 2 Monaten',
    items: [
      '6-fach-Impfung: Tetanus, Diphtherie, Keuchhusten, Hib, Kinderlähmung, Hepatitis B',
      'Pneumokokken',
      'Meningokokken B',
    ],
  },
  {
    at: { months: 3 },
    label: 'mit 3 Monaten, nur bei Frühgeborenen',
    pretermOnly: true,
    items: ['Zusätzliche Dosis 6-fach-Impfung und Pneumokokken für Kinder, die vor der 37. Schwangerschaftswoche geboren wurden'],
  },
  {
    at: { months: 4 },
    label: 'mit 4 Monaten',
    items: ['6-fach-Impfung', 'Pneumokokken', 'Meningokokken B'],
  },
  {
    at: { months: 11 },
    label: 'mit 11 Monaten',
    items: ['6-fach-Impfung', 'Pneumokokken', 'Masern, Mumps, Röteln (1. Dosis)', 'Windpocken (1. Dosis)'],
  },
  {
    at: { months: 12 },
    label: 'mit 12 Monaten',
    items: ['Meningokokken B (3. Dosis)'],
  },
  {
    at: { months: 15 },
    label: 'mit 15 Monaten',
    items: ['Masern, Mumps, Röteln (2. Dosis)', 'Windpocken (2. Dosis)'],
  },
  {
    at: { months: 60 },
    label: 'mit 5 bis 6 Jahren',
    items: ['Auffrischung Tetanus, Diphtherie, Keuchhusten'],
  },
];

/**
 * RSV-Prophylaxe (Antikörper, keine Impfung im engeren Sinn), STIKO:
 * Geboren Oktober bis März: möglichst bald nach der Geburt, idealerweise vor
 * Entlassung oder bei der U2. Geboren April bis September: im Herbst vor der
 * ersten RSV-Saison (September bis November).
 */
export function rsvAdvice(birthDate) {
  const [y, m] = birthDate.split('-').map(Number);
  if (m >= 10 || m <= 3) {
    return 'RSV-Schutz (Antikörper): Bei Geburt zwischen Oktober und März möglichst bald nach der Geburt, idealerweise noch in der Geburtsklinik oder bei der U2.';
  }
  return `RSV-Schutz (Antikörper): Bei Geburt zwischen April und September im Herbst vor der ersten RSV-Saison, also etwa September bis November ${y}.`;
}

export function isPreterm(profile) {
  // Vor der 37. SSW heißt: mehr als 3 Wochen vor dem errechneten Termin (40 SSW).
  return !!profile.dueDate && daysBetween(profile.birthDate, profile.dueDate) > 21;
}

/** Impftermine mit Datum ab Geburt. */
export function vaccinationSchedule(profile, today) {
  return VACCINATIONS.filter((v) => !v.pretermOnly || isPreterm(profile)).map((v) => {
    const date = v.at.weeks != null ? addDays(profile.birthDate, v.at.weeks * 7) : addMonths(profile.birthDate, v.at.months);
    return { ...v, date, past: daysBetween(date, today) > 30 };
  });
}

/* ---------- Notfall ---------- */

/** Giftinformationszentren laut Bundesinstitut für Risikobewertung (BfR). */
export const POISON_CENTERS = [
  { id: 'berlin', city: 'Berlin', region: 'Berlin, Brandenburg', phone: '030 19240' },
  { id: 'bonn', city: 'Bonn', region: 'Nordrhein-Westfalen', phone: '0228 19240' },
  { id: 'erfurt', city: 'Erfurt', region: 'Mecklenburg-Vorpommern, Sachsen, Sachsen-Anhalt, Thüringen', phone: '0361 730730' },
  { id: 'freiburg', city: 'Freiburg', region: 'Baden-Württemberg', phone: '0761 19240' },
  { id: 'goettingen', city: 'Göttingen', region: 'Bremen, Hamburg, Niedersachsen, Schleswig-Holstein', phone: '0551 19240' },
  { id: 'mainz', city: 'Mainz', region: 'Rheinland-Pfalz, Hessen, Saarland', phone: '06131 19240' },
  { id: 'muenchen', city: 'München', region: 'Bayern', phone: '089 19240' },
];

export function telHref(phone) {
  return `tel:${phone.replace(/[^\d+]/g, '')}`;
}

/** Fieber: Faustregeln nach der Elternleitlinie Fieber (DGKJ u. a., 2024). */
export const FEVER = {
  definition:
    'Fieber beginnt bei 38,5 °C. Bei Babys unter 3 Monaten gilt schon 38,0 °C als Fieber. Bei Babys am genauesten im Po gemessen, mit einem digitalen Thermometer.',
  doctor: [
    'Baby unter 3 Monaten mit 38,0 °C oder mehr: sofort ärztlich abklären lassen.',
    'Fieber länger als 3 Tage.',
    'Wenn du unsicher bist oder dir große Sorgen machst.',
  ],
  warning: [
    'Sehr schläfrig, schwer weckbar, verwirrt oder reagiert kaum',
    'Schrilles, ungewöhnliches Schreien oder starke Schmerzen',
    'Berührungsempfindlich, will nicht angefasst werden',
    'Hautausschlag mit Punkten, die beim Draufdrücken (z. B. mit einem Glas) nicht verblassen',
    'Sehr schnelle Atmung oder Atemnot',
    'Trinkt kaum, keine nasse Windel über viele Stunden',
    'Wirkt insgesamt schwer krank',
  ],
  care: [
    'Viel zu trinken anbieten, Baby öfter anlegen oder Fläschchen geben.',
    'Ruhe, Nähe, Schlaf. Kleidung nach Gefühl, nicht künstlich kühlen, wenn es dem Kind unangenehm ist.',
    'Fiebersenkende Mittel sind meist nicht nötig. Sie helfen gegen Schmerzen und Unwohlsein. Ibuprofen erst ab 3 Monaten. Dosis immer nach Gewicht laut Beipackzettel oder Praxis.',
  ],
};

/* ---------- Kinderkrankheiten ---------- */

/**
 * Häufige Erkrankungen im Baby- und Kleinkindalter. `emergency` = sofort 112,
 * `doctor` = zeitnah Praxis oder 116117.
 */
export const ILLNESSES = [
  {
    id: 'cold',
    name: 'Erkältung und RSV',
    summary: 'Schnupfen, Husten und leichtes Fieber sind bei Babys sehr häufig und meist harmlos. RSV kann bei jungen Säuglingen aber schwer verlaufen.',
    signs: ['Schnupfen, verstopfte Nase', 'Husten', 'leichtes Fieber', 'trinkt schlechter, weil die Nase zu ist'],
    help: ['Oft kleine Mengen trinken lassen', 'Nase frei halten; welche Nasentropfen für Babys passen, in Apotheke oder Praxis fragen', 'Ruhe und Nähe, Kita oder Krabbelgruppe meiden'],
    doctor: ['Beschwerden werden schlechter statt besser', 'Baby unter 3 Monaten mit Fieber ab 38,0 °C', 'trinkt deutlich weniger als sonst'],
    emergency: ['Atemnot: sehr schnelles Atmen, Nasenflügeln, Einziehungen zwischen den Rippen', 'Atempausen oder bläuliche Lippen'],
    source: 'gesund.bund.de / Bundesgesundheitsministerium (RSV), Elternleitlinie Fieber',
  },
  {
    id: 'gastro',
    name: 'Magen-Darm-Infekt',
    summary: 'Durchfall und Erbrechen gehen meist nach wenigen Tagen vorbei. Wichtig ist, dass das Kind genug Flüssigkeit bekommt, denn Babys trocknen schneller aus.',
    signs: ['Erbrechen', 'wässriger Durchfall', 'manchmal Fieber und Bauchschmerzen'],
    help: [
      'Gestillte Babys weiter stillen, bei Erbrechen lieber öfter und kürzer anlegen',
      'Nicht gestillte Babys: Elektrolytlösung aus der Apotheke, löffelweise oder mit einer kleinen Spritze',
      'Keine Mittel gegen Durchfall ohne ärztlichen Rat',
    ],
    doctor: [
      'Erbrechen bei Neugeborenen',
      'Erbrechen länger als 24 Stunden',
      'verweigert mehrere Stunden Essen und Trinken',
      'Zeichen von Austrocknung: trockener Mund, keine Tränen, keine nasse Windel über 4 bis 6 Stunden',
      'Baby mit Fieber',
    ],
    emergency: ['grünes oder blutiges Erbrechen', 'sehr schläfrig, reagiert kaum'],
    source: 'Kinderärzte im Netz (BVKJ), Magen-Darm-Infektion',
  },
  {
    id: 'croup',
    name: 'Pseudokrupp',
    summary: 'Bellender Husten, oft nachts, meist bei Kindern zwischen 6 Monaten und 3 Jahren. Sieht beängstigend aus, geht aber meist in 1 bis 2 Tagen von selbst vorbei.',
    signs: ['bellender Husten', 'pfeifendes Geräusch beim Einatmen', 'Heiserkeit', 'oft nach einigen Tagen Erkältung'],
    help: ['Ruhig bleiben und das Kind beruhigen, Angst verstärkt die Atemnot', 'frische, kühle Luft, z. B. am offenen Fenster'],
    doctor: ['Beschwerden belasten das Kind stark oder werden nicht besser'],
    emergency: ['ausgeprägte Atemnot', 'Haut zwischen den Rippen zieht sich bei jedem Atemzug sichtbar ein'],
    source: 'gesund.bund.de, Pseudokrupp',
  },
  {
    id: 'otitis',
    name: 'Mittelohrentzündung',
    summary: 'Häufig nach einer Erkältung. Heilt meist in zwei bis drei Tagen von selbst. Antibiotika sind oft nicht nötig.',
    signs: ['Fieber', 'unruhig, weint viel, schläft schlecht', 'fasst sich ans Ohr oder schüttelt den Kopf', 'manchmal Erbrechen'],
    help: ['Schmerzmittel wie Paracetamol oder Ibuprofen (ab 3 Monaten) nach Gewicht', 'viel Zuwendung'],
    doctor: ['Beschwerden stark oder länger anhaltend', 'Ausfluss aus dem Ohr', 'hört nach der Entzündung schlechter'],
    emergency: [],
    source: 'gesund.bund.de, Akute Mittelohrentzündung',
  },
  {
    id: 'roseola',
    name: 'Drei-Tage-Fieber',
    summary: 'Typisch bei Babys und Kleinkindern: drei bis fünf Tage hohes Fieber, danach ein blassroter Ausschlag. Mit dem Ausschlag ist das Schlimmste meist vorbei.',
    signs: ['hohes Fieber, oft über 39,5 °C', 'danach blassroter, nicht juckender Ausschlag an Bauch und Nacken'],
    help: ['viel trinken lassen', 'Ruhe und Nähe'],
    doctor: ['Kind verweigert das Trinken', 'Fieber bei Babys unter 3 Monaten'],
    emergency: ['Fieberkrampf zum ersten Mal oder länger als 5 Minuten'],
    source: 'gesund.bund.de, Drei-Tage-Fieber',
  },
  {
    id: 'hfmd',
    name: 'Hand-Fuß-Mund-Krankheit',
    summary: 'Sehr ansteckend, vor allem bei Kleinkindern, meist harmlos. Die Bläschen im Mund können beim Trinken weh tun.',
    signs: ['Fieber und Halsweh zu Beginn', 'schmerzhafte Bläschen im Mund', 'Ausschlag an Händen, Füßen und um den Mund'],
    help: ['ausreichend trinken, gern kühl', 'Schmerzmittel nach Gewicht, nie ASS (Aspirin) bei Kindern', 'Hände waschen, besonders beim Wickeln'],
    doctor: ['trinkt wenig oder nichts', 'Baby unter 6 Monaten', 'Beschwerden werden stärker'],
    emergency: ['Nackensteife, Krampfanfall, sehr benommen oder bewusstlos'],
    source: 'gesund.bund.de, Hand-Fuß-Mund-Krankheit',
  },
  {
    id: 'varicella',
    name: 'Windpocken',
    summary: 'Juckender Ausschlag mit Bläschen. Es gibt eine Impfung ab 11 Monaten. Für Neugeborene kann die Krankheit gefährlich sein.',
    signs: ['Fieber und Unwohlsein', 'rote Flecken, die zu juckenden Bläschen werden, erst an Gesicht und Rumpf'],
    help: [
      'Fingernägel kurz, bei Babys Baumwollfäustlinge',
      'weite, glatte Kleidung',
      'gegen Fieber Paracetamol, kein Ibuprofen bei Windpocken, nie ASS',
    ],
    doctor: ['schon bei Verdacht in der Praxis anrufen (vorher, wegen Ansteckung)', 'Neugeborene immer'],
    emergency: [],
    source: 'gesund.bund.de, Windpocken',
  },
  {
    id: 'febrile-seizure',
    name: 'Fieberkrampf',
    summary: 'Ein Krampfanfall bei Fieber. Sieht sehr bedrohlich aus, hört aber meist nach wenigen Minuten von selbst auf und hinterlässt in der Regel keine Schäden.',
    signs: ['Zuckungen an Armen und Beinen', 'Augen verdreht, nicht ansprechbar', 'blaue Lippen'],
    help: ['Kind nicht festhalten, sondern vor Verletzungen schützen', 'ruhig bleiben und die Dauer im Blick behalten'],
    doctor: ['nach jedem ersten Fieberkrampf ärztlich vorstellen'],
    emergency: ['erster Fieberkrampf', 'Krampf länger als 5 Minuten'],
    source: 'gesund.bund.de, Drei-Tage-Fieber; Elternleitlinie Fieber',
  },
];
