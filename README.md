# Currency Converter (Java Swing)

A desktop Currency Converter built in Java 17+ and Java Swing with live exchange rates, offline caching, and conversion history.

## Features
- **Live Exchange Rates:** Fetches real-time rates from the free, keyless `open.er-api.com` API using `java.net.http.HttpClient`.
- **22 Popular Currencies:** Includes USD, INR, EUR, GBP, JPY, AUD, CAD, CHF, CNY, SGD, AED, SAR, and more.
- **Input Validation:** Accepts positive numbers only (blocks empty input, letters, zero, and negative values).
- **Quick Swap:** Instantly reverses From and To currencies.
- **Offline Mode (Local Cache):** Automatically saves the latest rate snapshot to `data/rates_cache.json` and uses cross-rate calculation when offline.
- **Conversion History:** Stores the last 10 conversions in `data/conversion_history.json` and displays them in a table.
- **Non-Blocking UI:** Runs all API requests on a background thread using `SwingWorker`.

## Project Structure
```text
currency-converter/
├── lib/
│   └── json-20251224.jar
├── src/
│   └── com/
│       └── currencyconverter/
│           ├── Main.java
│           ├── MainFrame.java
│           ├── CurrencyService.java
│           ├── ExchangeRate.java
│           └── HistoryManager.java
├── dist/
│   └── CurrencyConverter.jar
├── build.bat
└── run.bat
```

## How to Run

### Option 1: Double-Click / Run Standalone JAR (Java 17+ required)
```bash
java -jar dist/CurrencyConverter.jar
```
Or double-click `run.bat` on Windows.

### Option 2: Compile from Source
```bash
mkdir out
javac -cp "lib/json-20251224.jar" -d out src/com/currencyconverter/*.java
java -cp "out;lib/json-20251224.jar" com.currencyconverter.Main
```

## Attribution
Exchange rates provided by [ExchangeRate-API](https://www.exchangerate-api.com) (`open.er-api.com`).
