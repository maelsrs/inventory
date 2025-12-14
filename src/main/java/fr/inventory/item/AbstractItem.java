package fr.inventory.item;

import fr.inventory.item.rarity.ItemRarity;
import fr.inventory.item.type.ItemType;

import java.util.UUID;

public abstract class AbstractItem {

    private UUID id;
    protected int level;

    protected AbstractItem() {
        this.id = UUID.randomUUID();
        this.level = 1;
    }

    public abstract void use();
    public abstract ItemType getItemType();

    public UUID getId() {
        return id;
    }

    public void setCustomId(UUID id) {
        this.id = id;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    public ItemRarity getRarity() {
        return getItemType().getRarity();
    }

    public double getUnitPrice() {
        return getItemType().getBasePrice();
    }

    public void addLevel(int amount) {
        this.level += amount;
    }

    public void removeLevel(int amount) {
        this.level = Math.max(0, this.level - amount);
    }

}
