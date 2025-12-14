package fr.inventory.service;

import fr.inventory.TerminalFacade;
import fr.inventory.item.AbstractItem;
import fr.inventory.item.type.ItemType;
import fr.inventory.storage.StorageLocation;

import java.util.HashMap;
import java.util.Random;

public class StockService {

    private final TerminalFacade facade;
    private final HashMap<ItemType, Integer> itemStock = new HashMap<>();

    public StockService(TerminalFacade facade) {
        this.facade = facade;
    }

    public void populateInitialStock() {
        Random random = new Random();
        for (ItemType itemType : ItemType.values()) {
            this.itemStock.put(itemType, random.nextInt(1, 4));
        }
    }

    public void removeStockAndAddToInventory(ItemType itemType, int quantity, StorageLocation destination) {
        if (destination == null) {
            destination = StorageLocation.PLAYER_BAG;
        }
        if (this.hasInStock(itemType, quantity)) {
            this.removeStock(itemType, quantity);
            for (int i = 0; i < quantity; i++) {
                AbstractItem item = this.facade.getFactory().createItem(itemType);
                this.getFacade().getInventoryService().add(item, destination);
            }
        }
    }

    public void displayStock() {
        System.out.println("Stock actuel :");
        for (ItemType itemType : ItemType.values()) {
            int stock = this.getStock(itemType);
            System.out.println("- " + itemType.getName()
                    + " | Catégorie : " + itemType.getCategory().getLabel()
                    + " | Sous-cat : " + itemType.getSubCategory().getLabel()
                    + " | Qté : " + stock);
        }
    }

    public void addStock(ItemType itemType, int quantity) {
        this.itemStock.put(itemType, this.itemStock.getOrDefault(itemType, 0) + quantity);
    }

    public void removeStock(ItemType itemType, int quantity) {
        this.itemStock.put(itemType, Math.max(0, this.itemStock.getOrDefault(itemType, 0) - quantity));
    }

    public int getStock(ItemType itemType) {
        return this.itemStock.getOrDefault(itemType, 0);
    }

    public int getStock(AbstractItem item) {
        return this.getStock(item.getItemType());
    }

    public boolean hasInStock(ItemType type) {
        return this.hasInStock(type, 1);
    }

    public boolean hasInStock(ItemType itemType, int quantity) {
        return this.getStock(itemType) >= quantity;
    }

    public HashMap<ItemType, Integer> getItemStock() {
        return itemStock;
    }

    public TerminalFacade getFacade() {
        return facade;
    }

}
