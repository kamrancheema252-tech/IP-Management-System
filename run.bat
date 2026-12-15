@echo off
rem ============================================================
rem  IP Management System - Desktop App (Java Swing)
rem  Compiles the sources in src\ and launches the GUI.
rem ============================================================
title IP Management System - Desktop App
cd /d "%~dp0"

where javac >nul 2>&1
if errorlevel 1 (
    echo.
    echo [ERROR] Java JDK not found.
    echo Install JDK 8 or newer and add it to PATH, then try again.
    echo.
    pause
    exit /b 1
)

if not exist "lib\mysql-connector.jar" (
    echo.
    echo [ERROR] lib\mysql-connector.jar is missing.
    echo Download it from https://dev.mysql.com/downloads/connector/j/
    echo and place it inside the lib folder.
    echo.
    pause
    exit /b 1
)

if not exist "out" mkdir out

echo Compiling source files...
javac -encoding UTF-8 -cp "lib\*" -d out src\*.java
if errorlevel 1 (
    echo.
    echo [ERROR] Compilation failed - see the messages above.
    pause
    exit /b 1
)

echo Starting application...
start "" javaw -Dfile.encoding=UTF-8 -cp "out;lib\*" MainApp
exit /b 0
