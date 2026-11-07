package models;

public class PrototypingPart extends Product {

    private int packSize;

    public PrototypingPart(String id, String name, double unitPrice, int quantity,
                           int reorderLevel, int packSize) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setPackSize(packSize);
    }

    public int getPackSize() {
        return packSize;
    }

    public void setPackSize(int packSize) {
        if (packSize < 1) {
            throw new IllegalArgumentException("Pack size must be at least 1.");
        }
        this.packSize = packSize;
    }

    @Override
    public String getCategory() {
        return "Prototyping Part";
    }

    @Override
    public String getSpecialFieldLabel() {
        return "pack size";
    }

    @Override
    public String getSpecialFieldValue() {
        return getPackSize() + " pcs";
    }

    @Override
    public int suggestRestockQuantity() {
        return 50;
    }

    @Override
    public String getHandlingNote() {
        return "Standard handling. Keep dry to prevent oxidation on contacts.";
    }
}
