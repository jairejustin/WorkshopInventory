package ui;

import java.util.Scanner;

public class InputHelper {

    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner cannot be null.");
        }
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Input closed.");
        }
        return scanner.nextLine().trim();
    }

    public String readText(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("  Error: this cannot be blank.");
        }
    }

    public String readTextOrKeep(String label, String current) {
        String line = readLine(label + " [" + current + "]: ");
        if (line.isEmpty()) {
            return current;
        }
        return line;
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String line = readLine(prompt).toLowerCase();
            if (line.equals("y") || line.equals("yes")) {
                return true;
            }
            if (line.equals("n") || line.equals("no")) {
                return false;
            }
            System.out.println("  Error: please answer Y or N.");
        }
    }

    public int readInt(String prompt, int min, int max) {
        return readIntInternal(prompt, min, max, false, 0);
    }

    public int readIntOrKeep(String label, int current, int min) {
        return readIntInternal(label + " [" + current + "]: ", min, Integer.MAX_VALUE, true, current);
    }

    public double readDouble(String prompt, double min) {
        return readDoubleInternal(prompt, min, false, 0);
    }

    public double readDoubleOrKeep(String label, double current, double min) {
        return readDoubleInternal(label + String.format(" [%.2f]: ", current), min, true, current);
    }

    private String formatLimit(double limit) {
        if (limit == Math.floor(limit)) {
            return String.valueOf((long) limit);
        }
        return String.valueOf(limit);
    }

    private int readIntInternal(String prompt, int min, int max, boolean canKeep, int keep) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                if (canKeep) {
                    return keep;
                }
                System.out.println("  Error: please enter a number.");
                continue;
            }
            if (!line.matches("[+-]?\\d+")) {
                System.out.println("  Error: '" + line + "' is not a whole number.");
                continue;
            }
            long value;
            try {
                value = Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println("  Error: that number is too large.");
                continue;
            }
            if (value < min || value > max) {
                if (max == Integer.MAX_VALUE) {
                    System.out.println("  Error: enter a whole number of " + min + " or more.");
                } else {
                    System.out.println("  Error: enter a whole number from " + min + " to " + max + ".");
                }
                continue;
            }
            return (int) value;
        }
    }

    private double readDoubleInternal(String prompt, double min, boolean canKeep, double keep) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                if (canKeep) {
                    return keep;
                }
                System.out.println("  Error: please enter a number.");
                continue;
            }
            if (!line.matches("[+-]?(\\d+(\\.\\d*)?|\\.\\d+)")) {
                System.out.println("  Error: '" + line + "' is not a valid number (example: 12.50).");
                continue;
            }
            double value = Double.parseDouble(line);
            if (Double.isInfinite(value)) {
                System.out.println("  Error: that number is too large.");
                continue;
            }
            if (value < min) {
                System.out.println("  Error: enter a number of " + formatLimit(min) + " or more.");
                continue;
            }
            return value;
        }
    }
}