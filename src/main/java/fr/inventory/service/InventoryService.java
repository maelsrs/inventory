package fr.inventory.service;

import fr.inventory.item.AbstractItem;
import fr.inventory.item.decorator.Damageable;
import fr.inventory.item.decorator.EnchantedItem;
import fr.inventory.item.decorator.EnchantmentType;
import fr.inventory.item.decorator.Healable;
import fr.inventory.item.decorator.ItemDecorator;
import fr.inventory.item.decorator.Protective;
import fr.inventory.inventory.Inventory;
import fr.inventory.storage.Storage;
import fr.inventory.storage.StorageLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class InventoryService {

    private final Inventory modularInventory;

    public InventoryService() {
        this.modularInventory = new Inventory();
    }

    public void displayInventory() {
        displayStorage(StorageLocation.PLAYER_BAG);
    }

    public void displayStorage(StorageLocation location) {
        if (location == null) {
            location = StorageLocation.PLAYER_BAG;
        }
        Storage storage = modularInventory.getStorage(location);
        System.out.println(location.getLabel() + " (" + storage.getItems().size() + " objet)");
        if (storage.getItems().isEmpty()) {
            System.out.println("- Vide");
            return;
        }

        for (AbstractItem item : storage.getItems()) {
            System.out.println("- " + describeItem(item));
        }
    }

    public void add(AbstractItem item) {
        add(item, StorageLocation.PLAYER_BAG);
    }

    public void add(AbstractItem item, StorageLocation location) {
        if (location == null) {
            location = StorageLocation.PLAYER_BAG;
        }
        modularInventory.getStorage(location).add(item);
    }

    public boolean transfer(UUID itemId, StorageLocation source, StorageLocation target) {
        if (source == target) {
            return false;
        }
        Storage sourceStorage = modularInventory.getStorage(source);
        Storage targetStorage = modularInventory.getStorage(target);
        AbstractItem item = sourceStorage.find(itemId);
        if (item == null) {
            return false;
        }
        sourceStorage.remove(itemId);
        targetStorage.add(item);
        return true;
    }

    public AbstractItem findItem(UUID itemId) {
        for (Storage storage : modularInventory.getStorages().values()) {
            AbstractItem item = storage.find(itemId);
            if (item != null) {
                return item;
            }
        }
        return null;
    }

    public StorageLocation findLocation(UUID itemId) {
        for (Map.Entry<StorageLocation, Storage> entry : modularInventory.getStorages().entrySet()) {
            if (entry.getValue().find(itemId) != null) {
                return entry.getKey();
            }
        }
        return null;
    }

    public boolean applyEnchantment(UUID itemId, EnchantmentType enchantmentType) {
        StorageLocation location = findLocation(itemId);
        if (location == null) {
            return false;
        }
        Storage storage = modularInventory.getStorage(location);
        AbstractItem current = storage.find(itemId);
        if (current == null) {
            return false;
        }
        AbstractItem enchanted = new EnchantedItem(current, enchantmentType);
        return storage.replace(itemId, enchanted);
    }

    public List<AbstractItem> getItems(StorageLocation location) {
        if (location == null) {
            location = StorageLocation.PLAYER_BAG;
        }
        return Collections.unmodifiableList(modularInventory.getStorage(location).getItems());
    }

    public Map<StorageLocation, Storage> getStorages() {
        return modularInventory.getStorages();
    }

    public String describeItem(AbstractItem item) {
        String baseDescription = item.getItemType().getName()
                + " [" + item.getRarity().name() + "] lvl " + item.getLevel()
                + " id=" + item.getId();
        String decorators = describeDecorators(item);
        String traits = describeTraits(item);
        if (decorators.isEmpty()) {
            return baseDescription + traits;
        }
        return baseDescription + " " + decorators + traits;
    }

    private String describeDecorators(AbstractItem item) {
        List<String> descriptors = new ArrayList<>();
        AbstractItem cursor = item;
        while (cursor instanceof ItemDecorator decorator) {
            if (decorator instanceof EnchantedItem enchanted) {
                descriptors.add("Enchanted(" + enchanted.getEnchantmentType().name() + ")");
            }
            cursor = decorator.getInnerItem();
        }
        if (descriptors.isEmpty()) {
            return "";
        }
        return "{" + String.join(", ", descriptors) + "}";
    }

    private String describeTraits(AbstractItem item) {
        AbstractItem inner = unwrap(item);
        List<String> traits = new ArrayList<>();
        if (inner instanceof Damageable damageable) {
            traits.add("ATQ=" + damageable.getDamage());
        }
        if (inner instanceof Healable healable) {
            traits.add("SOIN=" + healable.getHealAmount());
        }
        if (inner instanceof Protective protective) {
            traits.add("DEF=" + protective.getDefenseValue());
        }

        if (traits.isEmpty()) {
            return "";
        }
        return " [" + String.join(" | ", traits) + "]";
    }

    private AbstractItem unwrap(AbstractItem item) {
        AbstractItem cursor = item;
        while (cursor instanceof ItemDecorator decorator) {
            cursor = decorator.getInnerItem();
        }
        return cursor;
    }
}
