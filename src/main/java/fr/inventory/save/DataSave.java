package fr.inventory.save;

import fr.inventory.TerminalFacade;
import fr.inventory.item.AbstractItem;
import fr.inventory.item.decorator.EnchantedItem;
import fr.inventory.item.decorator.EnchantmentType;
import fr.inventory.item.decorator.ItemDecorator;
import fr.inventory.item.type.ItemType;
import fr.inventory.storage.Storage;
import fr.inventory.storage.StorageLocation;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.Map;
import java.util.UUID;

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
                System.out.println("Fichier de sauvegarde créé : " + file.getName());
                try (FileWriter writer = new FileWriter(filePath)) {
                    writer.write("{\"inventory\":[]}");
                    writer.write("{\"stock\":{}}");
                }

            }

            FileWriter writer = new FileWriter(filePath);
            JSONObject jsonObject = new JSONObject();

            JSONObject storageObject = new JSONObject();
            for (Map.Entry<StorageLocation, Storage> entry : facade.getInventoryService().getStorages().entrySet()) {
                JSONArray storageItems = new JSONArray();
                for (AbstractItem item : entry.getValue().getItems()) {
                    JSONObject itemJson = new JSONObject();
                    itemJson.put("id", item.getId().toString());
                    itemJson.put("type", item.getItemType().name());
                    itemJson.put("level", item.getLevel());

                    JSONObject decorators = serializeDecorators(item);
                    if (!decorators.isEmpty()) {
                        itemJson.put("decorators", decorators);
                    }

                    storageItems.add(itemJson);
                }
                storageObject.put(entry.getKey().name(), storageItems);
            }

            JSONObject stockObject = new JSONObject();
            facade.getStockService().getItemStock().forEach((itemType, quantity) -> stockObject.put(itemType.name(), quantity));

            jsonObject.put("storages", storageObject);
            jsonObject.put("stock", stockObject);
            writer.write(jsonObject.toJSONString());
            writer.close();

        } catch (Exception e) {
            System.out.println("Une erreur est survenue lors de l'écriture de la sauvegarde.");
            e.printStackTrace();
        }
    }

    public void load(TerminalFacade facade) {
        File file = new File(filePath);

        if (file.exists()) {
            // Prevent crash if file is empty
            if (file.length() == 0) {
                System.out.println("La sauvegarde est vide. Chargement ignoré.");
                return;
            }

            try (FileReader reader = new FileReader(file)) {
                JSONParser parser = new JSONParser();
                JSONObject jsonObject = (JSONObject) parser.parse(reader);

                JSONObject storageObject = (JSONObject) jsonObject.get("storages");
                if (storageObject != null) {
                    storageObject.forEach((key, value) -> {
                        StorageLocation location = StorageLocation.fromString(key.toString());
                        if (location == null) {
                            System.out.println("Emplacement inconnu dans la sauvegarde : " + key);
                            return;
                        }
                        JSONArray itemsArray = (JSONArray) value;
                        if (itemsArray == null) {
                            return;
                        }
                        itemsArray.forEach(obj -> loadItem(facade, location, (JSONObject) obj));
                    });
                } else {
                    // Backward compatibility with legacy save schema
                    JSONArray inventoryArray = (JSONArray) jsonObject.get("inventory");
                    if (inventoryArray != null) {
                        inventoryArray.forEach(obj -> loadLegacyItem(facade, (JSONObject) obj));
                    }
                }

                facade.getStockService().getItemStock().clear();
                JSONObject stockObject = (JSONObject) jsonObject.get("stock");
                if (stockObject != null) {
                    stockObject.forEach((key, value) -> {
                        String type = (String) key;
                        long quantity = value instanceof Long ? (Long) value : ((Number) value).longValue();
                        ItemType itemType = ItemType.valueOf(type);
                        facade.getStockService().addStock(itemType, (int) quantity);
                    });
                }

                System.out.println("Inventaire chargé avec succès.");
            } catch (Exception e) {
                facade.getStockService().populateInitialStock();
                System.out.println("Une erreur est survenue pendant le chargement de la sauvegarde.");
                e.printStackTrace();
            }

        } else {
            facade.getStockService().populateInitialStock();
            System.out.println("Aucune sauvegarde trouvée, génération d'un stock initial.");
        }
    }

    public static DataSave getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new DataSave();
        }
        return INSTANCE;
    }

    private void loadItem(TerminalFacade facade, StorageLocation location, JSONObject itemJson) {
        try {
            String type = (String) itemJson.get("type");
            ItemType itemType = ItemType.valueOf(type);
            AbstractItem item = facade.getFactory().createItem(itemType);

            Object idObj = itemJson.get("id");
            if (idObj != null) {
                item.setCustomId(UUID.fromString(idObj.toString()));
            }

            Object levelObj = itemJson.get("level");
            if (levelObj instanceof Number levelNumber) {
                item.setLevel(levelNumber.intValue());
            }

            JSONObject decorators = (JSONObject) itemJson.get("decorators");
            if (decorators != null) {
                String enchantment = (String) decorators.get("enchantment");
                if (enchantment != null) {
                    try {
                        item = new EnchantedItem(item, EnchantmentType.valueOf(enchantment));
                    } catch (IllegalArgumentException ignored) {
                        System.out.println("Enchantement inconnu dans la sauvegarde : " + enchantment);
                    }
                }
            }

            facade.getInventoryService().add(item, location);
        } catch (Exception e) {
            System.out.println("Impossible de charger un item depuis la sauvegarde.");
            e.printStackTrace();
        }
    }

    private void loadLegacyItem(TerminalFacade facade, JSONObject legacyJson) {
        if (legacyJson == null) {
            return;
        }
        String type = (String) legacyJson.get("type");
        if (type == null) {
            return;
        }
        ItemType itemType = ItemType.valueOf(type);
        AbstractItem item = facade.getFactory().createItem(itemType);
        facade.getInventoryService().add(item, StorageLocation.PLAYER_BAG);
    }

    private JSONObject serializeDecorators(AbstractItem item) {
        JSONObject decorators = new JSONObject();
        AbstractItem cursor = item;
        while (cursor instanceof ItemDecorator decorator) {
            if (decorator instanceof EnchantedItem enchanted) {
                decorators.put("enchantment", enchanted.getEnchantmentType().name());
            }
            cursor = decorator.getInnerItem();
        }
        return decorators;
    }
}
