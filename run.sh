#!/bin/bash
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

mkdir -p build
echo "Компиляция..."
javac -encoding UTF-8 -d build $(find src -name "*.java")

MODE="${1:-demo}"
echo "Запуск в режиме: $MODE"
java -cp build checkers.Main "$MODE"