package fr.inventory.item.impl;

import fr.inventory.item.AbstractItem;
import fr.inventory.item.decorator.Protective;
import fr.inventory.item.type.ItemType;

public class LeatherArmor extends AbstractItem implements Protective {

    @Override
    public void use() {
        System.out.println("Vous enfilez une armure de cuir. Défense +" + getDefenseValue());
    }

    @Override
    public ItemType getItemType() {
        return ItemType.LEATHER_ARMOR;
    }

    @Override
    public int getDefenseValue() {
        return 6 + (getLevel() * 2);
    }
}
