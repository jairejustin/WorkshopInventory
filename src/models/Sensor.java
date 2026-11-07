package models;

public class Sensor extends Product {

    private String interfaceType;

    public Sensor(String id, String name, double unitPrice, int quantity,
                  int reorderLevel, String interfaceType) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setInterfaceType(interfaceType);
    }

    public String getInterfaceType() {
        return interfaceType;
    }

    public void setInterfaceType(String interfaceType) {
        if (interfaceType == null || interfaceType.trim().isEmpty()) {
            throw new IllegalArgumentException("Interface type cannot be blank.");
        }
        this.interfaceType = interfaceType.trim();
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
    public int suggestRestockQuantity() {
        return getReorderLevel() + 10;
    }

    @Override
    public String getHandlingNote() {
        return "Sensitive to physical shock and moisture.";
    }
}
