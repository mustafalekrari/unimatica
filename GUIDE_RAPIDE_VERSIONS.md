# Guide Rapide - Gestion des Versions

## 🚀 Démarrage Rapide

### Créer une Nouvelle Version

**Sur Mac/Linux:**
```bash
cd scripts
./nouvelle-version.sh
# Entrez: 1.1.0
```

**Sur Windows:**
```batch
cd scripts
nouvelle-version.bat
REM Entrez: 1.1.0
```

Cela crée automatiquement:
- Dossier `release-v1.1.0/`
- Fichier de planification
- Notes de version
- Script de migration BDD
- Liste TODO

---

## 📝 Workflow en 5 Étapes

### 1️⃣ Planifier (5 min)

Éditer `release-v1.1.0/PLANIFICATION_v1.1.0.md`:
```markdown
## Objectifs
- [x] Ajouter export Excel
- [x] Améliorer graphiques
```

### 2️⃣ Développer

**Mettre à jour les versions:**
```xml
<!-- pom.xml -->
<version>1.1.0</version>
```

```java
// MainApp.java
public static final String VERSION = "1.1.0";
```

```iss
; UnimaStock-Setup.iss
#define MyAppVersion "1.1.0"
```

**Développer les fonctionnalités:**
- Créer les nouveaux fichiers
- Modifier les existants
- Ajouter les tests

### 3️⃣ Migrer la BDD (si nécessaire)

Éditer `release-v1.1.0/database/update_v1.1.0.sql`:
```sql
-- Ajouter une table
CREATE TABLE IF NOT EXISTS export_config (
    id INTEGER PRIMARY KEY,
    format TEXT NOT NULL
);

-- Ajouter une colonne
ALTER TABLE vente ADD COLUMN export_date DATETIME;
```

Copier dans `database/`:
```bash
cp release-v1.1.0/database/update_v1.1.0.sql database/
```

### 4️⃣ Tester

```bash
# Compiler
mvn clean package

# Tester localement
sh run-mac.sh  # ou run-windows.bat

# Vérifier:
# - Nouvelles fonctionnalités
# - Migration BDD
# - Pas de régression
```

### 5️⃣ Publier

```bash
# Générer le package
cd release-v1.1.0
./generate-release.sh

# Vérifier
ls -lh UnimaStock-v1.1.0-Windows-Deploy.tar.gz

# Distribuer
# Envoyer le fichier .tar.gz aux utilisateurs
```

---

## 🔢 Types de Versions

| Type | Quand | Exemple | Numéro |
|------|-------|---------|--------|
| **CORRECTIF** | Bug fix | Correction d'un bug | 1.0.0 → 1.0.1 |
| **MINEUR** | Nouvelle fonctionnalité | Export Excel | 1.0.0 → 1.1.0 |
| **MAJEUR** | Changement majeur | Refonte UI | 1.0.0 → 2.0.0 |

---

## 📋 Checklist Rapide

Avant de publier:

```
[ ] Version mise à jour (pom.xml, MainApp.java, Setup.iss)
[ ] Fonctionnalités développées et testées
[ ] Migration BDD créée et testée
[ ] Notes de version complétées
[ ] Compilation réussie: mvn clean package
[ ] Package généré: ./generate-release.sh
[ ] Test sur machine propre
[ ] Instructions de mise à jour rédigées
```

---

## 🛠️ Commandes Utiles

### Compilation
```bash
mvn clean package
```

### Lancer l'application
```bash
sh run-mac.sh          # Mac
run-windows.bat        # Windows
```

### Créer le package
```bash
cd release-v1.1.0
./generate-release.sh
```

### Vérifier le checksum
```bash
shasum -a 256 -c UnimaStock-v1.1.0-Windows-Deploy.tar.gz.sha256
```

---

## 📦 Structure d'une Release

```
release-v1.1.0/
├── PLANIFICATION_v1.1.0.md      # Ce qui est prévu
├── NOTES_VERSION_1.1.0.md       # Ce qui a été fait
├── TODO.md                       # Liste des tâches
├── database/
│   └── update_v1.1.0.sql        # Migration BDD
└── generate-release.sh           # Script de génération
```

---

## 🔄 Mise à Jour pour les Utilisateurs

### Instructions Simples

```
MISE À JOUR VERS v1.1.0
=======================

1. SAUVEGARDE
   copy database\stock.db database\stock.db.backup

2. TÉLÉCHARGER
   UnimaStock-v1.1.0-Windows-Deploy.tar.gz

3. EXTRAIRE
   Avec 7-Zip: Clic droit > Extraire

4. REMPLACER
   Copiez unimastock-1.1.0.jar dans votre installation

5. LANCER
   Double-cliquez sur run-windows.bat
   La migration est automatique!
```

---

## 💡 Exemples Concrets

### Exemple 1: Correction de Bug (v1.0.1)

```bash
# 1. Créer la structure
./scripts/nouvelle-version.sh
# Entrer: 1.0.1

# 2. Corriger le bug dans le code
# Éditer les fichiers nécessaires

# 3. Mettre à jour les versions
# pom.xml, MainApp.java, Setup.iss

# 4. Compiler et tester
mvn clean package
sh run-mac.sh

# 5. Générer le package
cd release-v1.0.1
./generate-release.sh
```

### Exemple 2: Nouvelle Fonctionnalité (v1.1.0)

```bash
# 1. Créer la structure
./scripts/nouvelle-version.sh
# Entrer: 1.1.0

# 2. Développer la fonctionnalité
# Créer GraphiquesController.java
# Créer graphiques-view.fxml
# Modifier MainController.java

# 3. Mettre à jour la BDD si nécessaire
# Éditer release-v1.1.0/database/update_v1.1.0.sql

# 4. Tester
mvn clean package
sh run-mac.sh

# 5. Documenter
# Compléter NOTES_VERSION_1.1.0.md

# 6. Publier
cd release-v1.1.0
./generate-release.sh
```

---

## 🆘 Dépannage

### Problème: Migration BDD échoue
```sql
-- Vérifier si la colonne existe déjà
SELECT * FROM pragma_table_info('vente') WHERE name='nouvelle_colonne';

-- Utiliser IF NOT EXISTS
ALTER TABLE vente ADD COLUMN IF NOT EXISTS nouvelle_colonne TEXT;
```

### Problème: Version non mise à jour
```bash
# Vérifier tous les fichiers
grep -r "1.0.0" pom.xml src/main/java/com/unimatic/unimastock/MainApp.java UnimaStock-Setup.iss
```

### Problème: Package trop gros
```bash
# Vérifier la taille du JAR
ls -lh target/unimastock-*.jar

# Nettoyer avant de compiler
mvn clean
```

---

## 📚 Documentation Complète

Pour plus de détails, consultez:
- `GUIDE_GESTION_VERSIONS.md` - Guide complet
- `GUIDE_DEPLOIEMENT_V1.0.0.md` - Déploiement
- `NOTES_VERSION_*.md` - Notes de chaque version

---

## ✅ Résumé Ultra-Rapide

```bash
# Nouvelle version
./scripts/nouvelle-version.sh

# Développer
# Éditer le code...

# Mettre à jour versions
# pom.xml, MainApp.java, Setup.iss

# Compiler
mvn clean package

# Tester
sh run-mac.sh

# Publier
cd release-v1.X.X
./generate-release.sh
```

**C'est tout! 🚀**
