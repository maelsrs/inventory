package fr.inventory;

import fr.inventory.billing.BillingService;
import fr.inventory.factory.ItemFactory;
import fr.inventory.item.AbstractItem;
import fr.inventory.item.decorator.EnchantmentType;
import fr.inventory.item.type.ItemType;
import fr.inventory.save.DataSave;
import fr.inventory.service.InventoryService;
import fr.inventory.service.StockService;
import fr.inventory.storage.StorageLocation;

import java.util.List;
import java.util.Scanner;

public class TerminalFacade {

    private final Scanner scanner = new Scanner(System.in);

    private final StockService stockService;
    private final InventoryService inventoryService;
    private final ItemFactory factory;
    private final BillingService billingService;

    public TerminalFacade() {
        this.factory = new ItemFactory();
        this.billingService = new BillingService();
        this.stockService = new StockService(this);
        this.inventoryService = new InventoryService();

        DataSave.getInstance().load(this);
        this.loop();
    }

    public void loop() {
        System.out.println("Bienvenue. Tapez 'help' pour afficher les commandes disponibles.");
        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            this.handle(input);
        }
    }

    public void handle(String input) {
        switch (input.toLowerCase()) {
            case "help" -> printHelp();
            case "use" -> useItem();
            case "purchase" -> purchaseItems();
            case "list" -> this.getInventoryService().displayInventory();
            case "storages" -> displayAllStorages();
            case "transfer" -> transferItem();
            case "enchant" -> enchantItem();
            case "stock" -> this.getStockService().displayStock();
            case "billing" -> this.billingService.displayLogs();
            case "close" -> closeApplication();
            default -> System.out.println("Commande inconnue. Tapez 'help' pour la liste des commandes.");
        }
    }

    private void printHelp() {
        System.out.println("Commandes disponibles :");
        System.out.println("- help : afficher ce message d'aide.");
        System.out.println("- use : utiliser un objet par slot ou par type.");
        System.out.println("- list : afficher le sac du joueur (Player Bag).");
        System.out.println("- storages : afficher le sac du joueur et le grand sac.");
        System.out.println("- stock : afficher le catalogue de stock.");
        System.out.println("- purchase : acheter des objets depuis le stock vers un stockage.");
        System.out.println("- transfer : déplacer un objet entre deux stockages.");
        System.out.println("- enchant : enchanter un objet.");
        System.out.println("- billing : afficher les journaux de facturation.");
        System.out.println("- close : sauvegarder et quitter l'application.");
    }

    private void useItem() {
        StorageLocation location  = StorageLocation.PLAYER_BAG;
        var items = this.inventoryService.getItems(location);
        if (items.isEmpty()) {
            System.out.println("Aucun objet dans " + location.getLabel() + ".");
            return;
        }

        System.out.println("Objets présents dans " + location.getLabel() + " :");
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ") " + this.inventoryService.describeItem(items.get(i)));
        }
        System.out.println("Entrez le numéro du slot ou le type d'objet à utiliser :");
        String choice = scanner.nextLine().trim();
        var item = selectItemFromChoice(items, choice);
        if (item == null) {
            System.out.println("Aucun objet correspondant.");
            return;
        }
        item.use();
    }

    private void purchaseItems() {
        System.out.println("Entrez le type d'objet à acheter :");
        ItemType type = ItemType.fromString(scanner.nextLine().trim());
        if (type == null) {
            System.out.println("Type d'objet invalide. Réessayez.");
            return;
        }

        System.out.println("Entrez la quantité à acheter :");
        String quantityStr = scanner.nextLine().trim();
        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr);
        } catch (NumberFormatException e) {
            System.out.println("Quantité invalide. Merci d'entrer un nombre.");
            return;
        }

        if (quantity <= 0) {
            System.out.println("La quantité doit être un nombre positif.");
            return;
        }

        if (!this.getStockService().hasInStock(type, quantity)) {
            System.out.println("Stock insuffisant pour " + type.getName() + ".");
            return;
        }

        StorageLocation destination = promptStorage("Stockage de destination (PLAYER_BAG / BIG_BACKPACK, vide = PLAYER_BAG) :");
        this.getStockService().removeStockAndAddToInventory(type, quantity, destination);
        double totalPrice = Math.round(type.getBasePrice() * quantity * 100.0) / 100.0;
        this.billingService.logPurchase(type, quantity, type.getBasePrice(), destination);
        System.out.println("Achat de " + quantity + " " + type.getName() + " ajouté à " + destination.getLabel()
                + " pour " + totalPrice + " crédits.");
    }

    private void displayAllStorages() {
        for (StorageLocation location : StorageLocation.values()) {
            this.inventoryService.displayStorage(location);
            System.out.println("");
        }
    }

    private void transferItem() {
        StorageLocation source = promptStorage("Choisissez le stockage source (PLAYER_BAG / BIG_BACKPACK) :");
        var sourceItems = this.inventoryService.getItems(source);
        if (sourceItems.isEmpty()) {
            System.out.println("Aucun objet à déplacer dans " + source.getLabel() + ".");
            return;
        }

        System.out.println("Objets présents dans " + source.getLabel() + " :");
        for (int i = 0; i < sourceItems.size(); i++) {
            System.out.println((i + 1) + ") " + this.inventoryService.describeItem(sourceItems.get(i)));
        }
        System.out.println("Entrez le numéro du slot ou le type d'objet à transférer :");
        AbstractItem selected = selectItemFromChoice(sourceItems, scanner.nextLine().trim());
        if (selected == null) {
            System.out.println("Aucun objet correspondant.");
            return;
        }

        StorageLocation destination = promptStorage("Choisissez le stockage de destination (PLAYER_BAG / BIG_BACKPACK) :");
        if (source == destination) {
            System.out.println("La source et la destination doivent être différentes.");
            return;
        }

        boolean moved = this.inventoryService.transfer(selected.getId(), source, destination);
        if (moved) {
            System.out.println("Transfert effectué : " + selected.getItemType().getName()
                    + " déplacé vers " + destination.getLabel() + ".");
        } else {
            System.out.println("Transfert impossible. Veuillez réessayer.");
        }
    }

    private void enchantItem() {
        StorageLocation location = promptStorage("Choisissez le stockage contenant l'objet à enchanter (PLAYER_BAG / BIG_BACKPACK) :");
        var items = this.inventoryService.getItems(location);
        if (items.isEmpty()) {
            System.out.println("Aucun objet dans " + location.getLabel() + ".");
            return;
        }

        System.out.println("Objets présents dans " + location.getLabel() + " :");
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ") " + this.inventoryService.describeItem(items.get(i)));
        }
        System.out.println("Entrez le numéro du slot ou le type à enchanter :");
        AbstractItem target = selectItemFromChoice(items, scanner.nextLine().trim());
        if (target == null) {
            System.out.println("Aucun objet correspondant.");
            return;
        }

        System.out.println("Enchantements disponibles :");
        for (EnchantmentType type : EnchantmentType.values()) {
            System.out.println("- " + type.name() + " (" + type.getLabel() + ")");
        }
        System.out.println("Choisissez l'enchantement :");
        String enchantInput = scanner.nextLine().trim().toUpperCase();
        try {
            EnchantmentType enchantmentType = EnchantmentType.valueOf(enchantInput);
            boolean applied = this.inventoryService.applyEnchantment(target.getId(), enchantmentType);
            System.out.println(applied ? "Enchantement appliqué." : "Impossible d'appliquer l'enchantement.");
        } catch (IllegalArgumentException e) {
            System.out.println("Type d'enchantement invalide.");
        }
    }

    private void closeApplication() {
        DataSave.getInstance().save(this);
        System.out.println("Application fermée.");
        System.exit(0);
    }

    private StorageLocation promptStorage(String prompt) {
        System.out.println(prompt);
        StorageLocation location = StorageLocation.fromString(scanner.nextLine().trim());
        if (location == null) {
            return StorageLocation.PLAYER_BAG;
        }
        return location;
    }

    private AbstractItem selectItemFromChoice(List<AbstractItem> items, String choice) {
        if (choice == null || choice.isBlank()) {
            return null;
        }
        try {
            int index = Integer.parseInt(choice.trim());
            if (index >= 1 && index <= items.size()) {
                return items.get(index - 1);
            }
        } catch (NumberFormatException ignored) {
        }
        ItemType type = ItemType.fromString(choice.trim());
        if (type != null) {
            for (AbstractItem item : items) {
                if (item.getItemType() == type) {
                    return item;
                }
            }
        }
        return null;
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

    public BillingService getBillingService() {
        return billingService;
    }

}
