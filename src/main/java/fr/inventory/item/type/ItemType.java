package fr.inventory.item.type;

import fr.inventory.item.AbstractItem;
import fr.inventory.item.impl.Sword;
import fr.inventory.item.rarity.ItemRarity;

public enum ItemType {
    SWORD("Sword", Sword.class, ItemRarity.COMMON),

    ;

    private final String name;
    private final Class<? extends AbstractItem> itemClass;
    private final ItemRarity rarity;

    ItemType(String name, Class<? extends AbstractItem> itemClass, ItemRarity rarity) {
        this.name = name;
        this.itemClass = itemClass;
        this.rarity = rarity;
    }

    public String getName() {
        return name;
    }

    public Class<? extends AbstractItem> getItemClass() {
        return itemClass;
    }

    public ItemRarity getRarity() {
        return rarity;
    }

    public static ItemType fromString(String itemType) {
        for (ItemType type : ItemType.values()) {
            if (type.getName().equalsIgnoreCase(itemType)) {
                return type;
            }
        }
        return null;
    }
}
