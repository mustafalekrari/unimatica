# 🚀 Guide de Démarrage - UnimaStock

## 📋 Prérequis

- **JDK 17** ou supérieur installé
- **Maven 3.8+** installé
- **Windows** (pour le packaging final)

## 🔧 Installation et Configuration

### Étape 1 : Vérifier Java et Maven

```bash
java -version
# Doit afficher Java 17 ou supérieur

mvn -version
# Doit afficher Maven 3.8+
```

### Étape 2 : Compiler le projet

```bash
# Nettoyer et compiler
mvn clean install

# Si erreur, essayer :
mvn clean install -U
```

### Étape 3 : Lancer l'application

```bash
mvn javafx:run
```

## 📁 Structure des dossiers créés automatiquement

Au premier lancement, l'application crée :

```
C:/StockPneumatique/
├── database/
│   └── stock.db          # Base de données SQLite
└── factures/             # Factures PDF générées
```

## 🎯 Utilisation de l'application

### 1. Gestion des Articles

- **Ajouter** : Cliquer sur "➕ Ajouter"
- **Modifier** : Sélectionner un article puis "✏️ Modifier"
- **Supprimer** : Sélectionner un article puis "🗑️ Supprimer"
- **Rechercher** : Utiliser la barre de recherche

### 2. Nouvelle Vente

1. Sélectionner un article dans la liste de gauche
2. Saisir la quantité
3. Cliquer sur "➕ Ajouter au panier"
4. Répéter pour d'autres articles
5. Remplir les informations client (obligatoire)
6. Cliquer sur "✓ Valider la vente"
7. La facture PDF est générée automatiquement

### 3. État du Stock

- Voir les statistiques globales
- Consulter les alertes de stock bas
- Actualiser les données

## 🗄️ Ajouter des données de test

Pour ajouter des articles de test, vous pouvez :

**Option 1 : Via l'interface**
- Utiliser le bouton "➕ Ajouter" dans la section Articles

**Option 2 : Via SQL**
```bash
# Ouvrir la base avec DB Browser for SQLite
# Fichier : C:/StockPneumatique/database/stock.db
# Exécuter le script : database/init_data.sql
```

## 📦 Créer l'installateur Windows (.exe)

### Étape 1 : Créer le JAR

```bash
mvn clean package
```

### Étape 2 : Utiliser jpackage

```bash
jpackage --input target/ ^
  --name UnimaStock ^
  --main-jar unimastock-1.0.0.jar ^
  --main-class com.unimatic.unimastock.MainApp ^
  --type exe ^
  --win-dir-chooser ^
  --win-menu ^
  --win-shortcut ^
  --icon src/main/resources/icon.ico
```

L'installateur sera créé dans le dossier courant.

## 🐛 Résolution de problèmes

### Erreur : "Module not found"

```bash
# Vérifier que module-info.java existe
# Recompiler avec :
mvn clean install -U
```

### Erreur : "Cannot connect to database"

- Vérifier que le dossier `C:/StockPneumatique/database/` existe
- Vérifier les permissions d'écriture
- Relancer l'application

### Erreur : "PDF generation failed"

- Vérifier que le dossier `C:/StockPneumatique/factures/` existe
- Vérifier les permissions d'écriture

## 📞 Support

Pour toute question ou problème, consulter :
- Le fichier README.md
- Les commentaires dans le code source
- La documentation JavaFX : https://openjfx.io/

## 🎉 Félicitations !

Votre application UnimaStock est prête à l'emploi !
