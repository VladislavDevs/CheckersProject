@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul

rem ============================================================
rem  Шашки — сборка и запуск (Windows)
rem  Использование:
rem    run.bat                   — интерактивное меню (спросит Main)
rem    run.bat console demo      — консоль, AI vs AI
rem    run.bat console play      — консоль, человек vs AI
rem    run.bat console hotseat   — консоль, два игрока
rem    run.bat gui demo          — Swing, AI vs AI
rem    run.bat gui play          — Swing, человек vs AI
rem    run.bat gui hotseat       — Swing, два игрока
rem    run.bat --help            — справка
rem ============================================================

cd /d "%~dp0"

if /i "%~1"=="--help" goto :help
if /i "%~1"=="-h"     goto :help

rem --- Компиляция ---
if not exist "build" mkdir "build"

echo Компиляция...

set "SOURCES="
for /r "src" %%f in (*.java) do (
    set "SOURCES=!SOURCES! "%%f""
)

if not defined SOURCES (
    echo Не найдено ни одного .java файла в папке src
    exit /b 1
)

javac -encoding UTF-8 -d build %SOURCES%
if errorlevel 1 (
    echo Ошибка компиляции
    exit /b 1
)

rem --- Запуск ---
echo Запуск...
java -cp build org.example.Main %*
exit /b %errorlevel%

:help
echo Использование: run.bat [console^|gui] [demo^|play^|hotseat]
echo   console — консольная версия (org.example.Main)
echo   gui     — графическая версия (Swing, org.example.gui.CheckersGUI)
echo   demo    — компьютер против компьютера
echo   play    — человек против компьютера
echo   hotseat — два игрока за одним компьютером
echo.
echo Без аргументов запускается интерактивное меню.
exit /b 0