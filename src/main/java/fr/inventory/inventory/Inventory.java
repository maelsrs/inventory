package fr.inventory.inventory;

import fr.inventory.item.AbstractItem;

import java.util.ArrayList;

public class Inventory {

    private final ArrayList<AbstractItem> items;

    public Inventory() {
        this.items = new ArrayList<>();
    }

    public ArrayList<AbstractItem> getItems() {
        return items;
    }
}
