package fr.inventory.billing;

import fr.inventory.item.type.ItemType;
import fr.inventory.storage.StorageLocation;
import org.json.simple.JSONObject;

import java.time.Instant;

public class BillingEntry {

    private final Instant timestamp;
    private final ItemType itemType;
    private final int quantity;
    private final double unitPrice;
    private final double totalPrice;
    private final StorageLocation destination;

    public BillingEntry(Instant timestamp, ItemType itemType, int quantity, double unitPrice, double totalPrice, StorageLocation destination) {
        this.timestamp = timestamp;
        this.itemType = itemType;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
        this.destination = destination;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public ItemType getItemType() {
        return itemType;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public StorageLocation getDestination() {
        return destination;
    }

    public JSONObject toJson() {
        JSONObject object = new JSONObject();
        object.put("timestamp", timestamp.toString());
        object.put("itemType", itemType.name());
        object.put("quantity", quantity);
        object.put("unitPrice", unitPrice);
        object.put("totalPrice", totalPrice);
        object.put("destination", destination.name());
        return object;
    }
}
