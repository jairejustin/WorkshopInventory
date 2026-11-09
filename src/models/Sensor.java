package models;

import java.util.List;

public class Sensor extends Product {

    private static final List<String> INTERFACE_OPTIONS = List.of("I2C", "SPI", "UART", "Analog", "Digital");

    private String interfaceType;

    public Sensor(String id, String name, double unitPrice, int quantity,
                  int reorderLevel, String interfaceType) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setInterfaceType(interfaceType);
    }

    public static List<String> getAllowedInterfaceOptions() {
        return INTERFACE_OPTIONS;
    }

    public String getInterfaceType() {
        return interfaceType;
    }

    public final void setInterfaceType(String interfaceType) {
        if (interfaceType == null || interfaceType.trim().isEmpty()) {
            throw new IllegalArgumentException("Interface type cannot be blank.");
        }
        String input = interfaceType.trim();
        for (String option : INTERFACE_OPTIONS) {
            if (option.equalsIgnoreCase(input)) {
                this.interfaceType = option;
                return;
            }
        }
        throw new IllegalArgumentException(
                "Interface type must be one of: " + String.join(", ", INTERFACE_OPTIONS) + ".");
    }

    @Override
    public String getCategory() {
        return "Sensor";
    }

    @Override
    public String getSpecialFieldLabel() {
        return "interface";
    }

    @Override
    public String getSpecialFieldValue() {
        return getInterfaceType();
    }

    @Override
    public void setSpecialFieldFromText(String text) {
        setInterfaceType(text);
    }

    @Override
    public int suggestRestockQuantity() {
        return getReorderLevel() + 10;
    }
}