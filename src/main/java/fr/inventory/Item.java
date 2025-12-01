package fr.inventory;

public abstract class Item {
    protected int level = 1;
    
    public int getLevel() {
        return level;
    }

    public void addLevel(int amount) {
        this.level += amount;
    }

    public abstract void use();
    public abstract ItemType getType();
    public abstract Rarity getRarity();

}
