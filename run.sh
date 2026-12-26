#!/bin/bash
set -e

# ============================================================
#  Шашки — сборка и запуск (Linux/macOS)
#  Использование:
#    ./run.sh                     — интерактивное меню (спросит Main)
#    ./run.sh console demo        — консоль, AI vs AI
#    ./run.sh console play        — консоль, человек vs AI
#    ./run.sh console hotseat     — консоль, два игрока
#    ./run.sh gui demo            — Swing, AI vs AI
#    ./run.sh gui play            — Swing, человек vs AI
#    ./run.sh gui hotseat         — Swing, два игрока
#    ./run.sh --help              — справка
# ============================================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# --- Справка ---
usage() {
    echo "Использование: ./run.sh [console|gui] [demo|play|hotseat]"
    echo "  console — консольная версия (org.example.Main)"
    echo "  gui     — графическая версия (Swing, org.example.gui.CheckersGUI)"
    echo "  demo    — компьютер против компьютера"
    echo "  play    — человек против компьютера"
    echo "  hotseat — два игрока за одним компьютером"
    echo
    echo "Без аргументов запускается интерактивное меню."
}

if [ "$1" = "--help" ] || [ "$1" = "-h" ]; then
    usage
    exit 0
fi

# --- Компиляция ---
mkdir -p build
echo "Компиляция..."

SOURCES=$(find src -name "*.java")
if [ -z "$SOURCES" ]; then
    echo "Не найдено ни одного .java файла в папке src" >&2
    exit 1
fi

javac -encoding UTF-8 -d build $SOURCES

# --- Запуск ---
echo "Запуск..."
exec java -cp build org.example.Main "$@"