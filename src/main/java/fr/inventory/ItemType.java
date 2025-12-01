package fr.inventory;

public enum ItemType {
    SWORD(10, "Epée", 10),
    BOW(10, "Arc", 20),
    
    ;

    private final int damage;
    private final String description;
    private final int cadency;

    ItemType(int damage, String description , int cadency) {
        this.damage = damage;
        this.description = description;
        this.cadency = cadency;
    }

    public int getDamage() {
        return damage;
    }

    public String getDescription() {
        return description;
    }

    public int getCadency() {
        return cadency;
    }
}
