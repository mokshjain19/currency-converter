package com.currencyconverter;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Stores exchange rates for one base currency and calculates conversions.
 */
public class ExchangeRate {

    private final String baseCode;
    private final String lastUpdatedUtc;
    private final Map<String, Double> rates;
    private final boolean fromCache;

    public ExchangeRate(String baseCode, String lastUpdatedUtc, Map<String, Double> rates, boolean fromCache) {
        this.baseCode = baseCode.toUpperCase();
        this.lastUpdatedUtc = lastUpdatedUtc;
        this.rates = new HashMap<>(rates);
        this.fromCache = fromCache;
    }

    public String getBaseCode() {
        return baseCode;
    }

    public String getLastUpdatedUtc() {
        return lastUpdatedUtc;
    }

    public boolean isFromCache() {
        return fromCache;
    }

    /**
     * Returns the exchange rate from one currency to another.
     * Supports cross-rates so offline conversions work for any pair.
     */
    public double getRate(String fromCurrency, String toCurrency) {
        String from = fromCurrency.toUpperCase();
        String to = toCurrency.toUpperCase();

        if (from.equals(to)) {
            return 1.0;
        }
        if (from.equals(baseCode) && rates.containsKey(to)) {
            return rates.get(to);
        }
        if (rates.containsKey(from) && rates.containsKey(to) && rates.get(from) > 0) {
            return rates.get(to) / rates.get(from);
        }

        throw new IllegalArgumentException("Rate not available for " + from + " to " + to);
    }

    /**
     * Converts this object to JSON so it can be saved in the cache file.
     */
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("base_code", baseCode);
        json.put("time_last_update_utc", lastUpdatedUtc);
        json.put("rates", new JSONObject(rates));
        return json;
    }

    /**
     * Builds an ExchangeRate object from a JSON response or cache file.
     */
    public static ExchangeRate fromJson(JSONObject json, boolean fromCache) {
        String base = json.getString("base_code");
        String updated = json.optString("time_last_update_utc", "Unknown");

        JSONObject ratesJson = json.getJSONObject("rates");
        Map<String, Double> rateMap = new HashMap<>();
        for (String code : ratesJson.keySet()) {
            rateMap.put(code.toUpperCase(), ratesJson.getDouble(code));
        }

        return new ExchangeRate(base, updated, rateMap, fromCache);
    }
}
