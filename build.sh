#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
TOOLS="$ROOT/tools"
GRADLE_HOME="$TOOLS/gradle-9.2.1"
ZIP="$TOOLS/gradle-9.2.1-bin.zip"

if [[ ! -x "$GRADLE_HOME/bin/gradle" ]]; then
  mkdir -p "$TOOLS"
  echo "Lade Gradle 9.2.1 herunter (Internetverbindung erforderlich)..."
  curl -fL "https://services.gradle.org/distributions/gradle-9.2.1-bin.zip" -o "$ZIP"
  unzip -q "$ZIP" -d "$TOOLS"
  rm -f "$ZIP"
fi

"$GRADLE_HOME/bin/gradle" -p "$ROOT" build
printf '\nFertig! JAR: %s\n' "$ROOT/build/libs/localskinchanger-1.0.0.jar"
