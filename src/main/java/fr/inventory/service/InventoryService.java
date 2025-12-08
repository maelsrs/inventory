package fr.inventory.service;

import fr.inventory.TerminalFacade;
import fr.inventory.item.AbstractItem;
import fr.inventory.inventory.Inventory;

import java.util.Collections;
import java.util.List;

public class InventoryService {

    private final TerminalFacade facade;
    private final Inventory playerInventory;

    public InventoryService(TerminalFacade facade) {
        this.facade = facade;
        this.playerInventory = new Inventory();
    }

    public void displayInventory() {
        System.out.println("");
        if (this.playerInventory.getItems().isEmpty()) {
            System.out.println("- Inventory is empty.");
        } else {
            for (AbstractItem item : this.playerInventory.getItems()) {
                System.out.println("- " + item.getItemType().name());
            }
        }
    }

    public void add(AbstractItem item) {
        this.playerInventory.getItems().add(item);
    }

    public void remove(AbstractItem item) {
        this.playerInventory.getItems().remove(item);
    }

    public boolean has(AbstractItem item) {
        for (AbstractItem abstractItem : this.playerInventory.getItems()) {
            if (abstractItem.getItemType() == item.getItemType()) {
                return true;
            }
        }

        return false;
    }

    public List<AbstractItem> getItems() {
        return Collections.unmodifiableList(this.playerInventory.getItems());
    }

    public Inventory getPlayerInventory() {
        return playerInventory;
    }
}
