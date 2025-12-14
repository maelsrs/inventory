package fr.inventory.item.category;

public enum ItemCategory {
    WEAPON("Arme"),
    CONSUMABLE("Consommable"),
    EQUIPMENT("Équipement"),
    RESOURCE("Ressource");

    private final String label;

    ItemCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
