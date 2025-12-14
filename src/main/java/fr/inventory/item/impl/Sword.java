package fr.inventory.item.impl;

import fr.inventory.item.AbstractItem;
import fr.inventory.item.decorator.Damageable;
import fr.inventory.item.type.ItemType;

public class Sword extends AbstractItem implements Damageable {

    @Override
    public void use() {
        System.out.println("Vous utilisez votre épée !");
        System.out.println("Elle inflige " + getDamage() + " points de dégâts.");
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
