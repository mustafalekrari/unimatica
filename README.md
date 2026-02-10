# UnimaStock

Application desktop de gestion de stock et de facturation pour **UNIMATICA** - Entreprise de vente de pièces de machines pneumatiques.

## 🎯 Fonctionnalités

- ✅ Gestion complète des articles (CRUD)
- ✅ Gestion du stock avec alertes
- ✅ Module de vente avec panier
- ✅ Génération de factures PDF
- ✅ Interface intuitive JavaFX

## 🛠️ Technologies

- **Java 17**
- **JavaFX 21** - Interface graphique
- **SQLite** - Base de données locale
- **Maven** - Gestion de projet
- **iText 8** - Génération PDF

## 📋 Prérequis

- JDK 17 ou supérieur
- Maven 3.8+
- Windows (pour le packaging final)

## 🚀 Installation

### 1. Cloner le projet
```bash
git clone <repository-url>
cd unimastock
```

### 2. Configuration automatique

L'application crée automatiquement :
- `C:/StockPneumatique/database/stock.db` (base SQLite)
- `C:/StockPneumatique/factures/` (dossier des factures PDF)

Aucune configuration manuelle nécessaire !

### 3. Compiler et lancer

```bash
# Compiler le projet
mvn clean install

# Lancer l'application
mvn javafx:run
```

## 📁 Structure du projet

```
unimastock/
├── src/main/java/com/unimatic/unimastock/
│   ├── model/          # Modèles de données
│   ├── dao/            # Accès base de données
│   ├── controller/     # Contrôleurs JavaFX
│   ├── util/           # Utilitaires
│   └── MainApp.java    # Point d'entrée
├── src/main/resources/
│   ├── fxml/           # Interfaces FXML
│   ├── css/            # Styles CSS
│   └── database.properties
├── database/
│   └── schema.sql      # Script de création BD
└── pom.xml
```

## 📦 Packaging Windows

Pour créer un installateur Windows (.exe) :

```bash
mvn clean package
jpackage --input target/ --name UnimaStock --main-jar unimastock-1.0.0.jar --main-class com.unimatic.unimastock.MainApp --type exe
```

## 📝 Utilisation

1. **Gestion des articles** : Ajouter, modifier, supprimer des articles
2. **Nouvelle vente** : Sélectionner des articles, créer un panier
3. **Facturation** : Saisir les infos client et générer la facture PDF
4. **État du stock** : Visualiser les alertes de stock bas

## 👥 Auteur

Développé pour **UNIMATICA**

## 📄 Licence

Propriétaire - UNIMATICA © 2026
