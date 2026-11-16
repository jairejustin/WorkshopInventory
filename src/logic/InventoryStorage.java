package logic;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import models.Product;
import models.StockTransaction;

public class InventoryStorage {

    private static final String HEADER = "WORKSHOP_INVENTORY_V1";

    private InventoryStorage() { }

    public static boolean exists(String path) {
        return path != null && Files.isRegularFile(Paths.get(path));
    }

    public static void save(Inventory inventory, String path) throws IOException {
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory cannot be null.");
        }
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("File path cannot be blank.");
        }
        Path target = Paths.get(path.trim());
        Path folder = target.toAbsolutePath().getParent();
        if (folder != null) {
            Files.createDirectories(folder);
        }
        Path temp = Paths.get(path.trim() + ".tmp");

        try (BufferedWriter out = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            out.write(HEADER);
            out.newLine();
            for (Product p : inventory.getAll()) {
                String extra = "";
                if (p.hasExtraField()) {
                    extra = p.getExtraFieldValue();
                }
                out.write(join("P", p.getCategory(), p.getId(), p.getName(),
                        Double.toString(p.getUnitPrice()), Integer.toString(p.getQuantity()),
                        Integer.toString(p.getReorderLevel()), p.getSpecialFieldValue(), extra));
                out.newLine();
            }
            for (StockTransaction t : inventory.getHistory()) {
                out.write(join("T", t.getType().name(), t.getProductId(),
                        Integer.toString(t.getQuantity()), Integer.toString(t.getSequence()),
                        t.getTimestamp().toString()));
                out.newLine();
            }
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    public static Inventory load(String path) throws IOException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("File path cannot be blank.");
        }
        List<String> lines = Files.readAllLines(Paths.get(path.trim()), StandardCharsets.UTF_8);
        if (lines.isEmpty() || !lines.get(0).trim().equals(HEADER)) {
            throw new IOException("Not a workshop inventory file.");
        }

        List<Product> products = new ArrayList<>();
        List<StockTransaction> history = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) {
                continue;
            }
            try {
                String[] f = splitLine(line);
                if (f[0].equals("P") && f.length == 9) {
                    products.add(ProductFactory.create(f[1], f[2], f[3], Double.parseDouble(f[4]),
                            Integer.parseInt(f[5]), Integer.parseInt(f[6]), f[7], f[8]));
                } else if (f[0].equals("T") && f.length == 6) {
                    history.add(new StockTransaction(StockTransaction.Type.valueOf(f[1]), f[2],
                            Integer.parseInt(f[3]), Integer.parseInt(f[4]), LocalDateTime.parse(f[5])));
                } else {
                    throw new IllegalArgumentException("Unrecognised line.");
                }
            } catch (IllegalArgumentException | DateTimeParseException e) {
                throw new IOException("Bad data on line " + (i + 1) + ": " + e.getMessage());
            }
        }

        Inventory inventory = new Inventory(Math.max(Inventory.DEFAULT_CAPACITY, products.size()));
        try {
            for (Product p : products) {
                inventory.restoreProduct(p);
            }
            for (StockTransaction t : history) {
                inventory.restoreTransaction(t);
            }
        } catch (IllegalArgumentException e) {
            throw new IOException(e.getMessage());
        }
        return inventory;
    }

    private static String join(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escape(fields[i]));
        }
        return sb.toString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        String v = value.replace('\r', ' ').replace('\n', ' ');
        if (v.contains(",") || v.contains("\"")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    private static String[] splitLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (inQuotes) {
            throw new IllegalArgumentException("Unclosed quote.");
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }
}
