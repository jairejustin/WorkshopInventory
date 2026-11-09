package models;

public class Actuator extends Product {

    private double operatingVoltage;

    public Actuator(String id, String name, double unitPrice, int quantity,
                    int reorderLevel, double operatingVoltage) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setOperatingVoltage(operatingVoltage);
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
        return "Actuator";
    }

    @Override
    public String getSpecialFieldLabel() {
        return "voltage";
    }

    @Override
    public String getSpecialFieldValue() {
        return getOperatingVoltage() + "V";
    }

    /** Accepts "5", "3.3" or "12V" (trailing V is optional). */
    @Override
    public void setSpecialFieldFromText(String text) {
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

    /** Twice the reorder level, but never less than 10 (so a reorder level of 0 doesn't suggest 0). */
    @Override
    public int suggestRestockQuantity() {
        return Math.max(getReorderLevel() * 2, 10);
    }
}