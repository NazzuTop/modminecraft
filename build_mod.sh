#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"

echo "=== Сборка мода QuickNotes (Minecraft 26.3) ==="

GRADLE_BIN="$PWD/.gradle-tool/gradle-9.6.0/bin/gradle"
if [ ! -f "$GRADLE_BIN" ]; then
    echo "[1/3] Скачивание Gradle 9.6.0..."
    mkdir -p .gradle-tool
    curl -L -o .gradle-tool/gradle.zip "https://services.gradle.org/distributions/gradle-9.6.0-bin.zip"
    unzip -q .gradle-tool/gradle.zip -d .gradle-tool
    rm -f .gradle-tool/gradle.zip
fi

echo "[2/3] Сборка мода..."
"$GRADLE_BIN" build --no-daemon

DEST="$HOME/Desktop/quicknotes-1.0.0+26.3.jar"
cp build/libs/quicknotes-1.0.0+26.3.jar "$DEST"
echo "[3/3] Готово! Файл сохранён на Рабочий стол: $DEST"
