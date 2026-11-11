package models;

import java.util.Arrays;

public class Microcontroller extends Product {

    private static final String[] WIRELESS_OPTIONS = {"WiFi", "Bluetooth", "Both", "None"};

    private String wirelessSupport;
    private double operatingVoltage;

    public Microcontroller(String id, String name, double unitPrice, int quantity,
                           int reorderLevel, String wirelessSupport, double operatingVoltage) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setWirelessSupport(wirelessSupport);
        setOperatingVoltage(operatingVoltage);
    }

    public static String[] getAllowedWirelessOptions() {
        return Arrays.copyOf(WIRELESS_OPTIONS, WIRELESS_OPTIONS.length);
    }

    public String getWirelessSupport() {
        return wirelessSupport;
    }

    public final void setWirelessSupport(String wirelessSupport) {
        if (wirelessSupport == null || wirelessSupport.trim().isEmpty()) {
            throw new IllegalArgumentException("Wireless support cannot be blank.");
        }
        String input = wirelessSupport.trim();
        for (String option : WIRELESS_OPTIONS) {
            if (option.equalsIgnoreCase(input)) {
                this.wirelessSupport = option;
                return;
            }
        }
        throw new IllegalArgumentException(
                "Wireless support must be one of: " + String.join(", ", WIRELESS_OPTIONS) + ".");
    }

    public double getOperatingVoltage() {
        return operatingVoltage;
    }

    public final void setOperatingVoltage(double operatingVoltage) {
        if (Double.isNaN(operatingVoltage) || Double.isInfinite(operatingVoltage) || operatingVoltage <= 0) {
            throw new IllegalArgumentException("Operating voltage must be a valid number greater than zero.");
        }
        this.operatingVoltage = operatingVoltage;
    }

    @Override
    public String getCategory() {
        return "Microcontroller";
    }

    @Override
    public String getSpecialFieldLabel() {
        return "wireless";
    }

    @Override
    public String getSpecialFieldValue() {
        return getWirelessSupport();
    }

    @Override
    public void setSpecialFieldFromText(String text) {
        setWirelessSupport(text);
    }

    @Override
    public boolean hasExtraField() {
        return true;
    }

    @Override
    public String getExtraFieldLabel() {
        return "voltage";
    }

    @Override
    public String getExtraFieldValue() {
        return getOperatingVoltage() + "V";
    }

    @Override
    public void setExtraFieldFromText(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Operating voltage cannot be blank.");
        }
        String cleaned = text.trim();
        if (cleaned.toLowerCase().endsWith("v")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1).trim();
        }
        try {
            setOperatingVoltage(Double.parseDouble(cleaned));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Operating voltage must be a number (e.g. 5 or 3.3V).");
        }
    }

    @Override
    public int suggestRestockQuantity() {
        return getReorderLevel() + 5;
    }
}