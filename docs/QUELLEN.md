# Quellen und Belastbarkeit der Phasen-Zeitpunkte

Stand: Dezember 2026

## Woher die Zeitpunkte stammen

Die zehn Phasen und ihre Wochenangaben stammen aus dem Elternratgeber
**„Oje, ich wachse!“** von Hetty van de Rijt und Frans X. Plooij (Original
„Oei, ik groei!“, 1992; englisch „The Wonder Weeks“). Die Namen der Phasen
(„Welt der Empfindungen“, „… der Muster“ usw.) sind die Themen aus diesem Buch;
die Beschreibungen in der App sind eigene, bewusst vorsichtige Formulierungen.

Wichtig für die Berechnung: Die Autoren rechnen **ab dem errechneten
Geburtstermin**, nicht ab dem Geburtstag („you must use the due date … and not
the date of birth“):
<https://thewonderweeks.com/faq/which-date-do-i-use-to-calculate-the-leaps/>

Die bisherige Android-App rechnete ab dem Geburtstag. Bei einem Kind, das zwei
Wochen vor dem Termin geboren wurde, lagen alle Fenster damit zwei Wochen zu
früh. Die Webapp fragt deshalb optional nach dem Termin.

| Phase | Wochen laut Katalog | Thema |
| --- | --- | --- |
| 1 | 5–6 | Empfindungen |
| 2 | 8–10 | Muster |
| 3 | 12–13 | sanfte Übergänge |
| 4 | 15–20 | Ereignisse |
| 5 | 23–27 | Beziehungen |
| 6 | 34–38 | Kategorien |
| 7 | 42–47 | Reihenfolgen |
| 8 | 51–56 | Programme |
| 9 | 60–65 | Prinzipien |
| 10 | 71–76 | Systeme (neu ergänzt) |

Die Wochen 1–9 entsprechen dem bisherigen Katalog und decken sich grob mit den
Angaben des Buchs. Die App erweitert jedes Fenster sichtbar um eine Woche nach
vorne und hinten (`FUZZ_DAYS` in `src/leaps.js`).

## Wie belastbar das ist

Kurz: **wenig.** Die Zeitpunkte sind eine Orientierung aus einem populären
Ratgeber, kein gesicherter Befund.

- Die ursprüngliche Beobachtung (van de Rijt-Plooij & Plooij, 1992, *Journal of
  Reproductive and Infant Psychology*) umfasste **15 niederländische
  Mutter-Kind-Paare**.
- **de Weerth & van Geert (1998)**, *British Journal of Developmental
  Psychology*, untersuchten Quengeligkeit und Cortisol und fanden **keine
  Belege** für fest getaktete Sprünge.
- Mehrere Nachuntersuchungen in *Regression Periods in Human Infancy*
  (Hrsg. M. Heimann, Erlbaum 2003) – u. a. Woolmore & Richer (Oxford),
  Lindahl, Heimann & Ullstadius (Göteborg), Sadurní & Rostan (Girona) –
  berichten teils ähnliche unruhige Zeiten, aber nicht durchgängig zu festen
  Wochen und teilweise mit Beteiligung der ursprünglichen Autoren.
- Entwicklungspsycholog:innen wie Celeste Kidd (UC Berkeley) weisen darauf hin,
  dass sich Behauptungen über diskrete, für alle gleiche Stufen meist nicht
  halten; Entwicklung verläuft fließend und individuell.

Zusammenfassungen:

- Wikipedia: <https://en.wikipedia.org/wiki/The_Wonder_Weeks>
- Fatherly, Faktencheck mit Expertenstimmen:
  <https://www.fatherly.com/love-money/the-wonder-weeks-child-development-fact-check/>

## Konsequenzen für die App

1. Keine Prozentwerte, keine „Passung“, keine Wahrscheinlichkeit.
2. Zeiträume immer als „ungefähr“ mit weichen Rändern.
3. Kein Abhaken von Anzeichen, das ein Fenster „bestätigt“ oder verschiebt.
4. Deutlicher Hinweis, dass Kinder verschieden sind und dass bei Sorgen
   Kinderärztin, Kinderarzt oder Hebamme die richtigen Ansprechpersonen sind.

