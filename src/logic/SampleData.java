package logic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class SampleData {

    private static final String SAMPLE_NAME = "sample_inventory.csv";
    private static final String SAVE_NAME = "inventory.csv";

    private SampleData() { }

    public static String getDataDir() {
        if (Files.isDirectory(Paths.get("data"))) {
            return "data";
        }
        if (Files.isDirectory(Paths.get("..", "data"))) {
            return "../data";
        }
        return "data";
    }

    public static String getSamplePath() {
        return getDataDir() + "/" + SAMPLE_NAME;
    }

    public static String getSavePath() {
        return getDataDir() + "/" + SAVE_NAME;
    }

    public static boolean sampleFileExists() {
        return InventoryStorage.exists(getSamplePath());
    }

    public static Inventory create() throws IOException {
        if (!sampleFileExists()) {
            return new Inventory();
        }
        return InventoryStorage.load(getSamplePath());
    }

    public static Inventory loadOrSeed() throws IOException {
        return loadOrSeed(getSavePath());
    }

    public static Inventory loadOrSeed(String savePath) throws IOException {
        if (InventoryStorage.exists(savePath)) {
            return InventoryStorage.load(savePath);
        }
        Inventory inventory = create();
        if (sampleFileExists()) {
            InventoryStorage.save(inventory, savePath);
        }
        return inventory;
    }
}
