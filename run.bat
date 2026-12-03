@echo off
setlocal
cd /d "%~dp0"

set "JAVA_BIN="
where javaw >nul 2>nul
if %errorlevel%==0 (
    set "JAVA_BIN=javaw"
) else if exist "C:\Users\moksh\.gemini\antigravity\brain\3c2f6598-b330-4cdf-b423-7c3b91aae3c7\scratch\jdk\jdk-21.0.13.1+2\bin\javaw.exe" (
    set "JAVA_BIN=C:\Users\moksh\.gemini\antigravity\brain\3c2f6598-b330-4cdf-b423-7c3b91aae3c7\scratch\jdk\jdk-21.0.13.1+2\bin\javaw.exe"
) else (
    echo Java 17 or later was not found on PATH.
    echo Please install JDK 17+ and ensure java/javaw is on your PATH.
    pause
    exit /b 1
)

start "" "%JAVA_BIN%" -jar "%~dp0dist\CurrencyConverter.jar"
