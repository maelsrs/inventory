package fr.inventory.item.decorator;

public enum EnchantmentType {
    FIRE("Fire"),
    ICE("Ice");

    private final String label;

    EnchantmentType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
