package fr.inventory.item.type;

import fr.inventory.item.AbstractItem;
import fr.inventory.item.category.ItemCategory;
import fr.inventory.item.category.ItemSubCategory;
import fr.inventory.item.impl.HealthPotion;
import fr.inventory.item.impl.LeatherArmor;
import fr.inventory.item.impl.Sword;
import fr.inventory.item.rarity.ItemRarity;

public enum ItemType {
    SWORD("Épée", Sword.class, ItemRarity.COMMON, ItemSubCategory.MELEE, 50.0),
    HEALTH_POTION("Potion de soin", HealthPotion.class, ItemRarity.COMMON, ItemSubCategory.POTION, 15.0),
    LEATHER_ARMOR("Armure de cuir", LeatherArmor.class, ItemRarity.RARE, ItemSubCategory.ARMOR, 90.0),

    ;

    private final String name;
    private final Class<? extends AbstractItem> itemClass;
    private final ItemRarity rarity;
    private final ItemSubCategory subCategory;
    private final double basePrice;

    ItemType(String name, Class<? extends AbstractItem> itemClass, ItemRarity rarity, ItemSubCategory subCategory, double basePrice) {
        this.name = name;
        this.itemClass = itemClass;
        this.rarity = rarity;
        this.subCategory = subCategory;
        this.basePrice = basePrice;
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

    public ItemCategory getCategory() {
        return subCategory.getCategory();
    }

    public ItemSubCategory getSubCategory() {
        return subCategory;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public static ItemType fromString(String itemType) {
        for (ItemType type : ItemType.values()) {
            if (type.getName().equalsIgnoreCase(itemType) || type.name().equalsIgnoreCase(itemType)) {
                return type;
            }
        }
        return null;
    }
}
