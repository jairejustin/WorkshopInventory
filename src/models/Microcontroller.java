package models;

public class Microcontroller extends Product {

    private String wirelessSupport;

    public Microcontroller(String id, String name, double unitPrice, int quantity,
                           int reorderLevel, String wirelessSupport) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setWirelessSupport(wirelessSupport);
    }

    public String getWirelessSupport() {
        return wirelessSupport;
    }

    public void setWirelessSupport(String wirelessSupport) {
        if (wirelessSupport == null || wirelessSupport.trim().isEmpty()) {
            throw new IllegalArgumentException("Wireless support description cannot be blank.");
        }
        this.wirelessSupport = wirelessSupport.trim();
    }

    @Override
    public String getCategory() {
        return "Microcontroller";
    }

    @Override
    public String getSpecialFieldLabel() {
        return "wifi mode";
    }

    @Override
    public String getSpecialFieldValue() {
        return getWirelessSupport();
    }

    @Override
    public int suggestRestockQuantity() {
        return getReorderLevel() + 5;
    }

    @Override
    public String getHandlingNote() {
        return "Static sensitive";
    }
}
