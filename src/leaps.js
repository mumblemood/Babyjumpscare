/**
 * Katalog der Entwicklungsphasen („Sprünge“) in den ersten rund 20 Monaten.
 *
 * Herkunft der Zeitpunkte: Das Konzept und die Wochenangaben stammen aus dem
 * Elternratgeber „Oje, ich wachse!“ (Hetty van de Rijt, Frans X. Plooij;
 * englisch „The Wonder Weeks“). Die Autoren rechnen ausdrücklich ab dem
 * errechneten Geburtstermin, nicht ab dem Geburtstag:
 * https://thewonderweeks.com/faq/which-date-do-i-use-to-calculate-the-leaps/
 *
 * Wissenschaftlich ist das Modell umstritten: Die Ursprungsstudie umfasste
 * 15 Mutter-Kind-Paare; Nachuntersuchungen (u. a. de Weerth & van Geert 1998,
 * British Journal of Developmental Psychology) fanden die festen Zeitpunkte
 * nicht oder nur teilweise wieder. Deshalb zeigt die App die Fenster nur als
 * grobe Orientierung mit weichen Rändern ([FUZZ_DAYS]) und nie als Maßstab.
 * Details und Quellen: docs/QUELLEN.md
 *
 * `startWeek`/`endWeek` sind inklusive Lebenswochen ab dem Bezugsdatum
 * (Woche 0 = erste Woche). Die Texte sind eigene Formulierungen.
 */
export const LEAPS = [
  {
    id: 'leap-1',
    number: 1,
    theme: 'Empfindungen',
    startWeek: 5,
    endWeek: 6,
    summary:
      'Die Sinne werden wacher. Viele Babys nehmen jetzt mehr wahr als vorher und ' +
      'brauchen dafür mehr Nähe, um all das zu verarbeiten.',
    noticed: [
      'mehr Bedürfnis nach Körperkontakt',
      'unruhigerer Schlaf',
      'häufigeres Trinken',
      'schaut Gesichter und Licht länger an',
    ],
  },
  {
    id: 'leap-2',
    number: 2,
    theme: 'Muster',
    startWeek: 8,
    endWeek: 10,
    summary:
      'Kontraste, Gesichter und wiederkehrende Bewegungen werden spannend. ' +
      'Manche Babys reagieren in dieser Zeit empfindlicher auf Trubel.',
    noticed: [
      'fixiert Muster und Kontraste',
      'mehr Quengeln am Abend',
      'will viel getragen werden',
      'empfindlicher bei Geräuschen',
    ],
  },
  {
    id: 'leap-3',
    number: 3,
    theme: 'sanfte Übergänge',
    startWeek: 12,
    endWeek: 13,
    summary:
      'Bewegungen und Töne werden fließender wahrgenommen. Viel Neues auf einmal ' +
      'kann schnell zu viel werden – Ruhe und Nähe helfen.',
    noticed: [
      'verfolgt Bewegungen aufmerksamer',
      'probiert Arm- und Beinbewegungen aus',
      'schneller überreizt',
      'Appetit schwankt',
    ],
  },
  {
    id: 'leap-4',
    number: 4,
    theme: 'Ereignisse',
    startWeek: 15,
    endWeek: 20,
    summary:
      'Dinge passieren: fallen, rollen, klappern. Viele Babys wollen jetzt selbst ' +
      'etwas auslösen. Diese Phase ist oft länger als die vorherigen.',
    noticed: [
      'greift gezielter nach Dingen',
      'Schlaf wird unterbrochener',
      'Stimmung wechselt schneller',
      'will beschäftigt werden',
    ],
  },
  {
    id: 'leap-5',
    number: 5,
    theme: 'Beziehungen',
    startWeek: 23,
    endWeek: 27,
    summary:
      'Nähe und Entfernung werden spürbar: Wer ist da, wer geht weg? Fremdeln ist ' +
      'in dieser Zeit verbreitet und ein Zeichen enger Bindung.',
    noticed: [
      'fremdelt',
      'protestiert bei kurzen Trennungen',
      'wacht nachts öfter auf',
      'beruhigt sich vor allem bei Vertrauten',
    ],
  },
  {
    id: 'leap-6',
    number: 6,
    theme: 'Kategorien',
    startWeek: 34,
    endWeek: 38,
    summary:
      'Unterschiede werden interessant: weich und hart, groß und klein, bekannt ' +
      'und neu. Viele Kinder zeigen jetzt deutlicher, was sie wollen.',
    noticed: [
      'untersucht Dinge ausgiebig',
      'ahmt Geräusche oder Gesten nach',
      'braucht mehr Aufmerksamkeit',
      'zeigt Vorlieben deutlicher',
    ],
  },
  {
    id: 'leap-7',
    number: 7,
    theme: 'Reihenfolgen',
    startWeek: 42,
    endWeek: 47,
    summary:
      'Abläufe bekommen eine Ordnung: erst das, dann das. Stapeln, Einräumen, ' +
      'Nachmachen – und Frust, wenn es noch nicht klappt.',
    noticed: [
      'stapelt, sortiert, räumt ein',
      'ahmt Handgriffe nach',
      'mehr Frust bei Misserfolg',
      'Schlaf und Stimmung schwanken',
    ],
  },
  {
    id: 'leap-8',
    number: 8,
    theme: 'Programme',
    startWeek: 51,
    endWeek: 56,
    summary:
      'Alltagshandlungen werden nachgespielt: Anziehen, Kochen, Aufräumen. Vieles ' +
      'klappt schon, manches noch nicht – beides gehört dazu.',
    noticed: [
      'spielt Alltagsabläufe nach',
      'will mehr selbst machen',
      'ist frustriert, wenn etwas misslingt',
      'sucht wieder mehr Nähe',
    ],
  },
  {
    id: 'leap-9',
    number: 9,
    theme: 'Prinzipien',
    startWeek: 60,
    endWeek: 65,
    summary:
      'Regeln und Grenzen werden ausgetestet. Das Kind probiert, wie die Welt ' +
      'funktioniert, und braucht dabei viel Sicherheit.',
    noticed: [
      'testet Grenzen aus',
      'eigensinnige Momente',
      'Sprache und Nachahmen werden wichtiger',
      'Schlaf kann unruhiger sein',
    ],
  },
  {
    id: 'leap-10',
    number: 10,
    theme: 'Systeme',
    startWeek: 71,
    endWeek: 76,
    summary:
      'Das Kind entdeckt, dass Dinge zusammengehören: Familie, Zuhause, eigene ' +
      'Vorstellungen. Ein starkes „Ich“ und viel Gefühl liegen nah beieinander.',
    noticed: [
      'will Dinge auf seine Art',
      'spielt mit mehr Fantasie',
      'Gefühle schwanken stark',
      'braucht Rückhalt und Geduld',
    ],
  },
];

/**
 * Weicher Rand um jedes Fenster in Tagen. Die Fenster werden um diese Spanne
 * nach vorne und hinten erweitert, weil Kinder unterschiedlich sind und die
 * Wochenangaben selbst nur grob belegt sind.
 */
export const FUZZ_DAYS = 7;

/** Länge des Zeitstrahls in Wochen (Ende der letzten Phase plus Rand). */
export const TIMELINE_WEEKS = 80;
