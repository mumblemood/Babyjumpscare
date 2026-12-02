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

Auch die automatische Cloud-Sicherung von Android ist deaktiviert
(`android:allowBackup="false"`). Sicherungen erzeugt die App ausschließlich auf
Wunsch als lokale JSON-Datei; den Speicherort wählt der Nutzer über den
Systemdialog.

## Projektstatus

Die App wird in vier prüfbaren Schritten aufgebaut:

- [x] **Schritt 1:** Projektgrundgerüst, Gradle-Setup, GitHub-Actions-Build und
  Datenmodell inklusive vollständigem Sprung-Katalog.
- [x] **Schritt 2:** `LeapPredictionEngine` mit Unit-Tests für Datums- und
  Vorhersageberechnung.
- [x] **Schritt 3:** Lokale Speicherung mit Room und JSON-Export/-Import.
- [x] **Schritt 4:** Oberfläche mit Onboarding, Zeitstrahl, Kalender,
  Tages-Check-in und Einstellungen.

Die App ist damit funktional vollständig: Nach der einmaligen Einrichtung mit
Geburtsdatum stehen Zeitstrahl, Kalender, täglicher Check-in sowie lokaler
Export und Import direkt zur Verfügung.

## Bedienung

1. **Einrichtung:** Beim ersten Start Name (optional) und Geburtsdatum wählen.
   Das Datum lässt sich später in „Mehr“ korrigieren.
2. **Zeitstrahl:** Zeigt oben den heutigen Stand, den aktiven oder nächsten
   Sprung und die Passung. Darunter folgen alle neun Sprünge chronologisch.
   Antippen klappt Beschreibung und typische Anzeichen auf.
3. **Kalender:** Monatsansicht mit farbigen Sprungphasen, Check-in-Punkten und
   Markierung für heute. Ein Tipp auf einen vergangenen Tag oder heute öffnet
   den Check-in für genau diesen Tag.
4. **Tages-Check-in:** Bis zu fünf Beobachtungen anhaken und optional eine
   Notiz ergänzen. Ein Tag ohne Anzeichen ist ausdrücklich erlaubt und zählt
   als ruhiger Tag in die Berechnung. Vorhandene Einträge lassen sich ändern
   oder löschen.
5. **Mehr:** Profil bearbeiten, JSON-Sicherung exportieren oder importieren,
   Datenschutzhinweise lesen und alle lokalen Daten löschen.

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

## Vorhersage-Logik

Die `LeapPredictionEngine` liegt unter
`app/src/main/java/de/babyjumpscare/app/domain/prediction/` und ist reine
Kotlin-Logik ohne Android-Abhängigkeit. Sie bekommt Geburtsdatum, die
Check-ins und einen Stichtag und liefert für jeden Sprung Standard- und
angepasstes Zeitfenster, Status, Passung und den Grund einer Verschiebung.

**Tagesintensität:** Jedes der fünf Anzeichen zählt 20 %. Zwei angehakte
Anzeichen ergeben also 40 %.

**Hohe Tage und Serien:** Ein Tag gilt ab 40 % als hoch. Eine relevante Serie
besteht aus mindestens drei hohen Kalendertagen in Folge. Ein fehlender
Check-in unterbricht die Serie.

**Früher Beginn:** Liegt eine solche Serie im Fenster von zehn Tagen vor dem
Standard-Start und endet höchstens drei Tage davor, wird der Start um den
Abstand nach vorne verschoben. Die Verschiebung ist auf zehn Tage begrenzt.
Der Peak wandert mit.

**Verzögerter Beginn:** Gibt es keine frühe Serie, wird die erste hohe Serie
nach dem Standard-Start gesucht. Sie verschiebt das Fenster nur nach hinten,
wenn dazwischen mindestens zwei beobachtete ruhige Tage liegen. Fehlende
Einträge gelten nicht als ruhig.

**Passung / Wahrscheinlichkeit:** Die Prozentzahl kombiniert drei nachvollziehbare
Faktoren:

1. **Timing:** 100 % innerhalb des angepassten Fensters, linear fallend bis 0 %
   außerhalb von 28 Tagen.
2. **Intensität:** durchschnittliche Tagesintensität der letzten zehn
   Kalendertage (nur tatsächlich beobachtete Tage).
3. **Datenabdeckung:** nach drei beobachteten Tagen vollständig, davor
   entsprechend weniger.

