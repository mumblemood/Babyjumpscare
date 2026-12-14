# Baby Leap Tracker (Webapp)

Eine ruhige, lokale Webapp, die Eltern zeigt, wann nach einem bekannten Modell
ungefähr Phasen liegen können, in denen Babys mehr Nähe brauchen, unruhiger
schlafen oder schneller weinen („Entwicklungssprünge“).

Die App **misst nichts, vergibt keine Punkte und vergleicht kein Kind mit
anderen.** Sie soll beruhigen und einordnen, nicht Erwartungen wecken.

## Grundsätze

- **Orientierung statt Maßstab:** Zeiträume werden immer als „ungefähr“ und mit
  weichen Rändern gezeigt. Es gibt keine Prozentwerte, keine Wahrscheinlichkeit
  und keine Ziele.
- **Kinder sind verschieden:** Jede Phase sagt ausdrücklich, dass es genauso in
  Ordnung ist, nichts davon zu bemerken.
- **Ehrlich zur Quellenlage:** Die Zeitpunkte stammen aus dem Ratgeber
  „Oje, ich wachse!“ und sind wissenschaftlich nur schwach belegt. Details in
  [docs/QUELLEN.md](docs/QUELLEN.md).
- **Bei Sorgen an Fachleute:** Die App verweist auf Kinderärztin, Kinderarzt,
  Hebamme und die U-Untersuchungen.
- **100 % lokal:** Kein Konto, keine Cloud, kein Tracking. Daten liegen in
  IndexedDB im Browser. Eine Content-Security-Policy verbietet Netzwerkzugriffe
  (`connect-src 'none'`).

## Funktionen

- **Heute:** Alter (und korrigiertes Alter, wenn der errechnete Termin bekannt
  ist), ein Zeitstrahl bis etwa 18 Monate mit verschwimmenden Phasen, die
  Phase „rund um jetzt“ mit Beschreibung und was manche Eltern bemerken.
- **Phasen:** Alle zehn Phasen mit groben Zeiträumen und Beschreibung. Über
  „mehr…“ klappen ausführliche Texte, Beispiele aus dem Alltag, Tipps zum
  Begleiten und Spielideen auf (`src/leap-details.js`), ohne etwas zum Abhaken.
- **Gesundheit:** Notfallnummern (112, 116117, Giftnotruf, eigene
  Kinderarztpraxis), Wiederbelebung bei Baby und Kind, Erste Hilfe bei
  Kindernotfällen (Verschlucken, Sturz auf den Kopf, Verbrühung, Fieberkrampf,
  allergische Reaktion, Pseudokrupp) und Fieber-Faustregeln. Das rote
  Notfall-Symbol auf „Heute“ führt direkt dorthin (`#notfall`); Gewicht, Länge und Kopfumfang im
  WHO-Band (ohne Perzentil-Zahl); U-Untersuchungen und STIKO-Impfkalender ab
  Geburt; häufige Kinderkrankheiten mit Warnzeichen. Quellen in
  [docs/QUELLEN.md](docs/QUELLEN.md). Ersetzt keine ärztliche Beratung.
- **Tagebuch (optional, standardmäßig aus):** Pro Tag eine Notiz, optionale
  Stichworte und ein Foto. Ohne Auswertung und ohne Einfluss auf die Phasen.
- **Sicherung:** Export als JSON (mit oder ohne Fotos), Import von
  Webapp-Sicherungen und von Sicherungen der früheren Android-App (JSON oder
  ZIP mit Fotos).
- **Offline:** Ein Service Worker hält die App nach dem ersten Aufruf
  verfügbar; installierbar als PWA („Zum Home-Bildschirm“).

## Berechnung

Bezugsdatum ist der **errechnete Geburtstermin**, falls angegeben, sonst der
Geburtstag – so rechnet auch das zugrunde liegende Modell. Jede Phase hat ein
Kernfenster in Lebenswochen (`src/leaps.js`), das sichtbar um eine Woche nach
vorne und hinten erweitert wird. Überlappen sich zwei erweiterte Fenster, zeigt
„Heute“ die Phase, deren Kern näher liegt, und erwähnt die andere.

