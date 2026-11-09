package models;

import java.util.List;

public class Microcontroller extends Product {

    private static final List<String> WIRELESS_OPTIONS = List.of("WiFi", "Bluetooth", "Both", "None");

    private String wirelessSupport;
    private double operatingVoltage;

    public Microcontroller(String id, String name, double unitPrice, int quantity,
                           int reorderLevel, String wirelessSupport, double operatingVoltage) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setWirelessSupport(wirelessSupport);
        setOperatingVoltage(operatingVoltage);
    }

    public static List<String> getAllowedWirelessOptions() {
        return WIRELESS_OPTIONS;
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
    public int suggestRestockQuantity() {
        return getReorderLevel() + 5;
    }
}