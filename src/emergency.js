/**
 * Erste Hilfe am Kind: Wiederbelebung und häufige Kindernotfälle.
 *
 * Eigene Formulierung, ausgerichtet an den Leitlinien des European
 * Resuscitation Council (ERC) 2025, deutsch vom German Resuscitation Council
 * (GRC). Ergänzt um deutsche Fachquellen für Verbrühung, Kopfverletzung und
 * Anaphylaxie. Quellen in docs/QUELLEN.md.
 *
 * Bewusst knapp: Im Notfall zählt, dass die Schritte sofort lesbar sind.
 */

/** Wiederbelebung bei Baby und Kind für Laien (ERC/GRC 2025). */
export const CPR = {
  title: 'Wiederbeleben bei Baby und Kind',
  steps: [
    'Ansprechen und sanft berühren. Reagiert das Kind nicht: laut um Hilfe rufen.',
    '112 anrufen und das Handy auf Lautsprecher stellen. Ist jemand da, ruft diese Person an und holt einen Defibrillator (AED).',
    'Atemwege frei machen. Baby: Kopf gerade lassen, Kinn leicht anheben. Kind: Kopf leicht nach hinten neigen, Kinn anheben.',
    'Atmung prüfen: höchstens 10 Sekunden sehen, hören, fühlen.',
    'Atmet das Kind nicht normal: 5 Mal beatmen. Baby: Mund über Mund und Nase. Kind: Mund zu Mund, Nase zuhalten.',
    'Dann 15 Mal drücken und 2 Mal beatmen, immer im Wechsel. Nicht aufhören, bis Hilfe übernimmt oder das Kind normal atmet.',
  ],
  key: [
    'Fest und tief drücken: mindestens ein Drittel der Brustkorbhöhe, beim Baby etwa 4 cm, beim Kind etwa 5 cm.',
    'Schnell drücken: 100 bis 120 Mal pro Minute.',
    'Wer nur 30:2 gelernt hat, macht 30:2. Wer nicht beatmen kann oder will, drückt einfach durch. Alles ist besser als nichts.',
  ],
  details: [
    'Baby: Brustkorb mit beiden Händen umfassen und mit beiden Daumen auf die untere Hälfte des Brustbeins drücken.',
    'Kind: mit dem Handballen einer Hand, bei größeren Kindern mit beiden Händen, auf die untere Hälfte des Brustbeins drücken.',
    'Nach jedem Drücken den Brustkorb ganz zurückkommen lassen.',
    'Defibrillator: einschalten und den Ansagen folgen. Bei kleinen Kindern eine Elektrode vorn auf die Brust und eine auf den Rücken kleben; einen Kindermodus nutzen, wenn das Gerät einen hat.',
    'Atmet das Kind wieder normal, ist aber nicht wach: in die stabile Seitenlage bringen und die Atmung weiter beobachten.',
    'Erwachsene: 30 Mal drücken, 2 Mal beatmen.',
    'Ein Kurs „Erste Hilfe am Kind“ macht diese Schritte viel vertrauter.',
  ],
  source: 'ERC-Leitlinien 2025, Lebensrettende Maßnahmen bei Kindern (deutsch: German Resuscitation Council)',
};

/**
 * Kindernotfälle. Jeder Eintrag: wann sofort 112 (`call`), was jetzt zu tun ist
 * (`steps`), Ergänzendes hinter „mehr…“ (`notes`) und die Quelle.
 */