Ohne Beobachtungen ist die Passung 0 %. Das ist keine medizinische
Wahrscheinlichkeit, sondern eine Orientierung. Alle Schwellen stehen
transparent in `PredictionConfig`.

Die Standard- und die angepassten Daten werden immer gemeinsam ausgegeben.
Der Status (`Vergangen`, `Aktiv`, `Bevorstehend`) bezieht sich auf das
angepasste Fenster.

## Lokale Speicherung

Geburtsdatum und Check-ins liegen in einer lokalen Room-Datenbank
(`baby-leap-tracker.db`). Es gibt keine Cloud, kein Konto und keine
Synchronisierung.

- **Profil:** genau eine Zeile mit optionalem Namen, Geburtsdatum als
  ISO-Datum (`JJJJ-MM-TT`) und Änderungszeitpunkt.
- **Check-ins:** genau eine Zeile pro Kalendertag; das Datum ist
  Primärschlüssel. Erneutes Speichern ersetzt den Tageseintrag.
- **Anzeichen:** werden als stabile IDs gespeichert, nicht als Anzeigetext.
  Dadurch bleiben Daten lesbar, wenn sich Formulierungen ändern.
- **Regeln:** Geburtsdatum nicht in der Zukunft, Check-ins nur zwischen Geburt
  und heute. Wird das Geburtsdatum nach hinten korrigiert, entfernt die
  Transaktion Check-ins davor.
- **Schema:** wird beim Build nach `app/schemas/` exportiert. Spätere
  Migrationen bleiben dadurch nachvollziehbar; es gibt kein stilles Löschen.

## JSON-Backup

Der Export erzeugt eine lesbare, versionierte JSON-Datei. Der Import prüft
zuerst die komplette Datei und ersetzt die lokalen Daten erst danach in einer
Transaktion. Eine beschädigte Datei kann vorhandene Daten daher nicht
teilweise überschreiben.

Aufbau:

```json
{
  "format": "baby-leap-tracker-backup",
  "version": 1,
  "exportedAt": "2026-12-02T12:00:00Z",
  "profile": {
    "babyName": "Mia",
    "birthDate": "2026-01-01"
  },
  "checkIns": [
    {
      "date": "2026-02-23",
      "signs": ["clinginess", "sleep"],
      "note": "Abends unruhig"
    }
  ]
}
```

Geprüft werden unter anderem:

- Formatkennung und unterstützte Version (neuere Versionen werden mit Hinweis
  abgelehnt),
- gültige ISO-Daten und ein Geburtsdatum, das nicht in der Zukunft liegt,
- Check-ins nur zwischen Geburt und heute, ohne doppelte Tage,
- ausschließlich bekannte Anzeichen-IDs,
- Längenbegrenzungen für Name, Notiz und Anzahl der Check-ins.

Der Dateizugriff läuft über das Android Storage Access Framework. Die App
braucht dafür keine Speicherberechtigung. Export und Import starten aus der
Ansicht „Mehr“; den Speicherort und Dateinamen wählt der Nutzer im
Systemdialog.

## Technik

- Kotlin 2.0.20 und Jetpack Compose (BOM 2024.09.03), Material 3
- Ein zentrales `AppViewModel` mit `StateFlow`; die Ansichten beobachten den
  Zustand über `collectAsStateWithLifecycle`
- `java.time` für kalendarische Datumsberechnung in der lokalen Zeitzone
  (keine Differenz-Arithmetik über Millisekunden, damit Sommer-/Winterzeit
  keine Tage verschiebt)
- Room 2.6.1 mit KSP für die lokale Datenbank
- kotlinx.serialization für das versionierte JSON-Backup
- Storage Access Framework für Dateiauswahl ohne Speicherberechtigung
- minSdk 26, compileSdk/targetSdk 35
- Android Gradle Plugin 8.6.1, Gradle 8.7, JDK 17, KSP für Room

## Projektstruktur

