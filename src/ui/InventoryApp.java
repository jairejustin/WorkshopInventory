package ui;

import java.io.IOException;
import java.util.Scanner;
import logic.Inventory;
import logic.InventoryStorage;
import logic.ProductFactory;
import logic.SampleData;
import models.Product;

public class InventoryApp {

    private static final int MAX_INT = Integer.MAX_VALUE;

    private final Inventory inventory;
    private final InputHelper in;
    private final String savePath;

    public InventoryApp(Inventory inventory, InputHelper in, String savePath) {
        this.inventory = inventory;
        this.in = in;
        this.savePath = savePath;
    }

    public static void main(String[] args) {
        InputHelper input = new InputHelper(new Scanner(System.in));
        System.out.println("=== WORKSHOP INVENTORY ===");
        Inventory inventory = startUp(input);
        if (inventory == null) {
            return;
        }
        new InventoryApp(inventory, input, SampleData.getSavePath()).run();
    }

    private static Inventory startUp(InputHelper input) {
        try {
            Inventory loaded = SampleData.loadOrSeed();
            if (!SampleData.sampleFileExists() && loaded.getAll().length == 0) {
                System.out.println("Note: no save file or sample file found, starting with an empty inventory.");
            } else {
                System.out.println("Loaded " + loaded.getAll().length + " product(s) from " + SampleData.getSavePath());
            }
            return loaded;
        } catch (IOException e) {
            System.out.println("Could not load " + SampleData.getSavePath() + ": " + e.getMessage());
            try {
                if (input.readYesNo("Start with an empty inventory instead? Saving later will replace that file (Y/N): ")) {
                    return new Inventory();
                }
            } catch (IllegalStateException closed) {
            }
            System.out.println("Exiting without changes. Fix or delete the file and start again.");
            return null;
        }
    }

