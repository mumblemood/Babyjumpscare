#!/usr/bin/env sh
# Legt eine gebaute APK unter „Interner Speicher/BabyLeapTracker“ ab.
# Während der Entwicklung heißt die Datei versionsgerecht z. B.
# BabyLeapTracker_v0.3.apk (aus versionName 0.3.0).
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
VERSION=$(sed -n 's/.*versionName = "\([^"]*\)".*/\1/p' "$ROOT/app/build.gradle.kts" | head -n 1)
if [ -z "$VERSION" ]; then
    echo "versionName nicht gefunden: $ROOT/app/build.gradle.kts" >&2
    exit 1
fi
MAJOR=$(printf '%s' "$VERSION" | cut -d. -f1)
MINOR=$(printf '%s' "$VERSION" | cut -d. -f2)
NAME="BabyLeapTracker_v${MAJOR}.${MINOR}.apk"

SOURCE=${1:-"$ROOT/app/build/outputs/apk/debug/app-debug.apk"}
DEST_DIR=${2:-/sdcard/BabyLeapTracker}

if [ ! -f "$SOURCE" ]; then
    echo "APK nicht gefunden: $SOURCE" >&2
    exit 1
fi

mkdir -p "$DEST_DIR"
cp "$SOURCE" "$DEST_DIR/$NAME"
printf '%s\n' "$NAME"
