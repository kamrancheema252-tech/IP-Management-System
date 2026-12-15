@echo off
rem ============================================================
rem  IP Management System - Web Console
rem  Builds the sources, starts the built-in HTTP server and
rem  opens http://localhost:8080 in the default browser.
rem ============================================================
title IP Management System - Web Console
cd /d "%~dp0"

where javac >nul 2>&1
if errorlevel 1 (
    echo.
    echo [ERROR] Java JDK not found.
    echo Install JDK 17 or newer and add it to PATH, then try again.
    echo.
    pause
    exit /b 1
)

if not exist "web\index.html" (
    echo.
    echo [ERROR] web\index.html is missing. The "web" folder must stay
    echo next to this script.
    echo.
    pause
    exit /b 1
)

if not exist "out" mkdir out

echo Building...
javac -encoding UTF-8 -cp "lib\*" -d out src\*.java
if errorlevel 1 (
    echo.
    echo [ERROR] Build failed - see the messages above.
    pause
    exit /b 1
)

echo Starting server at http://localhost:8080 ...
java -cp "out;lib\*" WebServer --open

echo.
echo Server stopped.
pause
