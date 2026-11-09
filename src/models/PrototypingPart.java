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

    public final void setPackSize(int packSize) {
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
    public void setSpecialFieldFromText(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Pack size cannot be blank.");
        }
        String cleaned = text.trim();
        if (cleaned.toLowerCase().endsWith("pcs")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3).trim();
        }
        try {
            setPackSize(Integer.parseInt(cleaned));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Pack size must be a whole number (e.g. 40 or 40 pcs).");
        }
    }

    @Override
    public int suggestRestockQuantity() {
        return 50;
    }
}