# Gesundheit: Quellen

Die Inhalte unter „Gesundheit“ fassen offizielle Quellen vorsichtig zusammen
und ersetzen keine ärztliche Beratung. Stand der Recherche: Dezember 2026.

## Wachstum

- **WHO Child Growth Standards (2006):** Gewicht-, Länge- und
  Kopfumfang-für-Alter, 0–24 Monate, LMS-Parameter je Monat
  (<https://www.who.int/tools/child-growth-standards>). Die Werte stammen
  unverändert aus den WHO-Tabellen, wie sie im Python-Paket `pygrowup` 0.8.2
  mitgeliefert werden (`src/growth-data.js`); Stichproben gegen die
  WHO-z-Score-Tabellen sind in `tests/health.test.mjs` geprüft.
- Die App zeigt nur das Band ±2 Standardabweichungen und den eigenen Verlauf,
  **keine Perzentil-Zahl, keinen Rang, keine Mittellinie**.
- Korrigiertes Alter nur bei Frühgeborenen (mehr als 3 Wochen vor Termin).
- Hinweis: Die Kurven im deutschen U-Heft können auf anderen Referenzdaten
  beruhen.

## Erste Hilfe am Kind (`src/emergency.js`)

Eigene Formulierung, keine Kopie von Merkblättern.

- **Wiederbelebung und Verschlucken:** European Resuscitation Council (ERC),
  Leitlinien 2025, Paediatric Life Support (Resuscitation 2025;
  <https://pubmed.ncbi.nlm.nih.gov/41117571/>), deutsche Fassung des German
  Resuscitation Council: „Lebenserhaltende Maßnahmen bei Kindern“
  (<https://www.grc-org.de>). Abgleich der Laien-Schritte zusätzlich über die
  ERC-konforme Fassung des Resuscitation Council UK 2025.
  Umgesetzt: Notruf sofort per Lautsprecher, 10 s Atemkontrolle, 5 Beatmungen,
  15:2 (30:2 für Laien ohne Kinderkurs zulässig, sonst nur Drücken),
  Drucktiefe mindestens ein Drittel (etwa 4 cm Baby, 5 cm Kind),
  100–120/min, Zwei-Daumen-Technik beim Baby; Verschlucken: Husten fördern,
  5 Rückenschläge, dann 5 Brustkorbstöße (Baby) bzw. 5 Oberbauchstöße
  (Kind ab 1 Jahr), keine blinde Fingersuche.
- **Verbrühung/Verbrennung:** Paulinchen e. V., Baby-Flyer 2026
  (<https://www.paulinchen.de>): 112, nasse Kleidung samt Windel ausziehen,
  kleine Flächen ca. 10 min mit handwarmem Wasser (ca. 20 °C), große Flächen
  bei Säuglingen nicht kühlen, keine Hausmittel. Die ERC-Erste-Hilfe-Leitlinie
  nennt allgemein kühleres Wasser und längere Dauer; für Babys gilt wegen der
  Unterkühlungsgefahr die kinderspezifische Empfehlung.
- **Sturz auf den Kopf:** Universitätsmedizin Mainz, Kinderchirurgie,
  „Verhaltensregeln nach Schädel-Hirn-Trauma“: Warnzeichen und 48 Stunden
  Beobachtung.
- **Allergische Reaktion:** Deutscher Allergie- und Asthmabund (DAAB),
  Anaphylaxie-Notfallplan: 112, Adrenalin-Autoinjektor seitlich in den
  Oberschenkel („im Zweifel geben“), Lagerung nach Beschwerden.
- **Fieberkrampf:** Elternleitlinie Fieber (DGKJ u. a., 2024); stabile
  Seitenlage nach dem Krampf laut ERC-Leitlinien 2025, Erste Hilfe.
- **Pseudokrupp:** gesund.bund.de, Pseudokrupp.
- **Giftnotruf:** regionale Giftinformationszentren laut BfR; in Bayern
  München, 089 19240.

## U-Untersuchungen

- Zeiträume U1–U9 laut Bundesgesundheitsministerium:
  <https://www.bundesgesundheitsministerium.de/themen/praevention/kindergesundheit/frueherkennungsuntersuchung-bei-kindern>
  (U1 nach der Geburt, U2 3.–10. Lebenstag, U3 4.–5. Lebenswoche, U4 3.–4.,
  U5 6.–7., U6 10.–12., U7 21.–24., U7a 34.–36., U8 46.–48., U9 60.–64.
  Lebensmonat).

## Impfungen

- **STIKO-Empfehlungen 2026**, Epidemiologisches Bulletin 4/2026 (RKI), und
  Impfkalender 2026 (BIÖG, infektionsschutz.de):
  <https://www.rki.de/DE/Themen/Infektionskrankheiten/Impfen/Staendige-Impfkommission/Empfehlungen-der-STIKO/Empfehlungen/empfehlungen-node.html>
- Umgesetzt: Rotaviren ab 6 Wochen (2–3 Dosen), 6-fach, Pneumokokken und
  Meningokokken B mit 2 und 4 Monaten, 6-fach und Pneumokokken mit 11 Monaten,
  MenB mit 12 Monaten, MMR und Varizellen mit 11 und 15 Monaten, Auffrischung
  mit 5–6 Jahren; Frühgeborene zusätzlich 6-fach und Pneumokokken mit
  3 Monaten; RSV-Antikörper je nach Geburtsmonat.
- **Neu 2026:** Die MenC-Impfung mit 12 Monaten entfällt; MenACWY mit 12–14
  Jahren.
- Der Kalender muss jedes Jahr nach der neuen STIKO-Veröffentlichung (meist
  Januar) geprüft werden: `src/health.js`.

## Notfall

- **Giftinformationszentren:** Bundesinstitut für Risikobewertung (BfR),
  <https://www.bfr.bund.de/deutsches-produktregister-de-pro/giftinformationszentren-in-deutschland/>.
  Die Zuständigkeit für Berlin (Berlin, Brandenburg), Bonn (NRW), Freiburg
  (Baden-Württemberg) und München (Bayern) nennt die BfR-Seite nicht
  ausdrücklich; sie entspricht der üblichen Zuordnung und sollte bei Gelegenheit
  gegengeprüft werden.
- **112** (Notruf) und **116117** (ärztlicher Bereitschaftsdienst).
- **Fieber:** Elternleitlinie „Fieber bei Kindern und Jugendlichen“ (DGKJ u. a.,
  1. Auflage 2024, basierend auf der AWMF-S3-Leitlinie Fiebermanagement),
  über Kinderärzte im Netz:
  <https://www.kinderaerzte-im-netz.de/media/68b19e8bb49d38294c4c9b6c/source/fieber-leitlinie-fur-eltern..pdf>.
  Bewusst **keine Dosierungen** in der App, nur der Hinweis auf Beipackzettel
  und Praxis.

## Kinderkrankheiten

- Erkältung/RSV: Bundesgesundheitsministerium, „Was ist RSV“,
  <https://www.bundesgesundheitsministerium.de/themen/praevention/impfungen/schutz-vor-rsv-infektionen/was-ist-rsv.html>,
  plus Warnzeichen der Elternleitlinie Fieber
- Magen-Darm-Infekt: Kinderärzte im Netz (BVKJ),
  <https://www.kinderaerzte-im-netz.de/media/68594db2b49d38aadcdcc2b6/source/magen-darm-infektion-langform-pdf..pdf>
- Pseudokrupp: <https://gesund.bund.de/pseudokrupp>
- Mittelohrentzündung: <https://gesund.bund.de/akute-mittelohrentzuendung>
- Drei-Tage-Fieber und Fieberkrampf: <https://gesund.bund.de/drei-tage-fieber>
- Hand-Fuß-Mund-Krankheit: <https://gesund.bund.de/hand-fuss-mund-krankheit-hfmk>
- Windpocken: <https://gesund.bund.de/windpocken>

Vor einer breiten Veröffentlichung sollten die medizinischen Texte einmal von
einer Kinderärztin oder einem Kinderarzt gegengelesen werden.
