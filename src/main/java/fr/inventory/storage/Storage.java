package fr.inventory.storage;

import fr.inventory.item.AbstractItem;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Storage {

    private final StorageLocation location;
    private final List<AbstractItem> items = new ArrayList<>();

    public Storage(StorageLocation location) {
        this.location = location;
    }

    public StorageLocation getLocation() {
        return location;
    }

    public List<AbstractItem> getItems() {
        return items;
    }

    public void add(AbstractItem item) {
        this.items.add(item);
    }

    public boolean remove(UUID itemId) {
        return this.items.removeIf(item -> item.getId().equals(itemId));
    }

    public AbstractItem find(UUID itemId) {
        return this.items.stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElse(null);
    }

    public boolean replace(UUID itemId, AbstractItem newItem) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(itemId)) {
                items.set(i, newItem);
                return true;
            }
        }
        return false;
    }
}