export const EMERGENCIES = [
  {
    id: 'choking',
    name: 'Verschlucken',
    call: ['das Kind kann nicht mehr husten, schreien oder sprechen', 'es wird bewusstlos'],
    steps: [
      'Hustet das Kind kräftig: zum Husten ermutigen, nicht klopfen.',
      'Hustet es nicht mehr wirksam: 112 rufen (lassen).',
      'Baby: bäuchlings auf deinen Unterarm, Kopf tiefer als der Brustkorb, Kiefer stützen. Bis zu 5 kräftige Schläge zwischen die Schulterblätter.',
      'Hilft das nicht: Baby auf den Rücken drehen, Kopf weiter tief, bis zu 5 Stöße mit beiden Daumen auf das Brustbein.',
      'Kind ab 1 Jahr: nach vorn beugen, bis zu 5 Schläge zwischen die Schulterblätter. Dann bis zu 5 Oberbauchstöße: von hinten umfassen, Faust zwischen Nabel und Brustbeinspitze, ruckartig nach innen und oben ziehen.',
      'Abwechselnd wiederholen, bis das Kind wieder hustet, schreit oder atmet.',
      'Wird das Kind bewusstlos: Wiederbelebung beginnen, mit 5 Beatmungen.',
    ],
    notes: [
      'Nicht blind mit dem Finger im Mund suchen. Nur herausholen, was du klar siehst.',
      'Nach Oberbauchstößen oder wenn der Husten anhält, das Kind immer ärztlich untersuchen lassen.',
    ],
    source: 'ERC-Leitlinien 2025, Lebensrettende Maßnahmen bei Kindern',
  },
  {
    id: 'head',
    name: 'Sturz auf den Kopf',
    call: ['das Kind ist bewusstlos, auch nur kurz', 'es krampft'],
    steps: [
      'Kind beruhigen und genau beobachten.',
      'Einmal Erbrechen direkt nach dem Schreck kann vorkommen.',
      'In den nächsten 48 Stunden sollte ein Erwachsener in der Nähe sein und auf Warnzeichen achten.',
    ],
    doctorTitle: 'Sofort in die Kinderklinik oder ärztlich vorstellen bei',
    doctor: [
      'wiederholtem oder zunehmendem Erbrechen',
      'Schläfrigkeit, Schlappheit, Teilnahmslosigkeit',
      'ungewöhnlichem Verhalten oder Verwirrtheit',
      'Zuckungen an Armen oder Beinen',
      'schlimmer werdenden Kopfschmerzen oder Sehstörungen',
      'Schreien, ohne sich beruhigen zu lassen',
    ],
    notes: [
      'Du kennst dein Kind am besten. Wirkt es anders als sonst, lieber einmal mehr ärztlich anschauen lassen, bei Babys erst recht.',
    ],
    source: 'Universitätsmedizin Mainz, Kinderchirurgie: Verhaltensregeln nach Schädel-Hirn-Trauma',
  },
  {
    id: 'burn',
    name: 'Verbrennung, Verbrühung',
    call: ['bei jeder Verbrühung oder Verbrennung: Ruhe bewahren und anrufen'],
    steps: [
      'Verbrühung: nasse Kleidung sofort ausziehen, auch die Windel.',
      'Verbrennung: eingebrannte Kleidung nicht abziehen.',
      'Kleine Stellen etwa 10 Minuten mit handwarmem Wasser (um 20 °C) kühlen.',
      'Große Flächen, vor allem bei Babys, nicht kühlen: Das Kind kühlt sonst aus.',
      'Danach das Kind warm halten, z. B. zudecken.',
    ],
    notes: ['Kein Eis, keine kalte Dusche, keine Hausmittel wie Mehl, Butter oder Zahnpasta auf die Wunde.'],
    source: 'Paulinchen e. V., Initiative für brandverletzte Kinder (2026)',
  },
  {
    id: 'seizure',
    name: 'Fieberkrampf',
    call: ['beim ersten Fieberkrampf', 'wenn der Krampf länger als 5 Minuten dauert', 'wenn das Kind danach schlecht atmet oder nicht richtig wach wird'],
    steps: [
      'Ruhe bewahren und auf die Uhr schauen.',
      'Kind nicht festhalten und nichts in den Mund stecken.',
      'Vor Verletzungen schützen: harte Gegenstände weg, weich unterlegen.',
      'Nach dem Krampf: Atmet das Kind, ist aber noch nicht wach, in die stabile Seitenlage bringen und beobachten.',
    ],
    notes: ['Ein Fieberkrampf sieht bedrohlich aus, hört aber meist nach wenigen Minuten von selbst auf.'],
    source: 'Elternleitlinie Fieber (DGKJ u. a., 2024); ERC-Leitlinien 2025, Erste Hilfe',
  },
  {
    id: 'allergy',
    name: 'Allergische Reaktion',
    call: [
      'Atemnot, Heiserkeit, pfeifende Atmung',
      'Schwellung im Gesicht, an Lippen oder Zunge',
      'Blässe, Schwäche, Benommenheit oder Bewusstlosigkeit',
    ],
    steps: [
      'Auslöser entfernen, z. B. Essensreste aus dem Mund, Stachel abstreifen.',
      'Ist ein Adrenalin-Autoinjektor verordnet: in den seitlichen Oberschenkel geben. Im Zweifel geben.',
      'Bei Atemnot hinsetzen, bei Kreislaufproblemen hinlegen, bei Bewusstlosigkeit stabile Seitenlage.',
      'Nur Hautausschlag ohne weitere Beschwerden: Stellen kühlen, Kind beobachten, ärztlich abklären lassen.',
    ],
    notes: ['Wenn ein Notfallset verordnet ist, gehört der Notfallplan dazu. Ihn griffbereit halten.'],
    source: 'Deutscher Allergie- und Asthmabund (DAAB): Anaphylaxie-Notfallplan',
  },
  {
    id: 'croup',
    name: 'Pseudokrupp-Anfall',
    call: [
      'deutliche Atemnot, die Haut zwischen den Rippen zieht sich ein',
      'bläuliche Lippen, große Unruhe oder Erschöpfung',
    ],
    steps: [
      'Ruhig bleiben und das Kind beruhigen. Angst verstärkt die Atemnot.',
      'Aufrecht auf den Arm nehmen.',
      'Frische, kühle Luft, z. B. am offenen Fenster.',
      'Hat die Kinderarztpraxis ein Notfallmedikament verordnet: wie besprochen geben.',
    ],
    notes: ['Belastet der Anfall das Kind stark oder wird es nicht besser: ärztlich vorstellen.'],
    source: 'gesund.bund.de, Pseudokrupp',
  },
];
