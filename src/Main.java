import logic.*;
import models.*;

public class Main {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String label, boolean condition) {
        if (condition) { passed++; System.out.println("PASSED: " + label); }
        else           { failed++; System.out.println("FAILED: " + label); }
    }

    private static void expectReject(String label, Runnable action) {
        try {
            action.run();
            failed++;
            System.out.println("FAILED: " + label + " (was accepted)");
        } catch (IllegalArgumentException e) {
            passed++;
            System.out.println("PASSED: " + label + " -> " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Microcontroller esp32 = new Microcontroller("mcu-001", "ESP32 DevKit", 350.0, 12, 5, "wifi", 3.3);
        Actuator servo = new Actuator("ACT-001", "SG90 Servo", 65.0, 40, 10, 5.0);
        Sensor ultrasonic = new Sensor("SNS-001", "HC-SR04", 85.0, 25, 8, "Digital");
        PrototypingPart wires = new PrototypingPart("PRT-001", "Jumper Wires", 120.0, 30, 10, 40);

        System.out.println("== Shared behaviour ==");
        Product[] products = { esp32, servo, ultrasonic, wires };
        for (Product p : products) {
            System.out.printf("%s | %-15s | %-16s | %-9s: %s | restock %d%n",
                    p.getId(), p.getName(), p.getCategory(), p.getSpecialFieldLabel(),
                    p.getSpecialFieldValue(), p.suggestRestockQuantity());
        }

        check("ID trimmed + uppercased", esp32.getId().equals("MCU-001"));
        check("wireless normalized to canonical form", esp32.getWirelessSupport().equals("WiFi"));
        check("inventory value = price * qty", esp32.getInventoryValue() == 350.0 * 12);
        check("low stock false above reorder level", !esp32.isLowStock());
        check("microcontroller restock = reorder + 5", esp32.suggestRestockQuantity() == 10);
        check("sensor restock = reorder + 10", ultrasonic.suggestRestockQuantity() == 18);
        check("actuator restock = reorder * 2", servo.suggestRestockQuantity() == 20);
        check("prototyping part restock = 50", wires.suggestRestockQuantity() == 50);
        check("microcontroller label is 'wireless'", esp32.getSpecialFieldLabel().equals("wireless"));

        System.out.println("\n== Base field validation ==");
        expectReject("negative price", () -> esp32.setUnitPrice(-5));
        expectReject("NaN price", () -> esp32.setUnitPrice(Double.NaN));
        expectReject("infinite price", () -> esp32.setUnitPrice(Double.POSITIVE_INFINITY));
        expectReject("blank name", () -> servo.setName("   "));
        expectReject("negative quantity", () -> servo.setQuantity(-1));
        expectReject("negative reorder level", () -> servo.setReorderLevel(-1));
        expectReject("blank id", () -> new PrototypingPart("  ", "X", 1, 1, 1, 1));

        esp32.setUnitPrice(0);
        check("price 0 is allowed", esp32.getUnitPrice() == 0);
        esp32.setUnitPrice(350.0);
        check("failed setter leaves old value untouched", esp32.getUnitPrice() == 350.0);

        System.out.println("\n== Stock movements ==");
        servo.addStock(5);
        check("addStock increases quantity", servo.getQuantity() == 45);
        servo.removeStock(45);
        check("removeStock of exactly available gives 0", servo.getQuantity() == 0);
        check("zero stock is low stock", servo.isLowStock());
        expectReject("removeStock more than available", () -> servo.removeStock(1));
        expectReject("removeStock zero", () -> servo.removeStock(0));
        expectReject("addStock negative", () -> servo.addStock(-3));
        expectReject("addStock overflow", () -> wires.addStock(Integer.MAX_VALUE));
        check("quantity unchanged after rejected stock moves", servo.getQuantity() == 0 && wires.getQuantity() == 30);

        System.out.println("\n== Special fields: direct setters ==");
        esp32.setWirelessSupport("both");
        check("wireless 'both' -> Both", esp32.getSpecialFieldValue().equals("Both"));
        servo.setOperatingVoltage(3.3);
        check("voltage set to 3.3", servo.getOperatingVoltage() == 3.3);
        ultrasonic.setInterfaceType("i2c");
        check("interface 'i2c' -> I2C", ultrasonic.getSpecialFieldValue().equals("I2C"));
        wires.setPackSize(100);
        check("pack size set to 100", wires.getPackSize() == 100);

        expectReject("empty wireless", () -> esp32.setWirelessSupport(""));
        expectReject("unknown wireless", () -> esp32.setWirelessSupport("Carrier pigeon"));
        expectReject("zero voltage", () -> servo.setOperatingVoltage(0));
        expectReject("NaN voltage", () -> servo.setOperatingVoltage(Double.NaN));
        expectReject("infinite voltage", () -> servo.setOperatingVoltage(Double.POSITIVE_INFINITY));
        expectReject("blank interface", () -> ultrasonic.setInterfaceType("   "));
        expectReject("unknown interface", () -> ultrasonic.setInterfaceType("Telepathy"));
        expectReject("negative pack size", () -> wires.setPackSize(-5));

        check("microcontroller voltage from constructor", esp32.getOperatingVoltage() == 3.3);
        esp32.setOperatingVoltage(5.0);
        check("microcontroller voltage set to 5.0", esp32.getOperatingVoltage() == 5.0);
        expectReject("microcontroller zero voltage", () -> esp32.setOperatingVoltage(0));
        expectReject("microcontroller NaN voltage", () -> esp32.setOperatingVoltage(Double.NaN));
        expectReject("microcontroller negative voltage in constructor",
                () -> new Microcontroller("MCU-009", "Bad", 1, 1, 1, "WiFi", -3.3));
        check("failed voltage updates leave old value", esp32.getOperatingVoltage() == 5.0);

        System.out.println("\n== Special fields: setSpecialFieldFromText ==");
        esp32.setSpecialFieldFromText("None");
        check("text -> wireless", esp32.getSpecialFieldValue().equals("None"));
        servo.setSpecialFieldFromText("12V");
        check("text '12V' -> voltage 12.0", servo.getOperatingVoltage() == 12.0);
        servo.setSpecialFieldFromText(" 5 ");
        check("text ' 5 ' -> voltage 5.0", servo.getOperatingVoltage() == 5.0);
        ultrasonic.setSpecialFieldFromText("spi");
        check("text 'spi' -> SPI", ultrasonic.getSpecialFieldValue().equals("SPI"));
        wires.setSpecialFieldFromText("40 pcs");
        check("text '40 pcs' -> 40", wires.getPackSize() == 40);

        expectReject("text: letters as voltage", () -> servo.setSpecialFieldFromText("abc"));
        expectReject("text: 'NaN' as voltage", () -> servo.setSpecialFieldFromText("NaN"));
        expectReject("text: null as voltage", () -> servo.setSpecialFieldFromText(null));
        expectReject("text: letters as pack size", () -> wires.setSpecialFieldFromText("lots"));
        expectReject("text: decimal as pack size", () -> wires.setSpecialFieldFromText("2.5"));
        expectReject("text: bad wireless", () -> esp32.setSpecialFieldFromText("5G"));
        expectReject("text: bad interface", () -> ultrasonic.setSpecialFieldFromText(""));
        check("failed text updates leave old values", servo.getOperatingVoltage() == 5.0 && wires.getPackSize() == 40);

        System.out.println("\n== StockTransaction ==");
        StockTransaction t = new StockTransaction(StockTransaction.Type.STOCK_IN, "MCU-001", 5, 1);
        check("transaction getters", t.getType() == StockTransaction.Type.STOCK_IN
                && t.getProductId().equals("MCU-001") && t.getQuantity() == 5 && t.getSequence() == 1
                && t.getTimestamp() != null);
        expectReject("transaction with null type", () -> new StockTransaction(null, "A", 0, 1));
        expectReject("transaction with blank id", () -> new StockTransaction(StockTransaction.Type.ADD, " ", 0, 1));

        System.out.println("\n== ProductFactory ==");
        Product factoryMcu = ProductFactory.create("microcontroller", "mcu-002", "Pico", 250, 5, 2, "Bluetooth", "5V");
        check("create maps category & parses special/extra text",
                factoryMcu.getCategory().equals("Microcontroller")
                        && factoryMcu.getSpecialFieldValue().equals("Bluetooth")
                        && ((Microcontroller) factoryMcu).getOperatingVoltage() == 5.0);

        Product prototype = ProductFactory.createPrototype(" Sensor  ");
        check("createPrototype ignores case/space and builds placeholder",
                prototype.getId().equals("PROTOTYPE") && prototype.getSpecialFieldValue().equals("Analog"));

        expectReject("create rejects unknown category",
                () -> ProductFactory.create("Magic", "ID", "Name", 1, 1, 1, "A", "B"));
        
        expectReject("create throws on bad extra text",
                () -> ProductFactory.create("Microcontroller", "ID", "Name", 1, 1, 1, "WiFi", "NotAVoltage"));

        System.out.println("\n== Inventory ==");
        Inventory inv = new Inventory(5);
        inv.addProduct(esp32);
        inv.addProduct(servo);
        check("Inventory adds and finds by ID", inv.findById("MCU-001") == esp32);
        
        expectReject("Inventory rejects duplicate ID",
                () -> inv.addProduct(new Microcontroller(" mcu-001 ", "Copy", 1, 1, 1, "WiFi", 3.3)));
        
        inv.updateProduct("MCU-001", "ESP32 v2", 400.0, 5, "Both", "3.3V");
        check("Inventory updates product fields",
                esp32.getName().equals("ESP32 v2") && esp32.getUnitPrice() == 400.0 && esp32.getSpecialFieldValue().equals("Both"));
        
        inv.stockIn("ACT-001", 10);
        check("Inventory stockIn updates qty", servo.getQuantity() == 10);
        
        boolean low = inv.stockOut("ACT-001", 8);
        check("Inventory stockOut returns low stock status", servo.getQuantity() == 2 && low == true);
        
        StockTransaction[] history = inv.getHistory();
        check("Inventory logs history sequentially",
                history.length == 4 && history[history.length - 1].getType() == StockTransaction.Type.STOCK_OUT);
        
        check("Inventory sorting logic", inv.getSorted(Inventory.SORT_NAME, true)[0].getId().equals("ACT-001"));

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}