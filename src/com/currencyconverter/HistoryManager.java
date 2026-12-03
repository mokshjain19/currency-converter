package com.currencyconverter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Keeps the last 10 conversions in memory and saves them to data/conversion_history.json.
 */
public class HistoryManager {

    private static final int MAX_RECORDS = 10;
    private static final Path HISTORY_FILE = Paths.get("data", "conversion_history.json");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final List<ConversionRecord> records = new ArrayList<>();

    public HistoryManager() {
        loadHistory();
    }

    /**
     * Adds a conversion to the top of the list and trims older entries past 10.
     */
    public void addConversion(double amount, String from, String to, double rate, double result) {
        String time = LocalDateTime.now().format(TIME_FORMAT);
        records.add(0, new ConversionRecord(time, amount, from, to, rate, result));

        while (records.size() > MAX_RECORDS) {
            records.remove(records.size() - 1);
        }
        saveHistory();
    }

    public List<ConversionRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }

    public void clearHistory() {
        records.clear();
        saveHistory();
    }

    private void loadHistory() {
        if (!Files.exists(HISTORY_FILE)) {
            return;
        }
        try {
            String text = Files.readString(HISTORY_FILE);
            if (text.isBlank()) {
                return;
            }
            JSONArray array = new JSONArray(text);
            int count = Math.min(array.length(), MAX_RECORDS);
            for (int i = 0; i < count; i++) {
                JSONObject obj = array.getJSONObject(i);
                records.add(new ConversionRecord(
                        obj.getString("timestamp"),
                        obj.getDouble("amount"),
                        obj.getString("fromCurrency"),
                        obj.getString("toCurrency"),
                        obj.getDouble("rateUsed"),
                        obj.getDouble("convertedAmount")
                ));
            }
        } catch (Exception ex) {
            records.clear();
        }
    }

    private void saveHistory() {
        try {
            Files.createDirectories(HISTORY_FILE.getParent());
            JSONArray array = new JSONArray();
            for (ConversionRecord r : records) {
                JSONObject obj = new JSONObject();
                obj.put("timestamp", r.timestamp);
                obj.put("amount", r.amount);
                obj.put("fromCurrency", r.fromCurrency);
                obj.put("toCurrency", r.toCurrency);
                obj.put("rateUsed", r.rateUsed);
                obj.put("convertedAmount", r.convertedAmount);
                array.put(obj);
            }
            Files.writeString(HISTORY_FILE, array.toString(2));
        } catch (IOException ex) {
            System.err.println("Could not save history: " + ex.getMessage());
        }
    }

    /**
     * One conversion entry shown in the history table.
     */
    public static class ConversionRecord {
        private final String timestamp;
        private final double amount;
        private final String fromCurrency;
        private final String toCurrency;
        private final double rateUsed;
        private final double convertedAmount;

        public ConversionRecord(String timestamp, double amount, String fromCurrency,
                                String toCurrency, double rateUsed, double convertedAmount) {
            this.timestamp = timestamp;
            this.amount = amount;
            this.fromCurrency = fromCurrency;
            this.toCurrency = toCurrency;
            this.rateUsed = rateUsed;
            this.convertedAmount = convertedAmount;
        }

        public String getTimestamp() { return timestamp; }
        public double getAmount() { return amount; }
        public String getFromCurrency() { return fromCurrency; }
        public String getToCurrency() { return toCurrency; }
        public double getRateUsed() { return rateUsed; }
        public double getConvertedAmount() { return convertedAmount; }
    }
}
