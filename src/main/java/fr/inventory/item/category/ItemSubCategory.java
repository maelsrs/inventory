package fr.inventory.item.category;

public enum ItemSubCategory {
    MELEE(ItemCategory.WEAPON, "Mêlée"),
    RANGED(ItemCategory.WEAPON, "Distance"),
    POTION(ItemCategory.CONSUMABLE, "Potion"),
    SCROLL(ItemCategory.CONSUMABLE, "Parchemin"),
    ARMOR(ItemCategory.EQUIPMENT, "Armure"),
    MATERIAL(ItemCategory.RESOURCE, "Matériau");

    private final ItemCategory category;
    private final String label;

    ItemSubCategory(ItemCategory category, String label) {
        this.category = category;
        this.label = label;
    }

    public ItemCategory getCategory() {
        return category;
    }

    public String getLabel() {
        return label;
    }
}
