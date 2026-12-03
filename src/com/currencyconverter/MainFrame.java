package com.currencyconverter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.net.ConnectException;
import java.net.UnknownHostException;
import java.net.http.HttpTimeoutException;
import java.nio.channels.UnresolvedAddressException;
import java.text.DecimalFormat;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Main Swing window for the Currency Converter application.
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    // Simple slate & blue color palette
    private static final Color BG_BASE = new Color(241, 245, 249);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BG_SOFT = new Color(248, 250, 252);
    private static final Color BORDER_GRAY = new Color(226, 232, 240);
    private static final Color BORDER_DARK = new Color(203, 213, 225);

    private static final Color PRIMARY_BLUE = new Color(37, 99, 235);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color GREEN = new Color(22, 163, 74);
    private static final Color AMBER = new Color(217, 119, 6);
    private static final Color RED = new Color(220, 38, 38);

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 19);
    private static final Font FONT_CARD_HEAD = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FONT_RESULT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,##0.00");
    private static final DecimalFormat RATE_FMT = new DecimalFormat("#,##0.0000");

    // 22 popular currencies (first 3 letters are the ISO code)
    private static final String[] CURRENCIES = {
            "USD - US Dollar", "INR - Indian Rupee", "EUR - Euro",
            "GBP - British Pound", "JPY - Japanese Yen", "AUD - Australian Dollar",
            "CAD - Canadian Dollar", "CHF - Swiss Franc", "CNY - Chinese Yuan",
            "SGD - Singapore Dollar", "AED - UAE Dirham", "SAR - Saudi Riyal",
            "NZD - New Zealand Dollar", "HKD - Hong Kong Dollar", "KRW - South Korean Won",
            "SEK - Swedish Krona", "NOK - Norwegian Krone", "MXN - Mexican Peso",
            "BRL - Brazilian Real", "ZAR - South African Rand", "THB - Thai Baht",
            "MYR - Malaysian Ringgit"
    };

    private static final String[] TABLE_COLUMNS = {
            "Time", "Amount", "From", "To", "Rate", "Result"
    };

    private final transient CurrencyService currencyService = new CurrencyService();
    private final transient HistoryManager historyManager = new HistoryManager();

    private JTextField amountField;
    private JComboBox<String> fromBox;
    private JComboBox<String> toBox;
    private JButton convertBtn;
    private JButton swapBtn;
    private JButton refreshBtn;

    private JLabel badgeLabel;
    private JLabel resultLabel;
    private JLabel rateLabel;
    private JLabel updatedLabel;
    private JLabel statusLabel;
    private DefaultTableModel tableModel;

    public MainFrame() {
        setTitle("Currency Converter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 620);
        setMinimumSize(new Dimension(740, 560));
        setLocationRelativeTo(null);

        buildUI();
        loadSavedData();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG_BASE);
        root.setBorder(new EmptyBorder(16, 18, 12, 18));

        root.add(createHeaderCard(), BorderLayout.NORTH);
        root.add(createCenterArea(), BorderLayout.CENTER);
        root.add(createFooter(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel createHeaderCard() {
        JPanel card = createCard(new BorderLayout(12, 0));

        JLabel title = new JLabel("Currency Converter");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Live Exchange Rates & Offline Cache");
        subtitle.setFont(FONT_SMALL);
        subtitle.setForeground(TEXT_MUTED);

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        left.add(title);
        left.add(subtitle);

        badgeLabel = new JLabel("READY", SwingConstants.CENTER);
        badgeLabel.setFont(FONT_BOLD);
        badgeLabel.setOpaque(true);
        badgeLabel.setBackground(BG_SOFT);
        badgeLabel.setForeground(TEXT_DARK);
        badgeLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_DARK),
                new EmptyBorder(4, 10, 4, 10)
        ));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        right.setOpaque(false);
        right.add(badgeLabel);

        card.add(left, BorderLayout.WEST);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private JPanel createCenterArea() {
        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);

        JPanel topCards = new JPanel(new GridLayout(1, 2, 14, 0));
        topCards.setOpaque(false);
        topCards.add(createConverterCard());
        topCards.add(createResultCard());

        center.add(topCards, BorderLayout.NORTH);
        center.add(createHistoryCard(), BorderLayout.CENTER);
        return center;
    }

    private JPanel createConverterCard() {
        JPanel card = createCard(new BorderLayout(0, 12));
        card.add(createSectionTitle("Convert Currency"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 1, 0, 10));
        form.setOpaque(false);

        // 1. Amount input
        amountField = new JTextField();
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        amountField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_DARK),
                new EmptyBorder(6, 10, 6, 10)
        ));
        amountField.addActionListener(e -> onConvert());
        form.add(labeledField("Amount", amountField));

        // 2. From currency
        fromBox = new JComboBox<>(CURRENCIES);
        fromBox.setFont(FONT_BODY);
        fromBox.setBackground(Color.WHITE);
        fromBox.setSelectedIndex(0); // USD
        form.add(labeledField("From Currency", fromBox));

        // 3. To currency + Swap button
        toBox = new JComboBox<>(CURRENCIES);
        toBox.setFont(FONT_BODY);
        toBox.setBackground(Color.WHITE);
        toBox.setSelectedIndex(1); // INR

        swapBtn = createButton("Swap", BG_SOFT, TEXT_DARK, BORDER_DARK);
        swapBtn.addActionListener(e -> onSwap());

        JPanel toRow = new JPanel(new BorderLayout(8, 0));
        toRow.setOpaque(false);
        toRow.add(toBox, BorderLayout.CENTER);
        toRow.add(swapBtn, BorderLayout.EAST);
        form.add(labeledField("To Currency", toRow));

        // 4. Convert & Refresh buttons
        convertBtn = createButton("Convert Currency", PRIMARY_BLUE, Color.WHITE, PRIMARY_BLUE);
        convertBtn.addActionListener(e -> onConvert());

        refreshBtn = createButton("Refresh Rates", BG_SOFT, TEXT_DARK, BORDER_DARK);
        refreshBtn.addActionListener(e -> onRefresh());

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        buttons.add(convertBtn);
        buttons.add(refreshBtn);
        form.add(buttons);

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel createResultCard() {
        JPanel card = createCard(new BorderLayout(0, 12));
        card.add(createSectionTitle("Conversion Summary"), BorderLayout.NORTH);

        // Highlight box for converted amount
        JPanel highlight = new JPanel(new GridLayout(2, 1, 0, 4));
        highlight.setBackground(BG_SOFT);
        highlight.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY),
                new EmptyBorder(14, 14, 14, 14)
        ));

        JLabel caption = new JLabel("CONVERTED AMOUNT");
        caption.setFont(FONT_BOLD);
        caption.setForeground(TEXT_MUTED);

        resultLabel = new JLabel("--");
        resultLabel.setFont(FONT_RESULT);
        resultLabel.setForeground(PRIMARY_BLUE);

        highlight.add(caption);
        highlight.add(resultLabel);

        // Info lines below highlight box
        rateLabel = new JLabel("Exchange Rate: --");
        rateLabel.setFont(FONT_BODY);
        rateLabel.setForeground(TEXT_DARK);

        updatedLabel = new JLabel("Last Updated: Not loaded yet");
        updatedLabel.setFont(FONT_SMALL);
        updatedLabel.setForeground(TEXT_MUTED);

        statusLabel = new JLabel("Status: Ready");
        statusLabel.setFont(FONT_SMALL);
        statusLabel.setForeground(TEXT_MUTED);

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 6));
        info.setOpaque(false);
        info.add(rateLabel);
        info.add(updatedLabel);
        info.add(statusLabel);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(highlight, BorderLayout.NORTH);
        body.add(info, BorderLayout.CENTER);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createHistoryCard() {
        JPanel card = createCard(new BorderLayout(0, 10));

        JButton clearBtn = createButton("Clear History", Color.WHITE, RED, BORDER_DARK);
        clearBtn.addActionListener(e -> onClearHistory());

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(createSectionTitle("Conversion History (Last 10)"), BorderLayout.WEST);
        header.add(clearBtn, BorderLayout.EAST);

        tableModel = new DefaultTableModel(TABLE_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setFont(FONT_BODY);
        table.setRowHeight(26);
        table.setGridColor(BORDER_GRAY);
        table.getTableHeader().setFont(FONT_BOLD);
        table.setFillsViewportHeight(true);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_GRAY));

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JLabel createFooter() {
        JLabel footer = new JLabel("Exchange rates powered by ExchangeRate-API (open.er-api.com)");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(TEXT_MUTED);
        return footer;
    }

    // --- Small UI Helper Methods ---

    private JPanel createCard(BorderLayout layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY),
                new EmptyBorder(14, 16, 14, 16)
        ));
        return panel;
    }

    private JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_CARD_HEAD);
        label.setForeground(TEXT_DARK);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_GRAY),
                new EmptyBorder(0, 0, 8, 0)
        ));
        return label;
    }

    private JPanel labeledField(String title, java.awt.Component input) {
        JPanel box = new JPanel(new BorderLayout(0, 4));
        box.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setFont(FONT_BOLD);
        label.setForeground(TEXT_DARK);
        box.add(label, BorderLayout.NORTH);
        box.add(input, BorderLayout.CENTER);
        return box;
    }

    private JButton createButton(String text, Color bg, Color fg, Color borderColor) {
        JButton btn = new JButton(text);
        btn.setUI(new BasicButtonUI());
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(7, 14, 7, 14)
        ));
        return btn;
    }

    // --- Event Handlers & Business Logic ---

    private void loadSavedData() {
        refreshHistoryTable();
        try {
            ExchangeRate cached = currencyService.loadFromCache();
            if (cached != null) {
                updatedLabel.setText("Last Updated: " + cached.getLastUpdatedUtc() + " (Cached)");
                setStatus("Loaded saved rates from cache.", TEXT_MUTED, "CACHE READY");
            }
        } catch (IOException ex) {
            setStatus("Ready", TEXT_MUTED, "READY");
        }
    }

    private void onConvert() {
        Double amount = validateAmount();
        if (amount == null) {
            return;
        }
        String from = getCode(fromBox);
        String to = getCode(toBox);
        fetchRatesInBackground(from, amount, to);
    }

    private void onRefresh() {
        fetchRatesInBackground(getCode(fromBox), null, null);
    }

    private void onSwap() {
        int fromIndex = fromBox.getSelectedIndex();
        fromBox.setSelectedIndex(toBox.getSelectedIndex());
        toBox.setSelectedIndex(fromIndex);
        setStatus("Swapped currencies. Click Convert Currency.", TEXT_MUTED, badgeLabel.getText());
    }

    private void onClearHistory() {
        if (historyManager.getRecords().isEmpty()) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Clear conversion history?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            historyManager.clearHistory();
            refreshHistoryTable();
        }
    }

    private Double validateAmount() {
        String input = amountField.getText().trim();
        if (input.isEmpty()) {
            showWarning("Please enter an amount.");
            return null;
        }
        if (!input.matches("^-?\\d+(\\.\\d+)?$")) {
            showWarning("Please enter numbers only (e.g., 100 or 250.50).");
            return null;
        }
        double value = Double.parseDouble(input);
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
            showWarning("Amount must be greater than 0. Negative numbers are not allowed.");
            return null;
        }
        return value;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.WARNING_MESSAGE);
        amountField.requestFocusInWindow();
        amountField.selectAll();
    }

    /**
     * Runs the HTTP API call in a background thread (SwingWorker) so the UI stays responsive.
     */
    private void fetchRatesInBackground(String fromCode, Double amount, String toCode) {
        setButtonsEnabled(false);
        setStatus("Fetching live exchange rates...", PRIMARY_BLUE, "LOADING...");

        SwingWorker<RateResult, Void> worker = new SwingWorker<>() {
            @Override
            protected RateResult doInBackground() throws Exception {
                try {
                    return new RateResult(currencyService.fetchLiveRates(fromCode), null);
                } catch (Exception apiError) {
                    ExchangeRate cached = currencyService.loadFromCache();
                    if (cached != null) {
                        return new RateResult(cached, friendlyError(apiError));
                    }
                    throw apiError;
                }
            }

            @Override
            protected void done() {
                setButtonsEnabled(true);
                try {
                    RateResult res = get();
                    ExchangeRate rates = res.rate();
                    String sourceTag = rates.isFromCache() ? " (Cached)" : " (Live)";
                    updatedLabel.setText("Last Updated: " + rates.getLastUpdatedUtc() + sourceTag);

                    if (amount != null && toCode != null) {
                        double rate = rates.getRate(fromCode, toCode);
                        double converted = amount * rate;

                        resultLabel.setText(MONEY_FMT.format(converted) + " " + toCode);
                        rateLabel.setText("Exchange Rate: 1 " + fromCode + " = " + RATE_FMT.format(rate) + " " + toCode);

                        historyManager.addConversion(amount, fromCode, toCode, rate, converted);
                        refreshHistoryTable();
                    }

                    if (res.warning() != null) {
                        setStatus("Offline mode: using cached rates (" + res.warning() + ")", AMBER, "OFFLINE CACHE");
                    } else {
                        setStatus("Rates updated from live API.", GREEN, "LIVE");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    setStatus("Request interrupted.", RED, "ERROR");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    String msg = friendlyError(cause);
                    setStatus("Error: " + msg, RED, "ERROR");
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            msg + "\nNo cached rates are available offline. Check your internet connection.",
                            "Connection Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        worker.execute();
    }

    private void refreshHistoryTable() {
        tableModel.setRowCount(0);
        List<HistoryManager.ConversionRecord> records = historyManager.getRecords();
        for (HistoryManager.ConversionRecord r : records) {
            tableModel.addRow(new Object[]{
                    r.getTimestamp(),
                    MONEY_FMT.format(r.getAmount()),
                    r.getFromCurrency(),
                    r.getToCurrency(),
                    RATE_FMT.format(r.getRateUsed()),
                    MONEY_FMT.format(r.getConvertedAmount())
            });
        }
    }

    private String getCode(JComboBox<String> box) {
        String selected = (String) box.getSelectedItem();
        return (selected != null && selected.length() >= 3) ? selected.substring(0, 3) : "USD";
    }

    private void setButtonsEnabled(boolean enabled) {
        convertBtn.setEnabled(enabled);
        refreshBtn.setEnabled(enabled);
        swapBtn.setEnabled(enabled);
    }

    private void setStatus(String message, Color color, String badgeText) {
        statusLabel.setText("Status: " + message);
        statusLabel.setForeground(color);
        badgeLabel.setText(badgeText);
        badgeLabel.setForeground(color);
    }

    private String friendlyError(Throwable error) {
        for (Throwable t = error; t != null; t = t.getCause()) {
            if (t instanceof UnknownHostException || t instanceof UnresolvedAddressException) {
                return "No internet connection";
            }
            if (t instanceof ConnectException) {
                return "Cannot reach exchange rate server";
            }
            if (t instanceof HttpTimeoutException) {
                return "Request timed out";
            }
        }
        return error.getMessage() != null ? error.getMessage() : "Unable to fetch rates";
    }

    private record RateResult(ExchangeRate rate, String warning) {
    }
}
