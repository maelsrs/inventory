package fr.inventory.factory;

import fr.inventory.item.AbstractItem;
import fr.inventory.item.type.ItemType;

public class ItemFactory {

    public AbstractItem createItem(ItemType type) {
        try {
            return type.getItemClass().getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
