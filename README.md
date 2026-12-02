# Baby Jumpscare

Android-App auf Basis von Kotlin und Jetpack Compose.

**Status:** Grundgerüst. Die App-Details werden noch festgelegt; aktuell gibt es
eine Startansicht und die technische Basis für weitere Screens.

## Stack

- Kotlin 2.0.20, Jetpack Compose (BOM 2024.09.03), Material 3
- Navigation Compose für weitere Screens
- minSdk 26, compileSdk/targetSdk 35
- Android Gradle Plugin 8.6.1, Gradle 8.7, JDK 17

## Projektstruktur

```
app/src/main/java/de/babyjumpscare/app/
├── MainActivity.kt          Einstiegspunkt, Edge-to-Edge
└── ui/
    ├── BabyjumpscareApp.kt  Navigationsgerüst
    ├── navigation/          Routen
    ├── home/                Startansicht
    └── theme/               Farben und Material-Theme
```

Neue Screens kommen als eigenes Paket unter `ui/` dazu und werden in
`BabyjumpscareApp.kt` als Route eingetragen.

## Bauen

Voraussetzung: JDK 17 und ein Android SDK mit Platform 35. Der SDK-Pfad steht
in `local.properties` (nicht im Repo) oder in `ANDROID_HOME`.

```sh
./gradlew assembleDebug
```

Die APK liegt danach unter `app/build/outputs/apk/debug/app-debug.apk`.

Auf dem Handy ablegen:

```sh
sh scripts/save-apk.sh
# -> /sdcard/Babyjumpscare/Babyjumpscare_v0.1_b1.apk
```

## GitHub Actions

Jeder Push auf `main` baut automatisch eine Debug-APK und hängt sie an das
Release `latest` an. Die APK lässt sich dort direkt herunterladen und
installieren.

## Versionierung

`versionName` und `versionCode` stehen in `app/build.gradle.kts`. Bei jedem
veröffentlichten Build beides hochzählen; der APK-Dateiname wird daraus
gebildet.
