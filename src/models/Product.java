package models;

public abstract class Product {

    private String id;
    private String name;
    private double unitPrice;
    private int quantity;
    private int reorderLevel;

    public Product(String id, String name, double unitPrice, int quantity, int reorderLevel) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        this.id = id.trim();
        setName(name);
        setUnitPrice(unitPrice);
        setQuantity(quantity);
        setReorderLevel(reorderLevel);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public int getReorderLevel() { return reorderLevel; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty.");
        }
        this.name = name.trim();
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice < 0 || Double.isNaN(unitPrice) || Double.isInfinite(unitPrice)) {
            throw new IllegalArgumentException("Unit price must be a valid, non-negative number.");
        }
        this.unitPrice = unitPrice;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        this.quantity = quantity;
    }

    public void setReorderLevel(int reorderLevel) {
        if (reorderLevel < 0) {
            throw new IllegalArgumentException("Reorder level cannot be negative.");
        }
        this.reorderLevel = reorderLevel;
    }

    public double getInventoryValue() {
        return this.unitPrice * this.quantity;
    }

    public boolean isLowStock() {
        return this.quantity <= this.reorderLevel;
    }

    public abstract String getCategory();
    public abstract String getSpecialFieldLabel();
    public abstract String getSpecialFieldValue();
    public abstract int suggestRestockQuantity();
    public abstract String getHandlingNote();

    @Override
    public String toString() {
        return String.format("Product [id=%s, name=%s, price=$%.2f, qty=%d, reorderLevel=%d]",
                id, name, unitPrice, quantity, reorderLevel);
    }
}
