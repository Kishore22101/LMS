@echo off
title Library Management System — Setup
echo ============================================
echo   Library Management System — Setup
echo ============================================
echo.

REM Create required folders
if not exist lib mkdir lib
if not exist out mkdir out

REM Download SQLite JDBC if missing
if not exist lib\sqlite-jdbc.jar (
    echo [1/3] Downloading SQLite JDBC driver...
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.1.0/sqlite-jdbc-3.45.1.0.jar' -OutFile 'lib\sqlite-jdbc.jar' -UseBasicParsing"
    if not exist lib\sqlite-jdbc.jar (
        echo.
        echo ERROR: Download failed.
        echo Please download manually from:
        echo   https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.1.0/sqlite-jdbc-3.45.1.0.jar
        echo Copy it to:  lib\sqlite-jdbc.jar
        pause
        exit /b 1
    )
    echo     SQLite JDBC downloaded OK.
) else (
    echo [1/3] SQLite JDBC already present, skipping download.
)

REM Download SLF4J API if missing (required by sqlite-jdbc)
if not exist lib\slf4j-api.jar (
    echo [1/3] Downloading SLF4J API...
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.13/slf4j-api-2.0.13.jar' -OutFile 'lib\slf4j-api.jar' -UseBasicParsing"
    if not exist lib\slf4j-api.jar (
        echo ERROR: Could not download slf4j-api.jar
        pause
        exit /b 1
    )
)

REM Download SLF4J Simple if missing (logging backend)
if not exist lib\slf4j-simple.jar (
    echo [1/3] Downloading SLF4J Simple...
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.13/slf4j-simple-2.0.13.jar' -OutFile 'lib\slf4j-simple.jar' -UseBasicParsing"
    if not exist lib\slf4j-simple.jar (
        echo ERROR: Could not download slf4j-simple.jar
        pause
        exit /b 1
    )
)

echo.
echo [2/3] Collecting Java source files...
dir /s /b src\*.java > sources.txt 2>nul
if not exist sources.txt (
    echo ERROR: No .java files found under src\
    pause
    exit /b 1
)

echo [3/3] Compiling...
javac -encoding UTF-8 -cp "lib\*" -d out @sources.txt
del sources.txt

if errorlevel 1 (
    echo.
    echo COMPILATION FAILED — see errors above.
    pause
    exit /b 1
)

echo.
echo ============================================
echo   Build successful!  Run:  run.bat
echo ============================================
pause
