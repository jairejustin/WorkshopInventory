package models;

import java.time.LocalDateTime;

public class StockTransaction {

    public enum Type {
        ADD, UPDATE, DELETE, STOCK_IN, STOCK_OUT
    }

    private final Type type;
    private final String productId;
    private final int quantity;
    private final int sequence;
    private final LocalDateTime timestamp;

    public StockTransaction(Type type, String productId, int quantity, int sequence) {
        this(type, productId, quantity, sequence, LocalDateTime.now());
    }

    /** Used when loading saved history from a file, so the original time is kept. */
    public StockTransaction(Type type, String productId, int quantity, int sequence,
                            LocalDateTime timestamp) {
        if (type == null) {
            throw new IllegalArgumentException("Transaction type cannot be null.");
        }
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be null or empty.");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Transaction quantity cannot be negative.");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Transaction timestamp cannot be null.");
        }

        this.type = type;
        this.productId = productId.trim();
        this.quantity = quantity;
        this.sequence = sequence;
        this.timestamp = timestamp;
    }

    public Type getType() { return type; }
    public String getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public int getSequence() { return sequence; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("#%d [%s] %s %s qty=%d", sequence, timestamp.withNano(0), type, productId, quantity);
    }
}
