package fr.inventory.item.decorator;

import fr.inventory.item.AbstractItem;
import fr.inventory.item.rarity.ItemRarity;
import fr.inventory.item.type.ItemType;

public abstract class ItemDecorator extends AbstractItem {

    protected final AbstractItem base;

    protected ItemDecorator(AbstractItem base) {
        this.base = base;
        this.setCustomId(base.getId());
        this.setLevel(base.getLevel());
    }

    @Override
    public void use() {
        base.use();
    }

    @Override
    public ItemType getItemType() {
        return base.getItemType();
    }

    @Override
    public ItemRarity getRarity() {
        return base.getRarity();
    }

    @Override
    public double getUnitPrice() {
        return base.getUnitPrice();
    }

    public AbstractItem getInnerItem() {
        return base;
    }
}
