package fr.inventory;

import fr.inventory.factory.ItemFactory;
import fr.inventory.item.type.ItemType;
import fr.inventory.save.DataSave;
import fr.inventory.service.InventoryService;
import fr.inventory.service.StockService;

import java.util.Scanner;

public class TerminalFacade {

    private final Scanner scanner = new Scanner(System.in);

    private final StockService stockService;
    private final InventoryService inventoryService;

    private final ItemFactory factory;

    public TerminalFacade() {
        this.stockService = new StockService(this);
        this.inventoryService = new InventoryService(this);
        this.factory = new ItemFactory();

        DataSave.getInstance().load(this);

        this.loop();
    }

    public void loop() {
        System.out.println("Welcome. Type 'help' for available commands.");
        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            this.handle(input);
        }
    }

    public void handle(String input) {
        switch (input.toLowerCase()) {
            case "help" -> {
                System.out.println("Available commands:");
                System.out.println("- help: Display this help message.");
                System.out.println("- use: Use an item from the inventory.");
                System.out.println("- list: Display the player's inventory.");
                System.out.println("- stock: Display the stock of items.");
                System.out.println("- purchase: Purchase items from stock.");
                System.out.println("- close: Save and exit the application.");
            }
            case "use" -> {
                System.out.println("Enter the item type to use:");
                String itemType = scanner.nextLine().trim();
                ItemType type = ItemType.fromString(itemType);
                if (itemType != null && type != null) {
                    boolean found = false;
                    for (var item : this.getInventoryService().getItems()) {
                        if (item.getItemType() == type) {
                            item.use();
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        System.out.println("No " + type.getName() + " found in inventory.");
                    }
                } else {
                    System.out.println("Invalid item type. Please try again.");
                }
            }
            case "purchase" -> {
                System.out.println("Enter the item type to purchase:");
                String itemType = scanner.nextLine().trim();
                ItemType type = ItemType.fromString(itemType);
                if (itemType != null && type != null) {
                    System.out.println("Enter the quantity to purchase:");
                    String quantityStr = scanner.nextLine().trim();
                    try {
                        int quantity = Integer.parseInt(quantityStr);

                        if (quantity <= 0) {
                            System.out.println("Quantity must be a positive number.");
                            return;
                        }

                        if (this.getStockService().hasInStock(type, quantity)) {
                            this.getStockService().removeStockAndAddToInventory(type, quantity);
                            System.out.println("Purchased " + quantity + " " + type.getName() + "(s).");
                        } else {
                            System.out.println("Insufficient stock for " + type.getName() + ".");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid quantity. Please enter a valid number.");
                    }
                } else {
                    System.out.println("Invalid item type. Please try again.");
                }
            }
            case "list" -> this.getInventoryService().displayInventory();
            case "stock" -> this.getStockService().displayStock();
            case "close" -> {
                DataSave.getInstance().save(this);
                System.out.println("Application closed. Goodbye!");
                System.exit(0);
            }
            default -> System.out.println("Unknown command. Type 'help' for available commands.");
        }
    }


    public StockService getStockService() {
        return stockService;
    }
    public InventoryService getInventoryService() {
        return inventoryService;
    }
    public ItemFactory getFactory() {
        return factory;
    }
}
