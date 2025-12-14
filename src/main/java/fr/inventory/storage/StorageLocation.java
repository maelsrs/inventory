package fr.inventory.storage;

import java.util.Arrays;

public enum StorageLocation {
    PLAYER_BAG("Sac du joueur"),
    BIG_BACKPACK("Grand sac");

    private final String label;

    StorageLocation(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static StorageLocation fromString(String value) {
        if (value == null || value.isBlank()) {
            return PLAYER_BAG;
        }
        return Arrays.stream(values())
                .filter(location -> location.name().equalsIgnoreCase(value.trim()) || location.getLabel().equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElse(null);
    }
}
