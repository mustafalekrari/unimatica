# 🔄 GUIDE DES MISES À JOUR UNIMASTOCK

## 📋 PROCESSUS DE MISE À JOUR

### 1. **MODIFICATION DU CODE**
Après avoir modifié le code source :

```bash
# 1. Compiler le projet
mvn clean compile package

# 2. Tester les modifications
mvn exec:java -Dexec.mainClass="com.unimatic.unimastock.MainApp"
```

### 2. **MISE À JOUR DE LA VERSION**
Modifier le numéro de version dans `pom.xml` :

```xml
<groupId>com.unimatic</groupId>
<artifactId>unimastock</artifactId>
<version>1.1.0</version> <!-- Nouvelle version -->
```

### 3. **MISE À JOUR DE LA BASE DE DONNÉES**
Si vous ajoutez de nouvelles tables ou colonnes :

```sql
-- Créer un nouveau fichier: database/update_v1.1.0.sql
-- Exemple:
ALTER TABLE article ADD COLUMN code_barre TEXT;
CREATE INDEX IF NOT EXISTS idx_code_barre ON article(code_barre);
```

### 4. **GÉNÉRATION DU NOUVEAU PACKAGE**

```bash
# Script automatique de déploiement
./generate-release.sh 1.1.0
```

## 🛠️ SCRIPT AUTOMATIQUE DE RELEASE

Créons un script pour automatiser le processus :

```bash
#!/bin/bash
# generate-release.sh

VERSION=$1
if [ -z "$VERSION" ]; then
    echo "Usage: ./generate-release.sh <version>"
    echo "Exemple: ./generate-release.sh 1.1.0"
    exit 1
fi

echo "🚀 Génération de la release UnimaStock v$VERSION"

# 1. Nettoyer et compiler
echo "📦 Compilation..."
mvn clean compile package

# 2. Créer le dossier de déploiement
echo "📁 Création du package..."
rm -rf deploy/UnimaStock-v$VERSION
mkdir -p deploy/UnimaStock-v$VERSION

# 3. Copier les fichiers
cp target/unimastock-*.jar deploy/UnimaStock-v$VERSION/unimastock-v$VERSION.jar
cp -r database deploy/UnimaStock-v$VERSION/
mkdir -p deploy/UnimaStock-v$VERSION/factures
cp facture.properties deploy/UnimaStock-v$VERSION/
cp UnimaStock-Setup.iss deploy/UnimaStock-v$VERSION/
cp LICENSE.txt deploy/UnimaStock-v$VERSION/
cp README.md deploy/UnimaStock-v$VERSION/

# 4. Créer les scripts Windows
cat > deploy/UnimaStock-v$VERSION/run-windows.bat << 'EOF'
@echo off
echo ========================================
echo       UNIMASTOCK v{VERSION} - Demarrage
echo ========================================
java -jar unimastock-v{VERSION}.jar
if %errorlevel% neq 0 pause
EOF

# Remplacer {VERSION} par la vraie version
sed -i "s/{VERSION}/$VERSION/g" deploy/UnimaStock-v$VERSION/run-windows.bat

# 5. Créer le fichier de version
cat > deploy/UnimaStock-v$VERSION/VERSION.txt << EOF
UNIMASTOCK - VERSION $VERSION
Date de release: $(date +"%B %Y")
Build: $(date +"%Y%m%d-%H%M")

NOUVEAUTÉS DE CETTE VERSION:
- [À compléter selon les modifications]

CORRECTIONS:
- [À compléter selon les corrections]
EOF

# 6. Créer l'archive
echo "📦 Création de l'archive..."
tar -czf UnimaStock-v$VERSION-Windows-Deploy.tar.gz -C deploy UnimaStock-v$VERSION

# 7. Générer le checksum
shasum -a 256 UnimaStock-v$VERSION-Windows-Deploy.tar.gz > UnimaStock-v$VERSION-Windows-Deploy.tar.gz.sha256

echo "✅ Release v$VERSION créée avec succès !"
echo "📁 Fichier: UnimaStock-v$VERSION-Windows-Deploy.tar.gz"
```

