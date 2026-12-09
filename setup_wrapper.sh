#!/usr/bin/env bash
# Creates ./gradlew and gradle/wrapper/gradle-wrapper.jar (Gradle 8.5). Needs Java 17 and internet.
set -e
GRADLE_VER=8.5
DIR="$(cd "$(dirname "$0")" && pwd)"
TMP="$DIR/.gradle-bootstrap"
mkdir -p "$TMP"
if [ ! -d "$TMP/gradle-$GRADLE_VER" ]; then
  curl -L -o "$TMP/gradle.zip" "https://services.gradle.org/distributions/gradle-$GRADLE_VER-bin.zip"
  unzip -q "$TMP/gradle.zip" -d "$TMP"
fi
"$TMP/gradle-$GRADLE_VER/bin/gradle" -p "$DIR" wrapper --gradle-version "$GRADLE_VER"
rm -rf "$TMP"
chmod +x "$DIR/gradlew"
echo "Done. Now run: ./gradlew :android:assembleDebug"
