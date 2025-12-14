package fr.inventory.billing;

import fr.inventory.item.type.ItemType;
import fr.inventory.storage.StorageLocation;
import org.json.simple.JSONArray;
import org.json.simple.parser.JSONParser;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.time.Instant;

public class BillingService {

    private final String logPath = "data/billing-log.json";

    public BillingService() {
        ensureFile();
    }

    public void logPurchase(ItemType itemType, int quantity, double unitPrice, StorageLocation destination) {
        double totalPrice = Math.round(unitPrice * quantity * 100.0) / 100.0;
        BillingEntry entry = new BillingEntry(Instant.now(), itemType, quantity, unitPrice, totalPrice, destination);
        JSONArray array = readEntries();
        array.add(entry.toJson());
        writeEntries(array);
    }

    public void displayLogs() {
        JSONArray array = readEntries();
        if (array.isEmpty()) {
            System.out.println("Aucune opération de facturation pour le moment.");
            return;
        }
        array.forEach(obj -> {
            if (obj instanceof org.json.simple.JSONObject entry) {
                System.out.println(entry.get("timestamp")
                        + " | " + entry.get("itemType")
                        + " x" + entry.get("quantity")
                        + " | unité " + entry.get("unitPrice")
                        + " | total " + entry.get("totalPrice")
                        + " -> " + entry.get("destination"));
            } else {
                System.out.println(obj.toString());
            }
        });
    }

    private void ensureFile() {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }
            File file = new File(logPath);
            if (!file.exists()) {
                try (FileWriter writer = new FileWriter(file)) {
                    writer.write("[]");
                }
            }
        } catch (Exception e) {
            System.out.println("Impossible d'initialiser le journal.");
            e.printStackTrace();
        }
    }

    private JSONArray readEntries() {
        ensureFile();
        try (FileReader reader = new FileReader(logPath)) {
            JSONParser parser = new JSONParser();
            Object parsed = parser.parse(reader);
            if (parsed instanceof JSONArray array) {
                return array;
            }
        } catch (Exception e) {
            System.out.println("Impossible de lire le journal.");
            e.printStackTrace();
        }
        return new JSONArray();
    }

    private void writeEntries(JSONArray array) {
        try (FileWriter writer = new FileWriter(logPath)) {
            writer.write(array.toJSONString());
        } catch (Exception e) {
            System.out.println("Impossible d'écrire dans le journal.");
            e.printStackTrace();
        }
    }
}