## 📝 TYPES DE MISES À JOUR

### **MISE À JOUR MINEURE (1.0.0 → 1.1.0)**
- Nouvelles fonctionnalités
- Améliorations interface
- Nouvelles options

**Exemple :**
```bash
# Ajouter une fonctionnalité de codes-barres
./generate-release.sh 1.1.0
```

### **MISE À JOUR CORRECTIVE (1.0.0 → 1.0.1)**
- Corrections de bugs
- Améliorations performances
- Corrections sécurité

**Exemple :**
```bash
# Corriger un bug de calcul
./generate-release.sh 1.0.1
```

### **MISE À JOUR MAJEURE (1.0.0 → 2.0.0)**
- Changements importants
- Nouvelle architecture
- Incompatibilités possibles

**Exemple :**
```bash
# Refonte complète de l'interface
./generate-release.sh 2.0.0
```

## 🗃️ GESTION DES MIGRATIONS DE BASE DE DONNÉES

### **Structure des migrations :**
```
database/
├── schema.sql                    # Schéma de base
├── migrations/
│   ├── v1.0.1_fix_tva.sql       # Correction TVA
│   ├── v1.1.0_add_barcode.sql   # Ajout codes-barres
│   └── v2.0.0_new_structure.sql # Nouvelle structure
```

### **Système de migration automatique :**
```java
// Dans DatabaseConnection.java
public class DatabaseMigration {
    private static final String CURRENT_VERSION = "1.1.0";
    
    public void applyMigrations() {
        String dbVersion = getCurrentDatabaseVersion();
        if (needsUpdate(dbVersion, CURRENT_VERSION)) {
            applyMigrationScripts(dbVersion, CURRENT_VERSION);
        }
    }
}
```

## 📋 CHECKLIST AVANT RELEASE

### ✅ **Tests obligatoires :**
- [ ] Compilation sans erreur
- [ ] Tests unitaires passent
- [ ] Interface fonctionne correctement
- [ ] Base de données se met à jour
- [ ] Factures se génèrent correctement
- [ ] Tous les modules fonctionnent

### ✅ **Documentation :**
- [ ] README.md mis à jour
- [ ] VERSION.txt complété
- [ ] Changelog documenté
- [ ] Guide d'installation vérifié

### ✅ **Package :**
- [ ] JAR exécutable créé
- [ ] Scripts Windows fonctionnels
- [ ] Base de données incluse
- [ ] Configuration par défaut

## 🚀 DÉPLOIEMENT DE LA MISE À JOUR

### **Pour les utilisateurs existants :**

1. **Mise à jour simple (même structure) :**
   - Remplacer uniquement le fichier `.jar`
   - Conserver la base de données existante

2. **Mise à jour avec migration :**
   - Sauvegarder la base de données
   - Installer la nouvelle version
   - Appliquer les migrations automatiquement

3. **Mise à jour majeure :**
   - Créer un nouvel installateur
   - Outil de migration des données
   - Guide de migration détaillé

## 📞 EXEMPLE PRATIQUE

### **Scénario : Ajouter la gestion des codes-barres**

```bash
# 1. Modifier le code (ajouter champs, interface, etc.)

# 2. Créer la migration
echo "ALTER TABLE article ADD COLUMN code_barre TEXT;" > database/migrations/v1.1.0_add_barcode.sql

# 3. Mettre à jour la version dans pom.xml
# <version>1.1.0</version>

# 4. Générer la release
./generate-release.sh 1.1.0

# 5. Tester le package
tar -xzf UnimaStock-v1.1.0-Windows-Deploy.tar.gz
cd UnimaStock-v1.1.0
./run-windows.bat

# 6. Distribuer aux utilisateurs
```

## 🎯 BONNES PRATIQUES

1. **Toujours tester** avant de distribuer
2. **Documenter** chaque changement
3. **Conserver** les versions précédentes
4. **Sauvegarder** les données utilisateur
5. **Prévoir** un plan de retour en arrière

Avec ce système, vous pouvez facilement gérer toutes les mises à jour futures d'UnimaStock ! 🚀