# 📦 inventory
> Kevin GUARATO - Mael SOURISSEAU - Cameron LEFEVRE - Martin JAUDINOT

**Gestionnaire d'inventaire en Java**  

## ✨ Fonctionnalités clés
- Hiérarchie `AbstractItem` + interfaces (ex: `Damageable`) pour modéliser clairement les comportements.
- Inventaire multi-stockage (`PLAYER_BAG`, `BIG_BACKPACK`) avec transferts, sélection d'item par slot et stockage persistant des décorations.
- Décorateurs concrets (enchantements), journal d'achat (`BillingService` → `data/billing-log.json`)
- Persistance JSON : chaque stockage est sauvegardé dans `data/save.json`.
- `TerminalFacade` = CLI, `ItemFactory` = création via Factory, `DataSave` = singleton de persistance.

## Prérequis
- Java >= 22
- Maven
- Dépendance `json-simple:1.1.1`

## Installation
```bash
git clone https://github.com/maelsrs/inventory.git
cd inventory
mvn clean package
java -jar target/inventory-1.0-SNAPSHOT.jar
```

## 🔧 Commandes CLI

| Action                     | Commande  |
|---------------------------|-----------|
| Afficher l'aide           | `help`    |
| Voir le sac joueur        | `list`    |
| Lister tous les stockages | `storages`|
| Voir le stock             | `stock`   |
| Acheter un item           | `purchase`|
| Utiliser un item          | `use`     |
| Transférer un item        | `transfer`|
| Enchanter un item         | `enchant` |
| Voir les logs billing     | `billing` |
| Sauvegarder / quitter     | `close`   |

## 📁 Structure
```
├── pom.xml
├── data/
│   ├── billing-log.json
│   └── save.json
└── src/main/java/fr/inventory/
    ├── Main.java
    ├── TerminalFacade.java
    ├── billing/
    ├── factory/
    ├── inventory/
    ├── item/
    │   ├── category/
    │   └── decorator/
    ├── service/
    ├── storage/
    └── save/
```
