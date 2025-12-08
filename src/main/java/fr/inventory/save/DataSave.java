package fr.inventory.save;

import fr.inventory.TerminalFacade;
import fr.inventory.item.AbstractItem;
import fr.inventory.item.type.ItemType;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class DataSave {

    private static DataSave INSTANCE;

    private final String filePath = "data/save.json";

    public DataSave() {
        INSTANCE = this;
    }

    public void save(TerminalFacade facade) {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }

            File file = new File(filePath);
            if (file.createNewFile()) {
                System.out.println("Save file created: " + file.getName());
                try (FileWriter writer = new FileWriter(filePath)) {
                    writer.write("{\"inventory\":[]}");
                    writer.write("{\"stock\":{}}");
                }

            }

            FileWriter writer = new FileWriter(filePath);
            JSONObject jsonObject = new JSONObject();
            JSONArray inventoryArray = new JSONArray();

            for (AbstractItem item : facade.getInventoryService().getItems()) {
                JSONObject itemJson = new JSONObject();
                itemJson.put("type", item.getItemType().name());
                inventoryArray.add(itemJson);
            }

            JSONObject stockObject = new JSONObject();
            facade.getStockService().getItemStock().forEach((itemType, quantity) -> stockObject.put(itemType.name(), quantity));

            jsonObject.put("inventory", inventoryArray);
            jsonObject.put("stock", stockObject);
            writer.write(jsonObject.toJSONString());
            writer.close();

        } catch (Exception e) {
            System.out.println("An error occurred while creating the save file.");
            e.printStackTrace();
        }
    }

    public void load(TerminalFacade facade) {
        File file = new File(filePath);

        if (file.exists()) {
            // Prevent crash if file is empty
            if (file.length() == 0) {
                System.out.println("Save file is empty. Skipping load.");
                return;
            }

            try (FileReader reader = new FileReader(file)) {
                JSONParser parser = new JSONParser();
                JSONObject jsonObject = (JSONObject) parser.parse(reader);

                JSONArray inventoryArray = (JSONArray) jsonObject.get("inventory");
                if (inventoryArray == null) {
                    System.out.println("Save file is corrupted or invalid. Skipping load.");
                    return;
                }

                for (Object itemObj : inventoryArray) {
                    JSONObject itemJson = (JSONObject) itemObj;
                    String type = (String) itemJson.get("type");

                    ItemType itemType = ItemType.valueOf(type);
                    AbstractItem item = facade.getFactory().createItem(itemType);
                    facade.getInventoryService().add(item);
                }

                JSONObject stockObject = (JSONObject) jsonObject.get("stock");
                if (stockObject != null) {
                    stockObject.forEach((key, value) -> {
                        String type = (String) key;
                        long quantity = (Long) value;
                        ItemType itemType = ItemType.valueOf(type);
                        facade.getStockService().addStock(itemType, (int) quantity);
                    });
                }

                System.out.println("Inventory loaded successfully.");
            } catch (Exception e) {
                facade.getStockService().populateInitialStock();
                System.out.println("An error occurred while loading the save file.");
                e.printStackTrace();
            }

        } else {
            facade.getStockService().populateInitialStock();
            System.out.println("Save file does not exist. Skipping load.");
        }
    }

    public static DataSave getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new DataSave();
        }
        return INSTANCE;
    }
}
