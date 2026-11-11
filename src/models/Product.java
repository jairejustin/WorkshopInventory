package models;

import java.util.Locale;

/**
 * Base class for everything stocked in the workshop.
 * Decisions:
 *  - IDs are trimmed and stored UPPERCASE, so "mcu-001" and "MCU-001" are the same product.
 *  - The ID never changes after creation.
 *  - Unit price may be 0 (free samples / donated parts) but never negative, NaN or infinite.
 *  - Quantity can never go below 0. Use addStock / removeStock for stock movements.
 */
public abstract class Product {

    private final String id;
    private String name;
    private double unitPrice;
    private int quantity;
    private int reorderLevel;

    public Product(String id, String name, double unitPrice, int quantity, int reorderLevel) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        this.id = id.trim().toUpperCase(Locale.ROOT);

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

    public final void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty.");
        }
        this.name = name.trim();
    }

    public final void setUnitPrice(double unitPrice) {
        if (Double.isNaN(unitPrice) || Double.isInfinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException("Unit price must be a valid, non-negative number.");
        }
        this.unitPrice = unitPrice;
    }

    public final void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        this.quantity = quantity;
    }

    public final void setReorderLevel(int reorderLevel) {
        if (reorderLevel < 0) {
            throw new IllegalArgumentException("Reorder level cannot be negative.");
        }
        this.reorderLevel = reorderLevel;
    }

    public final void addStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Stock-in amount must be greater than zero.");
        }
        if ((long) quantity + amount > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Stock-in would exceed the maximum quantity.");
        }
        quantity += amount;
    }

    public final void removeStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Stock-out amount must be greater than zero.");
        }
        if (amount > quantity) {
            throw new IllegalArgumentException(
                    "Insufficient stock: requested " + amount + ", available " + quantity + ".");
        }
        quantity -= amount;
    }

    public double getInventoryValue() {
        return unitPrice * quantity;
    }

    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }

    public abstract String getCategory();
    public abstract String getSpecialFieldLabel();
    public abstract String getSpecialFieldValue();
    public abstract void setSpecialFieldFromText(String text);
    public abstract int suggestRestockQuantity();
    
    public boolean hasExtraField() {
        return false;
    }

    public String getExtraFieldLabel() {
        return null;
    }

    public String getExtraFieldValue() {
        return null;
    }

    public void setExtraFieldFromText(String text) {
        // Do nothing by default
    }

    @Override
    public String toString() {
        return String.format("Product [id=%s, name=%s, price=%.2f, qty=%d, reorderLevel=%d]",
                id, name, unitPrice, quantity, reorderLevel);
    }
}