    public void run() {
        boolean done = false;
        try {
            do {
                printMenu();
                int choice = in.readInt("Choose an option: ", 0, 11);
                System.out.println();
                try {
                    switch (choice) {
                        case 1: addProduct(); break;
                        case 2: viewAll(); break;
                        case 3: search(); break;
                        case 4: updateProduct(); break;
                        case 5: deleteProduct(); break;
                        case 6: stockIn(); break;
                        case 7: stockOut(); break;
                        case 8: showLowStock(); break;
                        case 9: showSorted(); break;
                        case 10: System.out.println(inventory.getSummaryReport()); break;
                        case 11: System.out.println(inventory.getHistoryReport()); break;
                        case 0: done = saveOnExit(); break;
                        default: break;
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            } while (!done);
        } catch (IllegalStateException e) {
            System.out.println();
            System.out.println("Input ended, saving and exiting.");
            saveOnExit();
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("---------- MENU ----------");
        System.out.println(" 1. Add product");
        System.out.println(" 2. View all products");
        System.out.println(" 3. Search by name");
        System.out.println(" 4. Update product");
        System.out.println(" 5. Delete product");
        System.out.println(" 6. Stock in");
        System.out.println(" 7. Stock out");
        System.out.println(" 8. Low stock list");
        System.out.println(" 9. Sort products");
        System.out.println("10. Inventory summary");
        System.out.println("11. Transaction history");
        System.out.println(" 0. Save and exit");
    }


    private void addProduct() {
        if (inventory.isFull()) {
            System.out.println("Error: the inventory is full, delete a product first.");
            return;
        }
        String[] categories = ProductFactory.getCategories();
        System.out.println("Categories:");
        for (int i = 0; i < categories.length; i++) {
            System.out.println("  " + (i + 1) + ". " + categories[i]);
        }
        String category = categories[in.readInt("Category (1-" + categories.length + "): ", 1, categories.length) - 1];
        Product prototype = ProductFactory.createPrototype(category);

        String id = askNewId();
        String name = in.readText("Name: ");
        double price = in.readDouble("Unit price (0 or more): ", 0);
        int quantity = in.readInt("Starting quantity (0 or more): ", 0, MAX_INT);
        int reorder = in.readInt("Reorder level (0 or more): ", 0, MAX_INT);
        String special = askSpecial(prototype, null);
        String extra = "";
        if (prototype.hasExtraField()) {
            extra = askExtra(prototype, null);
        }

        Product product = ProductFactory.create(category, id, name, price, quantity, reorder, special, extra);
        inventory.addProduct(product);
        autoSave();
        System.out.println("Added " + product.getId() + " - " + product.getName() + ".");
    }

    private void viewAll() {
        Product[] all = inventory.getAll();
        if (all.length == 0) {
            System.out.println("No products yet.");
            return;
        }
        printTable(all);
    }

    private void search() {
        String text = in.readText("Search name: ");
        Product[] found = inventory.searchByName(text);
        if (found.length == 0) {
            System.out.println("No products match '" + text + "'.");
            return;
        }
        printTable(found);
    }

    private void updateProduct() {
        Product p = askExistingProduct("Product ID to update: ");
        if (p == null) {
            return;
        }
        System.out.println("Press Enter to keep the value in [brackets]. Quantity changes use stock in / stock out.");
        Product prototype = ProductFactory.createPrototype(p.getCategory());

        String name = in.readTextOrKeep("Name", p.getName());
        double price = in.readDoubleOrKeep("Unit price", p.getUnitPrice(), 0);
        int reorder = in.readIntOrKeep("Reorder level", p.getReorderLevel(), 0);
        String special = askSpecial(prototype, p.getSpecialFieldValue());
        String extra = "";
        if (p.hasExtraField()) {
            extra = askExtra(prototype, p.getExtraFieldValue());
        }

        inventory.updateProduct(p.getId(), name, price, reorder, special, extra);
        autoSave();
        System.out.println("Updated " + p.getId() + ".");
    }

    private void deleteProduct() {
        Product p = askExistingProduct("Product ID to delete: ");
        if (p == null) {
            return;
        }
        if (!in.readYesNo("Delete " + p.getId() + " - " + p.getName() + "? (Y/N): ")) {
            System.out.println("Cancelled, nothing deleted.");
            return;
        }
        inventory.deleteProduct(p.getId());
        autoSave();
        System.out.println("Deleted " + p.getId() + ".");
    }

    private void stockIn() {
        Product p = askExistingProduct("Product ID to stock in: ");
        if (p == null) {
            return;
        }
        System.out.println(p.getName() + " currently has " + p.getQuantity() + " in stock.");
        int amount = in.readInt("Quantity to add: ", 1, MAX_INT);
        inventory.stockIn(p.getId(), amount);
        autoSave();
        System.out.println("Stocked in " + amount + ". " + p.getName() + " now has " + p.getQuantity() + ".");
    }

    private void stockOut() {
        Product p = askExistingProduct("Product ID to stock out: ");
        if (p == null) {
            return;
        }
        System.out.println(p.getName() + " currently has " + p.getQuantity() + " in stock.");
        int amount = in.readInt("Quantity to remove: ", 1, MAX_INT);
        boolean low = inventory.stockOut(p.getId(), amount);
        autoSave();
        System.out.println("Stocked out " + amount + ". " + p.getName() + " now has " + p.getQuantity() + ".");
        if (low) {
            System.out.println("WARNING: LOW STOCK - " + p.getName() + " (" + p.getId() + ") is at "
                    + p.getQuantity() + ", reorder level " + p.getReorderLevel()
                    + ". Suggested restock: " + p.suggestRestockQuantity() + ".");
        }
    }

    private void showLowStock() {
        Product[] low = inventory.getLowStock();
        if (low.length == 0) {
            System.out.println("No products are low on stock.");
            return;
        }
        printTable(low);
        System.out.println("Suggested restock:");
        for (Product p : low) {
            System.out.println("  " + p.getId() + " " + p.getName() + ": order " + p.suggestRestockQuantity());
        }
    }

    private void showSorted() {
        if (inventory.getAll().length == 0) {
            System.out.println("No products yet.");
            return;
        }
        String[] keys = {Inventory.SORT_NAME, Inventory.SORT_PRICE, Inventory.SORT_QUANTITY};
        System.out.println("Sort by:  1. Name   2. Price   3. Quantity");
        int key = in.readInt("Choice (1-3): ", 1, 3);
        System.out.println("Order:    1. Ascending   2. Descending");
        int order = in.readInt("Choice (1-2): ", 1, 2);
        boolean ascending = order == 1;
        Product[] sorted = inventory.getSorted(keys[key - 1], ascending);
        String direction = "ascending";
        if (!ascending) {
            direction = "descending";
        }
        System.out.println("Sorted by " + keys[key - 1] + " (" + direction + "):");
        printTable(sorted);
    }


    private String askNewId() {
        while (true) {
            String id = in.readText("ID (e.g. MCU-010): ");
            if (inventory.findById(id) != null) {
                System.out.println("  Error: a product with ID " + id.trim().toUpperCase() + " already exists.");
            } else {
                return id;
            }
        }
    }

    private Product askExistingProduct(String prompt) {
        String id = in.readText(prompt);
        Product p = inventory.findById(id);
        if (p == null) {
            System.out.println("Error: no product found with ID " + id + ".");
        }
        return p;
    }

    private String askSpecial(Product prototype, String keep) {
        String label = capitalize(prototype.getSpecialFieldLabel());
        while (true) {
            String text;
            if (keep == null) {
                text = in.readText(label + ": ");
            } else {
                text = in.readTextOrKeep(label, keep);
            }
            try {
                prototype.setSpecialFieldFromText(text);
                return text;
            } catch (IllegalArgumentException e) {
                System.out.println("  Error: " + e.getMessage());
            }
        }
    }

    private String askExtra(Product prototype, String keep) {
        String label = capitalize(prototype.getExtraFieldLabel());
        while (true) {
            String text;
            if (keep == null) {
                text = in.readText(label + ": ");
            } else {
                text = in.readTextOrKeep(label, keep);
            }
            try {
                prototype.setExtraFieldFromText(text);
                return text;
            } catch (IllegalArgumentException e) {
                System.out.println("  Error: " + e.getMessage());
            }
        }
    }


    private void printTable(Product[] list) {
        String format = "%-8s %-16s %-24s %10s %6s %7s %-4s %s%n";
        System.out.printf(format, "ID", "Category", "Name", "Price", "Qty", "Reorder", "", "Details");
        System.out.println("-".repeat(92));
        double total = 0;
        for (Product p : list) {
            String status = "";
            if (p.isLowStock()) {
                status = "LOW";
            }
            System.out.printf(format, p.getId(), fit(p.getCategory(), 16), fit(p.getName(), 24),
                    String.format("%.2f", p.getUnitPrice()), p.getQuantity(), p.getReorderLevel(),
                    status, details(p));
            total += p.getInventoryValue();
        }
        System.out.println("-".repeat(92));
        System.out.printf("%d product(s), total value %.2f%n", list.length, total);
    }

    private String details(Product p) {
        String text = p.getSpecialFieldLabel() + ": " + p.getSpecialFieldValue();
        if (p.hasExtraField()) {
            text += ", " + p.getExtraFieldLabel() + ": " + p.getExtraFieldValue();
        }
        return text;
    }

    private String fit(String text, int width) {
        if (text.length() <= width) {
            return text;
        }
        return text.substring(0, width - 3) + "...";
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }


    private void autoSave() {
        try {
            InventoryStorage.save(inventory, savePath);
        } catch (IOException e) {
            System.out.println("Warning: could not save to " + savePath + " (" + e.getMessage() + ").");
        }
    }

    private boolean saveOnExit() {
        try {
            InventoryStorage.save(inventory, savePath);
            System.out.println("Saved to " + savePath + ". Goodbye!");
            return true;
        } catch (IOException e) {
            System.out.println("Error: could not save to " + savePath + " (" + e.getMessage() + ").");
            try {
                return in.readYesNo("Exit without saving? (Y/N): ");
            } catch (IllegalStateException closed) {
                return true;
            }
        }
    }
}