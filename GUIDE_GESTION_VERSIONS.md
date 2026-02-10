# Guide de Gestion des Versions et Mises à Jour

## 📋 Table des Matières

1. [Système de Versionnement](#système-de-versionnement)
2. [Workflow de Développement](#workflow-de-développement)
3. [Ajout de Nouvelles Fonctionnalités](#ajout-de-nouvelles-fonctionnalités)
4. [Mise à Jour de la Base de Données](#mise-à-jour-de-la-base-de-données)
5. [Création d'une Nouvelle Version](#création-dune-nouvelle-version)
6. [Distribution des Mises à Jour](#distribution-des-mises-à-jour)
7. [Exemples Pratiques](#exemples-pratiques)

---

## 🔢 Système de Versionnement

### Format: MAJEUR.MINEUR.CORRECTIF (ex: 1.2.3)

**MAJEUR** (1.x.x)
- Changements incompatibles avec les versions précédentes
- Refonte majeure de l'interface
- Changements structurels importants
- Exemple: v1.0.0 → v2.0.0

**MINEUR** (x.1.x)
- Nouvelles fonctionnalités compatibles
- Améliorations significatives
- Nouvelles interfaces
- Exemple: v1.0.0 → v1.1.0

**CORRECTIF** (x.x.1)
- Corrections de bugs
- Petites améliorations
- Optimisations
- Exemple: v1.0.0 → v1.0.1

### Exemples de Versions

```
v1.0.0 - Version initiale
v1.0.1 - Correction de bugs
v1.1.0 - Ajout des graphiques
v1.2.0 - Export Excel
v2.0.0 - Refonte complète
```

---

## 🔄 Workflow de Développement

### Étape 1: Planification

Créer un fichier de planification pour la nouvelle version:

```bash
# Créer un fichier de planification
touch PLANIFICATION_v1.1.0.md
```

**Contenu du fichier:**
```markdown
# Planification v1.1.0

## Objectifs
- [ ] Ajouter des graphiques de statistiques
- [ ] Export des données en Excel
- [ ] Améliorer les performances

## Modifications BDD
- [ ] Ajouter table `graphique_config`
- [ ] Ajouter colonne `export_format` dans `vente`

## Fichiers à Modifier
- [ ] StatistiquesController.java
- [ ] VenteDAO.java
- [ ] schema.sql

## Tests à Effectuer
- [ ] Test des graphiques
- [ ] Test de l'export Excel
- [ ] Test de migration BDD
```

### Étape 2: Développement

1. **Créer une branche de développement** (si tu utilises Git)
```bash
git checkout -b feature/v1.1.0
```

2. **Développer les nouvelles fonctionnalités**
3. **Tester localement**
4. **Documenter les changements**

### Étape 3: Tests

Créer des tests pour chaque nouvelle fonctionnalité:

```java
// src/main/java/com/unimatic/unimastock/test/TestNouvellesFonctionnalites.java
public class TestNouvellesFonctionnalites {
    public static void main(String[] args) {
        // Tester la nouvelle fonctionnalité
        System.out.println("Test de la fonctionnalité X...");
        // Code de test
    }
}
```

---

## ➕ Ajout de Nouvelles Fonctionnalités

### Exemple: Ajouter un Module de Graphiques

#### 1. Créer les Fichiers Nécessaires

**Controller:**
```java
// src/main/java/com/unimatic/unimastock/controller/GraphiquesController.java
package com.unimatic.unimastock.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.LineChart;

public class GraphiquesController implements Initializable {
    @FXML private LineChart<String, Number> chartVentes;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        chargerGraphiques();
    }
    
    private void chargerGraphiques() {
        // Code pour charger les graphiques
    }
}
```

**Vue FXML:**
```xml
<!-- src/main/resources/fxml/graphiques-view.fxml -->
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.scene.chart.LineChart?>
<?import javafx.scene.layout.VBox?>

<VBox xmlns:fx="http://javafx.com/fxml/1" 
      fx:controller="com.unimatic.unimastock.controller.GraphiquesController">
    <LineChart fx:id="chartVentes" title="Évolution des Ventes"/>
</VBox>
```

#### 2. Ajouter au Menu Principal

Modifier `MainController.java`:
```java
@FXML
private void afficherGraphiques() {
    chargerVue("/fxml/graphiques-view.fxml");
}
```

Modifier `main-view.fxml`:
```xml
<Button text="📊 Graphiques" onAction="#afficherGraphiques"/>
```

#### 3. Tester la Nouvelle Fonctionnalité

```bash
mvn clean package
sh run-mac.sh  # ou run-windows.bat sur Windows
```

---

## 🗄️ Mise à Jour de la Base de Données

### Créer un Script de Migration

Pour chaque version qui modifie la BDD, créer un script:

```sql
-- database/update_v1.1.0.sql

-- Ajouter une nouvelle table
CREATE TABLE IF NOT EXISTS graphique_config (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    type_graphique TEXT NOT NULL,
    configuration TEXT,
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Ajouter une colonne à une table existante
ALTER TABLE vente ADD COLUMN export_format TEXT DEFAULT 'PDF';

-- Créer un index pour les performances
CREATE INDEX IF NOT EXISTS idx_vente_export ON vente(export_format);

-- Insérer des données par défaut
INSERT INTO graphique_config (type_graphique, configuration) 
VALUES ('ventes_mensuelles', '{"couleur": "blue", "type": "line"}');
```

### Script de Migration Automatique

Créer un script batch pour Windows:

```batch
@echo off
REM database/migrate-v1.1.0.bat

echo Mise a jour vers v1.1.0...
echo.

REM Sauvegarde
copy database\stock.db database\stock.db.v1.0.0.backup

REM Application de la migration
sqlite3 database\stock.db < database\update_v1.1.0.sql

if %errorlevel% equ 0 (
    echo [OK] Migration reussie vers v1.1.0
) else (
    echo [ERREUR] Echec de la migration
    copy database\stock.db.v1.0.0.backup database\stock.db
)

pause
```

### Gestion des Migrations dans le Code

Créer une classe de gestion des versions:

```java
// src/main/java/com/unimatic/unimastock/util/DatabaseMigration.java
package com.unimatic.unimastock.util;

import java.sql.*;

public class DatabaseMigration {
    
    private static final String CURRENT_VERSION = "1.1.0";
    
    public static void checkAndMigrate() throws SQLException {
        String dbVersion = getDatabaseVersion();
        
        if (!CURRENT_VERSION.equals(dbVersion)) {
            System.out.println("Migration nécessaire: " + dbVersion + " → " + CURRENT_VERSION);
            migrate(dbVersion, CURRENT_VERSION);
        }
    }
    
    private static String getDatabaseVersion() throws SQLException {
        // Créer la table de version si elle n'existe pas
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute("CREATE TABLE IF NOT EXISTS app_version (version TEXT PRIMARY KEY, date_migration DATETIME)");
            
            ResultSet rs = stmt.executeQuery("SELECT version FROM app_version ORDER BY date_migration DESC LIMIT 1");
            if (rs.next()) {
                return rs.getString("version");
            }
        }
        return "1.0.0"; // Version par défaut
    }
    
    private static void migrate(String fromVersion, String toVersion) throws SQLException {
        System.out.println("Migration de " + fromVersion + " vers " + toVersion);
        
        // Appliquer les migrations selon la version
        if (fromVersion.equals("1.0.0") && toVersion.equals("1.1.0")) {
            migrateFrom1_0_0To1_1_0();
        }
        
        // Enregistrer la nouvelle version
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO app_version (version, date_migration) VALUES (?, datetime('now'))")) {
            stmt.setString(1, toVersion);
            stmt.executeUpdate();
        }
        
        System.out.println("✓ Migration terminée avec succès");
    }
    
    private static void migrateFrom1_0_0To1_1_0() throws SQLException {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Créer la nouvelle table
            stmt.execute("CREATE TABLE IF NOT EXISTS graphique_config (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "type_graphique TEXT NOT NULL, " +
                        "configuration TEXT)");
            
            // Ajouter la colonne
            try {
                stmt.execute("ALTER TABLE vente ADD COLUMN export_format TEXT DEFAULT 'PDF'");
            } catch (SQLException e) {
                // La colonne existe déjà
            }
            
            System.out.println("✓ Schéma mis à jour pour v1.1.0");
        }
    }
}
```

Appeler la migration au démarrage de l'application:

```java
// Dans MainApp.java
@Override
public void start(Stage primaryStage) throws Exception {
    // Vérifier et appliquer les migrations
    DatabaseMigration.checkAndMigrate();
    
    // Reste du code...
}
```

---

## 📦 Création d'une Nouvelle Version

### 1. Mettre à Jour le Numéro de Version

**Dans pom.xml:**
```xml
<groupId>com.unimatic</groupId>
<artifactId>unimastock</artifactId>
<version>1.1.0</version>  <!-- Changer ici -->
```

**Dans MainApp.java:**
```java
public class MainApp extends Application {
    public static final String VERSION = "1.1.0";  // Changer ici
    
    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.setTitle("UnimaStock v" + VERSION);
        // ...
    }
}
```

**Dans UnimaStock-Setup.iss:**
```iss
#define MyAppVersion "1.1.0"  ; Changer ici
```

### 2. Créer les Notes de Version

```bash
touch NOTES_VERSION_1.1.0.md
```

**Contenu:**
```markdown
# Notes de Version v1.1.0

**Date**: [Date]

## 🆕 Nouvelles Fonctionnalités
- Graphiques de statistiques interactifs
- Export des données en Excel
- Amélioration des performances

## 🔧 Améliorations
- Interface plus rapide
- Meilleure gestion de la mémoire

## 🐛 Corrections
- Correction du bug X
- Correction du bug Y

## 📊 Migration BDD
- Ajout de la table `graphique_config`
- Ajout de la colonne `export_format`

## ⚠️ Notes Importantes
- Sauvegardez votre base avant la mise à jour
- La migration est automatique au premier lancement
```

### 3. Compiler la Nouvelle Version

```bash
# Nettoyer et compiler
mvn clean package

# Vérifier que le JAR est créé
ls -lh target/unimastock-1.1.0.jar
```

### 4. Créer le Package de Déploiement

Utiliser le script de génération:

```bash
# Créer le script de génération
cat > generate-release-v1.1.0.sh << 'EOF'
#!/bin/bash

VERSION="1.1.0"
PACKAGE_NAME="UnimaStock-v${VERSION}-Windows-Deploy"

echo "Génération du package v${VERSION}..."

# Nettoyer
rm -rf deploy/UnimaStock
mkdir -p deploy/UnimaStock/database deploy/UnimaStock/factures

# Copier les fichiers
cp target/unimastock-${VERSION}.jar deploy/UnimaStock/
cp database/*.sql database/stock.db deploy/UnimaStock/database/
cp facture.properties deploy/UnimaStock/
cp UnimaStock-Setup.iss deploy/UnimaStock/
cp LICENSE.txt README.md deploy/UnimaStock/
cp NOTES_VERSION_${VERSION}.md deploy/UnimaStock/

# Copier les scripts
cp run-windows.bat install-java.bat update-database.bat deploy/UnimaStock/

# Créer le fichier VERSION
cat > deploy/UnimaStock/VERSION.txt << EOV
UnimaStock v${VERSION}
Date: $(date +%d/%m/%Y)

Voir NOTES_VERSION_${VERSION}.md pour les détails
EOV

# Créer l'archive
cd deploy
tar -czf ${PACKAGE_NAME}.tar.gz UnimaStock/
cd ..

# Checksum
shasum -a 256 deploy/${PACKAGE_NAME}.tar.gz > deploy/${PACKAGE_NAME}.tar.gz.sha256

echo "✓ Package créé: deploy/${PACKAGE_NAME}.tar.gz"
ls -lh deploy/${PACKAGE_NAME}.tar.gz
EOF

chmod +x generate-release-v1.1.0.sh
./generate-release-v1.1.0.sh
```

---

## 📤 Distribution des Mises à Jour

### Option 1: Mise à Jour Manuelle

**Pour les utilisateurs:**

1. Télécharger le nouveau package
2. Sauvegarder leur base de données
3. Remplacer le fichier JAR
4. Lancer l'application (migration automatique)

**Instructions à fournir:**
```
MISE À JOUR VERS v1.1.0
=======================

1. SAUVEGARDE (IMPORTANT!)
   copy database\stock.db database\stock.db.backup

2. TÉLÉCHARGER
   Téléchargez UnimaStock-v1.1.0-Windows-Deploy.tar.gz

3. EXTRAIRE
   Extrayez le nouveau package

4. REMPLACER
   Copiez unimastock-1.1.0.jar dans votre dossier d'installation

5. LANCER
   Double-cliquez sur run-windows.bat
   La migration de la base sera automatique

6. VÉRIFIER
   Vérifiez que tout fonctionne correctement
```

### Option 2: Système de Mise à Jour Automatique (Futur)

Créer une classe de vérification des mises à jour:

```java
// src/main/java/com/unimatic/unimastock/util/UpdateChecker.java
package com.unimatic.unimastock.util;

import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class UpdateChecker {
    
    private static final String UPDATE_URL = "https://votre-serveur.com/unimastock/version.txt";
    
    public static String checkForUpdates(String currentVersion) {
        try {
            URL url = new URL(UPDATE_URL);
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(url.openStream()));
            
            String latestVersion = reader.readLine();
            reader.close();
            
            if (!currentVersion.equals(latestVersion)) {
                return latestVersion;
            }
        } catch (Exception e) {
            System.err.println("Impossible de vérifier les mises à jour: " + e.getMessage());
        }
        return null;
    }
    
    public static void notifyUpdate(String newVersion) {
        DialogUtil.showInfo("Mise à jour disponible",
            "Une nouvelle version est disponible: v" + newVersion + "\n\n" +
            "Téléchargez-la depuis:\n" +
            "https://votre-serveur.com/unimastock/download");
    }
}
```

---

## 💡 Exemples Pratiques

### Exemple 1: Ajouter une Fonctionnalité Simple

**Objectif**: Ajouter un bouton "Imprimer" dans l'historique des ventes

1. **Modifier le Controller**
```java
// HistoriqueController.java
@FXML
private void imprimerHistorique() {
    // Code d'impression
    System.out.println("Impression de l'historique...");
}
```

2. **Modifier la Vue**
```xml
<!-- historique-view.fxml -->
<Button text="🖨️ Imprimer" onAction="#imprimerHistorique"/>
```

3. **Tester**
```bash
mvn clean package
sh run-mac.sh
```

4. **Version**: v1.0.1 (correctif mineur)

### Exemple 2: Ajouter un Module Complet

**Objectif**: Ajouter un module de gestion des fournisseurs

1. **Créer le Modèle**
```java
// model/Fournisseur.java
public class Fournisseur {
    private int id;
    private String nom;
    private String telephone;
    // getters/setters
}
```

2. **Créer le DAO**
```java
// dao/FournisseurDAO.java
public class FournisseurDAO {
    public void create(Fournisseur f) { }
    public List<Fournisseur> findAll() { }
}
```

3. **Créer le Controller**
```java
// controller/FournisseurController.java
public class FournisseurController implements Initializable {
    // Code du controller
}
```

4. **Créer la Vue**
```xml
<!-- fxml/fournisseur-view.fxml -->
```

5. **Mettre à Jour la BDD**
```sql
-- database/update_v1.1.0.sql
CREATE TABLE fournisseur (
    id INTEGER PRIMARY KEY,
    nom TEXT NOT NULL,
    telephone TEXT
);
```

6. **Version**: v1.1.0 (nouvelle fonctionnalité)

---

## 📝 Checklist de Release

Avant de publier une nouvelle version:

- [ ] Numéro de version mis à jour (pom.xml, MainApp.java, Setup.iss)
- [ ] Notes de version créées
- [ ] Scripts de migration BDD créés et testés
- [ ] Tous les tests passent
- [ ] Documentation mise à jour
- [ ] Package de déploiement créé
- [ ] Checksum généré
- [ ] Instructions de mise à jour rédigées
- [ ] Sauvegarde de la version précédente
- [ ] Test sur une machine propre

---

## 🎯 Bonnes Pratiques

1. **Toujours sauvegarder** avant une mise à jour
2. **Tester sur une copie** de la base de données
3. **Documenter tous les changements**
4. **Garder les anciennes versions** disponibles
5. **Fournir un chemin de retour** en cas de problème
6. **Communiquer clairement** les changements aux utilisateurs
7. **Versionner le code** avec Git
8. **Créer des tags** pour chaque version

---

**Prochaine étape**: Quand tu veux ajouter une fonctionnalité, suis ce guide et tout sera organisé professionnellement!
