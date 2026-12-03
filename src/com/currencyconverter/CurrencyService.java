package com.currencyconverter;

import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

/**
 * Fetches live exchange rates from open.er-api.com and caches them locally.
 */
public class CurrencyService {

    private static final String API_URL = "https://open.er-api.com/v6/latest/";
    private static final Path CACHE_FILE = Paths.get("data", "rates_cache.json");
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private HttpClient httpClient;

    // Create HttpClient only when a live network call is needed
    private synchronized HttpClient getHttpClient() {
        if (httpClient == null) {
            httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
        }
        return httpClient;
    }

    /**
     * Calls the free exchange rate API and saves the result to local cache.
     */
    public ExchangeRate fetchLiveRates(String baseCurrency) throws IOException, InterruptedException {
        URI uri = URI.create(API_URL + baseCurrency.toUpperCase());
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(TIMEOUT)
                .GET()
                .build();

        HttpResponse<String> response = getHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Server returned HTTP error " + response.statusCode());
        }

        JSONObject json = new JSONObject(response.body());
        if (!"success".equalsIgnoreCase(json.optString("result"))) {
            String errorType = json.optString("error-type", "unknown-error");
            throw new IOException("API error: " + errorType);
        }

        ExchangeRate liveRates = ExchangeRate.fromJson(json, false);
        saveToCache(liveRates);
        return liveRates;
    }

    /**
     * Saves the latest rates to data/rates_cache.json for offline use.
     */
    public void saveToCache(ExchangeRate rate) throws IOException {
        Files.createDirectories(CACHE_FILE.getParent());
        Files.writeString(CACHE_FILE, rate.toJson().toString(2));
    }

    /**
     * Loads the last saved rates from data/rates_cache.json, or returns null if none exists.
     */
    public ExchangeRate loadFromCache() throws IOException {
        if (!Files.exists(CACHE_FILE)) {
            return null;
        }
        String text = Files.readString(CACHE_FILE);
        if (text.isBlank()) {
            return null;
        }
        return ExchangeRate.fromJson(new JSONObject(text), true);
    }
}
