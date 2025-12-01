package fr.inventory;

public class Sword extends Item {

    @Override
    public void use() {
        System.out.println("Tu utilises une épée !");
    }

    @Override
    public ItemType getType() {
        return ItemType.SWORD;
    }

    @Override
    public Rarity getRarity() {
        return Rarity.COMMON;
    }

}