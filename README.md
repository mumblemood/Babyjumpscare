# Baby Leap Tracker (Open-Source Android App)

Eine lokale, datenschutzfreundliche Open-Source-Android-App zur Übersicht über
Entwicklungssprünge anhand des Geburtsdatums – inklusive vertikaler
Zeitstrahl-Ansicht, Kalenderansicht und täglichem Check-in zur Anpassung der
Vorhersagegenauigkeit.

## Funktionen

- **100 % Lokal & Offline:** Alle Daten (Geburtsdatum, tägliche Beobachtungen,
  Notizen) bleiben ausschließlich auf dem Gerät. Kein Konto, keine Cloud, kein
  Tracking.
- **Berechnung ab Geburtsdatum:** Automatische Berechnung der erwarteten
  Zeitfenster für Entwicklungssprünge ab Tag 0.
- **Vertikaler Zeitstrahl (Timeline):** Chronologische Ansicht von oben nach
  unten mit aktuellem Status, berechneten Daten, typischen Anzeichen und
  angepasstem Zeitraum.
- **Kalenderansicht:** Monatskalender mit Markierungen für Sprungphasen und Tage
  mit erfassten Beobachtungen. Beim Antippen eines Tages öffnet sich direkt der
  Tages-Check-in.
- **Tageweises Abhaken & adaptive Vorhersage:** Tägliche Checkliste typischer
  Auffälligkeiten (z. B. verstärktes Nähebedürfnis, unruhiger Schlaf,
  Quengeligkeit, neues Interesse). Häufen sich typische Anzeichen früher oder
  später als im Standardmodell, verschiebt und gewichtet die App das erwartete
  Zeitfenster des aktuellen Sprungs dynamisch.
- **Lokales Backup:** Export und Import der eigenen Daten als JSON-Datei.

## Datenschutz

Die App benötigt keine Internetberechtigung und versendet keinerlei Daten.
Im AndroidManifest ist bewusst **keine** `INTERNET`-Berechtigung eingetragen.

## Projektstatus

Die App wird in vier prüfbaren Schritten aufgebaut:

- [x] **Schritt 1:** Projektgrundgerüst, Gradle-Setup, GitHub-Actions-Build und
  Datenmodell inklusive vollständigem Sprung-Katalog.
- [ ] **Schritt 2:** `LeapPredictionEngine` mit Unit-Tests für Datums- und
  Vorhersageberechnung.
- [ ] **Schritt 3:** Lokale Speicherung mit Room und JSON-Export/-Import.
- [ ] **Schritt 4:** Oberfläche mit Onboarding, Zeitstrahl, Kalender und
  Tages-Check-in.

Aktuell zeigt die App eine Statusseite. Die eigentlichen Ansichten folgen in
Schritt 4.

## Sprung-Katalog

Der Katalog liegt lokal in
`app/src/main/java/de/babyjumpscare/app/data/catalog/LeapCatalog.kt` und kommt
ohne Netzwerk oder Datenbank aus.

| Sprung | Zeitraum (Lebenswochen) | Thema |
| --- | --- | --- |
| 1 | 5–6 | Welt der Empfindungen |
| 2 | 8–10 | Welt der Muster |
| 3 | 12–13 | Welt der sanften Übergänge |
| 4 | 15–20 | Welt der Ereignisse |
| 5 | 23–27 | Welt der Beziehungen |
| 6 | 34–38 | Welt der Kategorien |
| 7 | 42–47 | Welt der Reihenfolge |
| 8 | 51–56 | Welt der Programme |
| 9 | 60–65 | Welt der Prinzipien |

Die Wochen zählen ab der Geburt (Woche 0 = Geburtswoche) und sind inklusive.
Die Zeitfenster sind ein Orientierungsmodell und keine medizinische Diagnose.
Jedes Kind entwickelt sich in seinem eigenen Tempo.

Jeder Sprung enthält:

- `id` – stabile Kennung, z. B. `leap-4`
- `title` – Anzeigename
- `standardStartWeek` / `standardEndWeek` – typisches Zeitfenster
- `summary` – kurze Beschreibung
- `typicalSigns` – typische Auffälligkeiten als Liste

## Technik

- Kotlin 2.0.20 und Jetpack Compose (BOM 2024.09.03), Material 3
- Navigation Compose
- `java.time` für kalendarische Datumsberechnung in der lokalen Zeitzone
  (keine Differenz-Arithmetik über Millisekunden, damit Sommer-/Winterzeit
  keine Tage verschiebt)
- minSdk 26, compileSdk/targetSdk 35
- Android Gradle Plugin 8.6.1, Gradle 8.7, JDK 17, KSP für Room (Schritt 3)

## Projektstruktur

```
app/src/main/java/de/babyjumpscare/app/
├── MainActivity.kt              Einstiegspunkt, Edge-to-Edge
├── data/
│   └── catalog/LeapCatalog.kt   fester Sprung-Katalog
├── domain/
│   └── model/                   Datenmodelle ohne Android-Abhängigkeiten
└── ui/
    ├── BabyjumpscareApp.kt      Navigationsgerüst
    ├── navigation/              Routen
    ├── home/                    aktuelle Statusseite
    └── theme/                   Farben und Material-Theme

app/src/test/java/...            Unit-Tests (JVM, ohne Gerät)
```

Neue Screens kommen als eigenes Paket unter `ui/` dazu und werden in
`BabyjumpscareApp.kt` als Route eingetragen.

## Bauen und installieren

Voraussetzungen: JDK 17 und ein Android SDK mit Platform 35. Der SDK-Pfad steht
in `local.properties` (nicht im Repository) oder in `ANDROID_HOME`.

```sh
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Die APK liegt danach unter `app/build/outputs/apk/debug/app-debug.apk`.

Auf dem Handy ablegen:

```sh
sh scripts/save-apk.sh
# -> /sdcard/BabyLeapTracker/BabyLeapTracker_v0.2_b2.apk
```

## GitHub Actions

Der Workflow `.github/workflows/android.yml` läuft bei jedem Push und kann
zusätzlich manuell gestartet werden. Er führt die Unit-Tests aus, baut eine
Debug-APK und stellt sie als Artifact bereit. Auf dem `main`-Zweig wird
zusätzlich das Release `latest` aktualisiert, damit die APK direkt auf dem Handy
heruntergeladen werden kann.

## Tests

```sh
./gradlew testDebugUnitTest
```

Schritt 1 prüft den Katalog: neun Sprünge, eindeutige IDs, gültige und
chronologische Zeitfenster sowie vollständige typische Anzeichen.

## Lizenz

MIT – siehe [LICENSE](LICENSE).
