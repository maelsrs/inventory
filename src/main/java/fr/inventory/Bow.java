package fr.inventory;

public class Bow extends Item {

    @Override
    public void use() {
        System.out.println("Using a bow");
    }

    @Override
    public Rarity getRarity() {
        return Rarity.RARE;
    }

    @Override
    public ItemType getType() {
        return ItemType.BOW;
    } 

}