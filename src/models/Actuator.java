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

    public void setOperatingVoltage(double operatingVoltage) {
        if (operatingVoltage <= 0) {
            throw new IllegalArgumentException("Operating voltage must be greater than zero.");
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

    @Override
    public int suggestRestockQuantity() {
        return getReorderLevel() * 2;
    }

    @Override
    public String getHandlingNote() {
        return "IDK";
    }
}
