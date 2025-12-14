package fr.inventory.item.impl;

import fr.inventory.item.AbstractItem;
import fr.inventory.item.decorator.Healable;
import fr.inventory.item.type.ItemType;

public class HealthPotion extends AbstractItem implements Healable {

    @Override
    public void use() {
        System.out.println("Vous buvez une potion et regagnez " + getHealAmount() + " points de vie.");
    }

    @Override
    public ItemType getItemType() {
        return ItemType.HEALTH_POTION;
    }

    @Override
    public int getHealAmount() {
        return 25 + (getLevel() * 5);
    }
}
