@echo off
setlocal
cd /d "%~dp0"

set "JAVAC="
set "JAR="

where javac >nul 2>nul
if %errorlevel%==0 (
    set "JAVAC=javac"
    set "JAR=jar"
) else if exist "C:\Users\moksh\.gemini\antigravity\brain\3c2f6598-b330-4cdf-b423-7c3b91aae3c7\scratch\jdk\jdk-21.0.13.1+2\bin\javac.exe" (
    set "JAVAC=C:\Users\moksh\.gemini\antigravity\brain\3c2f6598-b330-4cdf-b423-7c3b91aae3c7\scratch\jdk\jdk-21.0.13.1+2\bin\javac.exe"
    set "JAR=C:\Users\moksh\.gemini\antigravity\brain\3c2f6598-b330-4cdf-b423-7c3b91aae3c7\scratch\jdk\jdk-21.0.13.1+2\bin\jar.exe"
) else (
    echo javac was not found. Please install JDK 17+ and add it to PATH.
    exit /b 1
)

if exist "out" rmdir /s /q "out"
mkdir "out"
if not exist "dist" mkdir "dist"

echo Compiling Java source files...
"%JAVAC%" -cp "lib/json-20251224.jar" -d out src\com\currencyconverter\*.java
if errorlevel 1 (
    echo Compilation failed.
    exit /b 1
)

echo Bundling org.json into standalone JAR...
pushd out
"%JAR%" xf "..\lib\json-20251224.jar" org
popd

(
    echo Manifest-Version: 1.0
    echo Main-Class: com.currencyconverter.Main
) > out\MANIFEST.MF

"%JAR%" cfm dist\CurrencyConverter.jar out\MANIFEST.MF -C out com -C out org
if errorlevel 1 (
    echo Packaging JAR failed.
    exit /b 1
)

echo Build succeeded: dist\CurrencyConverter.jar
endlocal
