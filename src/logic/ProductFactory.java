package logic;

import java.util.Arrays;
import models.Actuator;
import models.Microcontroller;
import models.Product;
import models.PrototypingPart;
import models.Sensor;

public class ProductFactory {

    private static final String[] CATEGORIES = {"Microcontroller", "Actuator", "Sensor", "Prototyping Part"};

    private ProductFactory() { }

    public static String[] getCategories() {
        return Arrays.copyOf(CATEGORIES, CATEGORIES.length);
    }

    public static Product create(String category, String id, String name, double unitPrice,
                                 int quantity, int reorderLevel, String specialText, String extraText) {
        Product p = build(category, id, name, unitPrice, quantity, reorderLevel);
        p.setSpecialFieldFromText(specialText);
        if (p.hasExtraField()) {
            p.setExtraFieldFromText(extraText);
        }
        return p;
    }

    public static Product createPrototype(String category) {
        return build(category, "PROTOTYPE", "Prototype", 0, 0, 0);
    }

    private static Product build(String category, String id, String name, double unitPrice,
                                 int quantity, int reorderLevel) {
        String chosen = canonicalCategory(category);
        if (chosen.equals("Microcontroller")) {
            return new Microcontroller(id, name, unitPrice, quantity, reorderLevel, "None", 3.3);
        }
        if (chosen.equals("Actuator")) {
            return new Actuator(id, name, unitPrice, quantity, reorderLevel, 5.0);
        }
        if (chosen.equals("Sensor")) {
            return new Sensor(id, name, unitPrice, quantity, reorderLevel, "Analog");
        }
        return new PrototypingPart(id, name, unitPrice, quantity, reorderLevel, 1);
    }

    private static String canonicalCategory(String category) {
        if (category != null) {
            String input = category.trim();
            for (String known : CATEGORIES) {
                if (known.equalsIgnoreCase(input)) {
                    return known;
                }
            }
        }
        throw new IllegalArgumentException("Unknown category. Choose one of: " + String.join(", ", CATEGORIES) + ".");
    }
}