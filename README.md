# 📦 inventory
> Kevin GUARATO - Mael SOURISSEAU - Cameron LEFEVRE - Martin JAUDINOT

**Gestionnaire d'inventaire en Java** 


- Hierarchie `AbstractItem` + interfaces (ex: `Damageable`) pour modeliser les comportements
- `TerminalFacade` sert de facade CLI, `ItemFactory` instancie les items, `DataSave` pour la persistance (singleton)

Fonctionnalites
- Commandes `help`, `list`, `stock`, `purchase`, `use`, `close`
- Stock procedural (`ItemType`, `ItemRarity`) et inventaire
- Sauvegarde / chargement automatique dans `data/save.json`

Prerequis
- Java >= 22
- Maven
- Dependance `json-simple:1.1.1` (avec Maven)

Installation
```bash
git clone https://github.com/maelsrs/inventory.git
cd inventory
mvn clean package
java -jar target/inventory-1.0-SNAPSHOT.jar
```

## 🔧 Commandes par défaut

| Action               | Commande  |
|----------------------|------------|
| Afficher l'aide      | `help`     |
| Liste inventaire     | `list`     |
| Voir le stock        | `stock`    |
| Acheter un item      | `purchase` |
| Utiliser un item     | `use`      |
| Sauvegarder / quitter| `close`    |


## 📁 Structure
```
├── pom.xml
├── data/
│   └── save.json
└── src/main/java/fr/inventory/
    ├── Main.java
    ├── TerminalFacade.java
    ├── factory/
    ├── item/
    ├── service/
    └── save/
```