package logic;

import java.util.Arrays;
import models.Product;
import models.StockTransaction;
public class Inventory {

    public static final String SORT_NAME = "NAME";
    public static final String SORT_PRICE = "PRICE";
    public static final String SORT_QUANTITY = "QUANTITY";

    public static final int DEFAULT_CAPACITY = 100;
    private static final int START_HISTORY_SIZE = 50;

    private Product[] products;
    private int productCount;

    private StockTransaction[] transactions;
    private int transactionCount;
    private int nextSequence;

    public Inventory() {
        this(DEFAULT_CAPACITY);
    }

    public Inventory(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1.");
        }
        products = new Product[capacity];
        productCount = 0;

        transactions = new StockTransaction[START_HISTORY_SIZE];
        transactionCount = 0;
        nextSequence = 1;
    }

    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (findById(product.getId()) != null) {
            throw new IllegalArgumentException("A product with ID " + product.getId() + " already exists.");
        }
        if (productCount == products.length) {
            throw new IllegalArgumentException("Inventory is full (" + products.length + " products maximum).");
        }

        products[productCount] = product;
        productCount++;
        log(StockTransaction.Type.ADD, product.getId(), 0);
    }

    public boolean isFull() {
        return productCount == products.length;
    }

    public Product findById(String id) {
        int index = indexOf(id);
        if (index == -1) {
            return null;
        }
        return products[index];
    }

    public Product[] searchByName(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Search text cannot be blank.");
        }
        String needle = text.trim().toLowerCase();
        int matches = 0;
        for (int i = 0; i < productCount; i++) {
            if (products[i].getName().toLowerCase().contains(needle)) {
                matches++;
            }
        }
        Product[] results = new Product[matches];
        int next = 0;
        for (int i = 0; i < productCount; i++) {
            if (products[i].getName().toLowerCase().contains(needle)) {
                results[next] = products[i];
                next++;
            }
        }
        return results;
    }

    public void updateProduct(String id, String name, double unitPrice, int reorderLevel,
                              String specialText, String extraText) {
        Product p = requireProduct(id);

        String oldName = p.getName();
        double oldPrice = p.getUnitPrice();
        int oldReorder = p.getReorderLevel();
        String oldSpecial = p.getSpecialFieldValue();
        String oldExtra = p.getExtraFieldValue();

        try {
            p.setName(name);
            p.setUnitPrice(unitPrice);
            p.setReorderLevel(reorderLevel);
            p.setSpecialFieldFromText(specialText);
            if (p.hasExtraField()) {
                p.setExtraFieldFromText(extraText);
            }
        } catch (IllegalArgumentException e) {
            p.setName(oldName);
            p.setUnitPrice(oldPrice);
            p.setReorderLevel(oldReorder);
            p.setSpecialFieldFromText(oldSpecial);
            if (p.hasExtraField()) {
                p.setExtraFieldFromText(oldExtra);
            }
            throw e;
        }

        log(StockTransaction.Type.UPDATE, p.getId(), 0);
    }

    public void deleteProduct(String id) {
        int index = indexOf(id);
        if (index == -1) {
            throw new IllegalArgumentException(noSuchProductMessage(id));
        }

        String deletedId = products[index].getId();
        for (int i = index; i < productCount - 1; i++) {
            products[i] = products[i + 1];
        }
        products[productCount - 1] = null;
        productCount--;
        log(StockTransaction.Type.DELETE, deletedId, 0);
    }

    public void stockIn(String id, int quantity) {
        Product p = requireProduct(id);
        p.addStock(quantity);
        log(StockTransaction.Type.STOCK_IN, p.getId(), quantity);
    }

    public boolean stockOut(String id, int quantity) {
        Product p = requireProduct(id);
        p.removeStock(quantity);
        log(StockTransaction.Type.STOCK_OUT, p.getId(), quantity);
        return p.isLowStock();
    }

    public Product[] getAll() {
        return Arrays.copyOf(products, productCount);
    }

    public Product[] getLowStock() {
        int lowCount = 0;
        for (int i = 0; i < productCount; i++) {
            if (products[i].isLowStock()) {
                lowCount++;
            }
        }
        Product[] low = new Product[lowCount];
        int next = 0;
        for (int i = 0; i < productCount; i++) {
            if (products[i].isLowStock()) {
                low[next] = products[i];
                next++;
            }
        }
        return low;
    }

    public Product[] getSorted(String sortBy, boolean ascending) {
        if (!SORT_NAME.equals(sortBy) && !SORT_PRICE.equals(sortBy) && !SORT_QUANTITY.equals(sortBy)) {
            throw new IllegalArgumentException("Sort must be NAME, PRICE or QUANTITY.");
        }
        int direction = 1;
        if (!ascending) {
            direction = -1;
        }

        Product[] sorted = getAll();
        for (int pass = 0; pass < sorted.length - 1; pass++) {
            for (int i = 0; i < sorted.length - 1 - pass; i++) {
                if (compare(sorted[i], sorted[i + 1], sortBy) * direction > 0) {
                    Product temp = sorted[i];
                    sorted[i] = sorted[i + 1];
                    sorted[i + 1] = temp;
                }
            }
        }
        return sorted;
    }

    private int compare(Product a, Product b, String sortBy) {
        if (SORT_NAME.equals(sortBy)) {
            return a.getName().compareToIgnoreCase(b.getName());
        }
        if (SORT_PRICE.equals(sortBy)) {
            return Double.compare(a.getUnitPrice(), b.getUnitPrice());
        }
        return Integer.compare(a.getQuantity(), b.getQuantity());
    }

    public StockTransaction[] getHistory() {
        return Arrays.copyOf(transactions, transactionCount);
    }

    public String getHistoryReport() {
        String nl = System.lineSeparator();
        StringBuilder sb = new StringBuilder();
        sb.append("=== TRANSACTION HISTORY (").append(transactionCount).append(") ===").append(nl);
        if (transactionCount == 0) {
            sb.append("  (no transactions yet)").append(nl);
        }
        for (int i = 0; i < transactionCount; i++) {
            sb.append("  ").append(transactions[i]).append(nl);
        }
        return sb.toString();
    }

    public double getTotalValue() {
        return sumValueFrom(0);
    }

    private double sumValueFrom(int index) {
        if (index >= productCount) {
            return 0;
        }
        return products[index].getInventoryValue() + sumValueFrom(index + 1);
    }

    public String getSummaryReport() {
        String nl = System.lineSeparator();
        String[] categories = ProductFactory.getCategories();
        int[] counts = new int[categories.length];
        double[] values = new double[categories.length];
        int totalUnits = 0;

        for (int i = 0; i < productCount; i++) {
            Product p = products[i];
            totalUnits += p.getQuantity();
            for (int c = 0; c < categories.length; c++) {
                if (categories[c].equals(p.getCategory())) {
                    counts[c]++;
                    values[c] += p.getInventoryValue();
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== INVENTORY SUMMARY ===").append(nl);
        sb.append(String.format("Total products : %d%n", productCount));
        sb.append(String.format("Total units    : %d%n", totalUnits));
        sb.append(String.format("Total value    : %.2f%n", getTotalValue()));

        sb.append(nl).append("By category:").append(nl);
        for (int c = 0; c < categories.length; c++) {
            sb.append(String.format("  %-18s %3d product(s)   value %.2f%n", categories[c], counts[c], values[c]));
        }

        Product[] low = getLowStock();
        sb.append(nl).append("Low stock (").append(low.length).append("):").append(nl);
        if (low.length == 0) {
            sb.append("  (none)").append(nl);
        }
        for (int i = 0; i < low.length; i++) {
            sb.append(String.format("  %-8s %-26s qty %d (reorder at %d)%n",
                    low[i].getId(), low[i].getName(), low[i].getQuantity(), low[i].getReorderLevel()));
        }
        return sb.toString();
    }

    private int indexOf(String id) {
        if (id == null) {
            return -1;
        }
        String wanted = id.trim();
        for (int i = 0; i < productCount; i++) {
            if (products[i].getId().equalsIgnoreCase(wanted)) {
                return i;
            }
        }
        return -1;
    }

    private Product requireProduct(String id) {
        Product p = findById(id);
        if (p == null) {
            throw new IllegalArgumentException(noSuchProductMessage(id));
        }
        return p;
    }

    private String noSuchProductMessage(String id) {
        if (id == null) {
            return "No product found with ID null.";
        }
        return "No product found with ID " + id.trim() + ".";
    }

    private void log(StockTransaction.Type type, String productId, int quantity) {
        saveTransaction(new StockTransaction(type, productId, quantity, nextSequence));
        nextSequence++;
    }

    private void saveTransaction(StockTransaction t) {
        if (transactionCount == transactions.length) {
            StockTransaction[] bigger = new StockTransaction[transactions.length * 2];
            for (int i = 0; i < transactionCount; i++) {
                bigger[i] = transactions[i];
            }
            transactions = bigger;
        }
        transactions[transactionCount] = t;
        transactionCount++;
    }
    
    void restoreProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (findById(product.getId()) != null) {
            throw new IllegalArgumentException("Duplicate product ID in file: " + product.getId() + ".");
        }
        if (productCount == products.length) {
            throw new IllegalArgumentException("Inventory is full (" + products.length + " products maximum).");
        }
        products[productCount] = product;
        productCount++;
    }

    void restoreTransaction(StockTransaction t) {
        if (t == null) {
            throw new IllegalArgumentException("Transaction cannot be null.");
        }
        saveTransaction(t);
        if (t.getSequence() >= nextSequence) {
            nextSequence = t.getSequence() + 1;
        }
    }
}