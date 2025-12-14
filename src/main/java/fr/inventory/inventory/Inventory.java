package fr.inventory.inventory;

import fr.inventory.storage.Storage;
import fr.inventory.storage.StorageLocation;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class Inventory {

    private final EnumMap<StorageLocation, Storage> storages = new EnumMap<>(StorageLocation.class);

    public Inventory() {
        for (StorageLocation location : StorageLocation.values()) {
            storages.put(location, new Storage(location));
        }
    }

    public Map<StorageLocation, Storage> getStorages() {
        return Collections.unmodifiableMap(storages);
    }

    public Storage getStorage(StorageLocation location) {
        return storages.get(location);
    }
}
