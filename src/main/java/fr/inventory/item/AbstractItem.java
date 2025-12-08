package fr.inventory.item;

import fr.inventory.item.rarity.ItemRarity;
import fr.inventory.item.type.ItemType;

public abstract class AbstractItem {

    protected int level;

    public abstract void use();
    public abstract ItemType getItemType();

    public ItemRarity getRarity() {
        return getItemType().getRarity();
    }

    public void addLevel(int amount) {
        this.level += amount;
    }

    public void removeLevel(int amount) {
        this.level = Math.max(0, this.level - amount);
    }

}