Alle Datumsrechnung läuft auf ISO-Daten über UTC-Mitternacht, damit
Sommer-/Winterzeit keinen Tag verschiebt.

## Entwicklung

Kein Build-Schritt, keine Abhängigkeiten: reines HTML, CSS und
JavaScript-Module.

```sh
npm start      # lokaler Server auf http://localhost:8080
npm test       # Unit-Tests (Node ≥ 20, node:test)
```

```
index.html            Einstieg, CSP
app.js                Oberfläche und Ansichten
styles.css            Gestaltung (hell/dunkel)
sw.js                 Offline-Cache
src/leaps.js          Phasen-Katalog mit Quellenhinweis
src/leap-details.js   ausführliche Texte, Tipps und Spielideen je Phase
src/dates.js          Datums- und Phasenrechnung
src/tags.js           optionale Tagebuch-Stichworte
src/backup.js         Sicherung lesen/schreiben inkl. Android-Format
src/zip.js            minimaler ZIP-Leser für Android-Sicherungen
src/growth.js         Wachstumsband (WHO-LMS), Messwert-Prüfung
src/growth-data.js    WHO-Tabellen 0–24 Monate (generiert)
src/health.js         U-Untersuchungen, Impfkalender, Notfall, Krankheiten
src/emergency.js      Wiederbelebung und Kindernotfälle (ERC/GRC 2025)
src/health-view.js    Ansicht „Gesundheit“
src/storage.js        IndexedDB
tests/                Unit-Tests
docs/QUELLEN.md       Quellen und Einordnung
```

**Updates:** Der Service Worker arbeitet nach „Netz zuerst“: Online lädt die
App immer die aktuelle Fassung vom Server, offline die zuletzt gespeicherte.
Beim Veröffentlichen setzt der Workflow `VERSION` in `sw.js` automatisch auf
den Commit. Installierte Apps fragen beim Öffnen, beim Zurückholen aus dem
Hintergrund und alle 30 Minuten nach einer neuen Fassung und laden dann einmal
neu (bei offenem Eingabedialog erst nach dem Schließen). Neue Funktionen kommen
so ohne Cache-Löschen an.

## Veröffentlichung

`.github/workflows/pages.yml` testet jeden Push und veröffentlicht `main` auf
GitHub Pages. Dafür einmalig unter *Settings → Pages → Build and deployment*
als Quelle „GitHub Actions“ wählen.

## Sicherungsformat (Version 4)

```json
{
  "format": "baby-leap-tracker-backup",
  "version": 4,
  "exportedAt": "2026-12-13T12:00:00.000Z",
  "profile": { "babyName": "Ida", "birthDate": "2026-09-10", "dueDate": "2026-09-24", "sex": "female" },
  "settings": { "diaryEnabled": true, "doctorName": "", "doctorPhone": "", "poisonCenterId": "berlin" },
  "measurements": [{ "date": "2026-10-08", "weightKg": 4.6, "lengthCm": 55, "headCm": 37.5 }],
  "entries": [
    { "date": "2026-12-13", "tags": ["calm"], "note": "Erster Spaziergang im Schnee.", "photo": null }
  ]
}
```

`photo` ist entweder `null` oder eine JPEG-Data-URL. Versionen 1 und 2 (Android)
werden beim Import gelesen; ihre `signs` werden zu Tagebuch-Stichworten. Version 3 (Webapp ohne Gesundheitsdaten) bleibt lesbar.

## Frühere Android-App

Bis Version 1.0.0 war das Projekt eine native Android-App (Kotlin, Compose,
Room). Der Code liegt in der Git-Historie (Commit `a592a29`).

## Lizenz

MIT, siehe [LICENSE](LICENSE).
