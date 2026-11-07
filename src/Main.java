import models.*;

public class Main {

    public static void main(String[] args) {

        Microcontroller esp32 = new Microcontroller("MCU-001", "ESP32 DevKit", 350.0, 12, 5, "WiFi+BLE");
        Actuator servo = new Actuator("ACT-001", "SG90 Servo", 65.0, 40, 10, 5.0);
        Sensor ultrasonic = new Sensor("SNS-001", "HC-SR04", 85.0, 25, 8, "Digital");
        PrototypingPart wires = new PrototypingPart("PRT-001", "Jumper Wires", 120.0, 30, 10, 40);

        Product[] products = { esp32, servo, ultrasonic, wires };

        System.out.println("Shared methods lng");
        for (Product p : products) {
            System.out.println(p.getId() + " | " + p.getName());
            System.out.println("  category : " + p.getCategory());
            System.out.println("  unit cost: $" + p.getUnitPrice());
            System.out.println("  value    : $" + p.getInventoryValue());
            System.out.println("  restock  : " + p.suggestRestockQuantity());
            System.out.println("  note     : " + p.getHandlingNote());
            System.out.println("  low stock: " + p.isLowStock());
            System.out.printf("  %-9s: %s\n", p.getSpecialFieldLabel(), p.getSpecialFieldValue());
        }

        System.out.println("\nBase Fields");
        try {
            esp32.setUnitPrice(-5);
            System.out.println("FAILED: Allowed negative price");
        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: Rejected negative price -> " + e.getMessage());
        }

        try {
            servo.setName("   ");
            System.out.println("FAILED: Allowed blank name");
        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: Rejected blank name -> " + e.getMessage());
        }

        System.out.println("\nSpecialized Fields");

        esp32.setWirelessSupport("WiFi Only");
        servo.setOperatingVoltage(3.3);
        ultrasonic.setInterfaceType("I2C");
        wires.setPackSize(100);

        System.out.println("PASSED");

        System.out.println("ESP32 details: " + esp32.getSpecialFieldLabel() + " = " + esp32.getSpecialFieldValue());
        System.out.println("Servo details: " + servo.getSpecialFieldLabel() + " = " + servo.getSpecialFieldValue());
        System.out.println("Sensor details: " + ultrasonic.getSpecialFieldLabel() + " = " + ultrasonic.getSpecialFieldValue());
        System.out.println("Wires details: " + wires.getSpecialFieldLabel() + " = " + wires.getSpecialFieldValue());

        System.out.println("\nSpecialized fields, invalid inputs");

        try {
            esp32.setWirelessSupport("");
            System.out.println("FAILED: Allowed empty wireless support");
        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: Rejected empty wireless support -> " + e.getMessage());
        }

        try {
            servo.setOperatingVoltage(0);
            System.out.println("FAILED: Allowed zero voltage");
        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: Rejected zero voltage -> " + e.getMessage());
        }

        try {
            ultrasonic.setInterfaceType("   ");
            System.out.println("FAILED: Allowed blank interface type");
        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: Rejected blank interface type -> " + e.getMessage());
        }

        try {
            wires.setPackSize(-5);
            System.out.println("FAILED: Allowed negative pack size");
        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: Rejected negative pack size -> " + e.getMessage());
        }
    }
}