```
app/src/main/java/de/babyjumpscare/app/
├── MainActivity.kt              Einstiegspunkt, Edge-to-Edge
├── BabyLeapApplication.kt       appweiter Datenbestand
├── AppContainer.kt              manuelle Abhängigkeitsverwaltung
├── data/
│   ├── catalog/LeapCatalog.kt   fester Sprung-Katalog
│   ├── local/                   Room-Entitäten, DAOs und Datenbank
│   ├── repository/              Datenbankzugriff und Datenregeln
│   └── backup/                  JSON-Codec, Validierung und Dateizugriff
├── domain/
│   ├── model/                   Datenmodelle ohne Android-Abhängigkeiten
│   └── prediction/              LeapPredictionEngine, Konfiguration, Ergebnisse
└── ui/
    ├── BabyjumpscareApp.kt      Wurzel, Einrichtung und Tab-Gerüst
    ├── AppViewModel.kt          zentraler Zustand und Aktionen
    ├── Formatting.kt            deutsche Datums- und Statustexte
    ├── onboarding/              Geburtsdatum und optionaler Name
    ├── timeline/                vertikaler Zeitstrahl
    ├── calendar/                Monatsraster und Kalenderlogik
    ├── checkin/                 Tages-Check-in als Bottom Sheet
    ├── settings/                Profil, Backup, Datenschutz
    ├── components/              Datumsfeld, Statusmarke, Kopfzeilen
    └── theme/                   Farben und Material-Theme

app/schemas/...                  exportiertes Room-Schema
app/src/test/java/...            Unit-Tests (JVM, ohne Gerät)
```

Die Kalenderlogik (`CalendarMonth`) ist bewusst reines Kotlin ohne Compose und
wird mit JVM-Tests geprüft.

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
# -> /sdcard/BabyLeapTracker/BabyLeapTracker_v0.5.apk
```

## GitHub Actions

Der Workflow `.github/workflows/android.yml` läuft bei jedem Push und kann
zusätzlich manuell gestartet werden. Er führt die Unit-Tests aus, baut eine
Debug-APK und stellt sie als Artifact bereit. Auf dem `main`-Zweig wird
zusätzlich das Release `latest` aktualisiert, damit die APK direkt auf dem Handy
heruntergeladen werden kann.

## Versionierung

Bis zum ersten öffentlichen Release zählt jede funktionierende Testversion die
Minor-Nummer hoch:

| `versionName` | `versionCode` | APK-Datei |
| --- | --- | --- |
| 0.3.0 | 3 | `BabyLeapTracker_v0.3.apk` |
| 0.4.0 | 4 | `BabyLeapTracker_v0.4.apk` |
| **0.5.0** | **5** | **`BabyLeapTracker_v0.5.apk`** |
| 1.0.0 | – | erster öffentlicher Release |

- `versionName` steht in `app/build.gradle.kts` und bestimmt den Dateinamen
  `BabyLeapTracker_v<Major>.<Minor>.apk`.
- `versionCode` muss bei jeder neuen APK hochgezählt werden, damit Android das
  Update über die bestehende Installation legt.
- Bei jeder Übergabe wird die Minor-Nummer erhöht; der Patch-Stand bleibt
  intern.
- Der erste öffentliche Release bekommt `1.0.0`.
- Der Workflow entfernt die vorherige APK aus `latest` und stellt immer nur die
  aktuelle 0.x-Datei bereit.

## Tests

```sh
./gradlew testDebugUnitTest
```

Schritt 1 prüft den Katalog: neun Sprünge, eindeutige IDs, gültige und
chronologische Zeitfenster sowie vollständige typische Anzeichen.

Schritt 2 prüft die Engine: korrekte Lebenswochen in Kalenderdaten, stabile
Berechnung über die Sommer-/Winterzeit-Umstellung, lokale Zeitzone, frühe und
späte Verschiebungen, Verschiebungsgrenze, zusammengeführte Doppeleinträge,
Datenabdeckung und Passungsberechnung.

Schritt 3 prüft die Speicherung: JSON-Rundreise, stabile Anzeichen-IDs,
Ablehnung fremder oder beschädigter Dateien, Versionsprüfung, Datums- und
Bereichsvalidierung, doppelte Tage, unbekannte Anzeichen, Längenbegrenzungen
sowie die Übersetzung zwischen Room-Zeilen und Domänenmodellen. Das
Room-Schema selbst wird beim Build durch KSP geprüft.

Schritt 4 prüft die reine Kalenderlogik: Montag als Wochenstart, führende und
abschließende Leerzellen, fünf- und sechszeilige Monate, Schaltjahr-Februar,
deutsche Monatstitel und der Wechsel zum vorherigen bzw. nächsten Monat. Die
Compose-Oberfläche selbst wird im CI-Build vollständig kompiliert und als APK
verpackt.

## Lizenz

MIT – siehe [LICENSE](LICENSE).
