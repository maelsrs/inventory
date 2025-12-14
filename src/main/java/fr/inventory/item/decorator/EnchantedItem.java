package fr.inventory.item.decorator;

import fr.inventory.item.AbstractItem;

public class EnchantedItem extends ItemDecorator {

    private final EnchantmentType enchantmentType;

    public EnchantedItem(AbstractItem base, EnchantmentType enchantmentType) {
        super(base);
        this.enchantmentType = enchantmentType;
    }

    @Override
    public void use() {
        super.use();
        System.out.println("Le " + getItemType().getName() + " est enchanté en " + enchantmentType.getLabel() + ".");
    }

    public EnchantmentType getEnchantmentType() {
        return enchantmentType;
    }
}
