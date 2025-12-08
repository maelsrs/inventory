package fr.inventory.item.impl;

import fr.inventory.item.AbstractItem;
import fr.inventory.item.decorator.Damageable;
import fr.inventory.item.type.ItemType;

public class Sword extends AbstractItem implements Damageable {

    @Override
    public void use() {
        System.out.println("You swing the sword!");
        System.out.println("It deals " + getDamage() + " damage.");
    }

    @Override
    public ItemType getItemType() {
        return ItemType.SWORD;
    }

    @Override
    public int getDamage() {
        return 5 + (level * 2);
    }
}
