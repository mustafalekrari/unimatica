#!/bin/bash
# Script pour créer une nouvelle version de UnimaStock

echo "╔════════════════════════════════════════════════════════════════╗"
echo "║         Création d'une Nouvelle Version UnimaStock            ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""

# Demander le numéro de version
read -p "Entrez le numéro de la nouvelle version (ex: 1.1.0): " NEW_VERSION

if [ -z "$NEW_VERSION" ]; then
    echo "❌ Erreur: Numéro de version requis"
    exit 1
fi

echo ""
echo "📋 Création de la version v$NEW_VERSION..."
echo ""

# 1. Créer le dossier de travail
WORK_DIR="release-v$NEW_VERSION"
mkdir -p "$WORK_DIR"

# 2. Créer le fichier de planification
cat > "$WORK_DIR/PLANIFICATION_v${NEW_VERSION}.md" << EOF
# Planification v${NEW_VERSION}

**Date de début**: $(date +%d/%m/%Y)

## 🎯 Objectifs

- [ ] Objectif 1
- [ ] Objectif 2
- [ ] Objectif 3

## 🗄️ Modifications Base de Données

- [ ] Ajouter table: 
- [ ] Ajouter colonne: 
- [ ] Modifier contrainte: 

## 📝 Fichiers à Créer

- [ ] Controller: 
- [ ] DAO: 
- [ ] Model: 
- [ ] Vue FXML: 

## 📝 Fichiers à Modifier

- [ ] pom.xml (version)
- [ ] MainApp.java (version)
- [ ] UnimaStock-Setup.iss (version)
- [ ] 

## 🧪 Tests à Effectuer

- [ ] Test fonctionnalité 1
- [ ] Test fonctionnalité 2
- [ ] Test migration BDD
- [ ] Test sur Windows
- [ ] Test sur Mac

## 📖 Documentation

- [ ] Mettre à jour README.md
- [ ] Créer NOTES_VERSION_${NEW_VERSION}.md
- [ ] Mettre à jour guides utilisateur

## ✅ Checklist Finale

- [ ] Compilation réussie
- [ ] Tous les tests passent
- [ ] Documentation complète
- [ ] Package créé
- [ ] Checksum généré
EOF

# 3. Créer le fichier de notes de version
cat > "$WORK_DIR/NOTES_VERSION_${NEW_VERSION}.md" << EOF
# Notes de Version v${NEW_VERSION}

**Date de sortie**: $(date +%d/%m/%Y)

## 🆕 Nouvelles Fonctionnalités

- 

## 🔧 Améliorations

- 

## 🐛 Corrections de Bugs

- 

## 🗄️ Modifications Base de Données

- 

## ⚠️ Notes Importantes

- Sauvegardez votre base de données avant la mise à jour
- La migration est automatique au premier lancement

## 📦 Installation

Voir GUIDE_DEPLOIEMENT_V${NEW_VERSION}.md

## 🔄 Mise à Jour depuis v1.0.0

1. Sauvegarder: \`copy database\\stock.db database\\stock.db.backup\`
2. Remplacer le fichier JAR
3. Lancer l'application (migration automatique)

---

**Checksum SHA256**: [À générer]
EOF

# 4. Créer le script de migration BDD
mkdir -p "$WORK_DIR/database"
cat > "$WORK_DIR/database/update_v${NEW_VERSION}.sql" << EOF
-- Script de migration vers v${NEW_VERSION}
-- Date: $(date +%d/%m/%Y)

-- Exemple: Créer une nouvelle table
-- CREATE TABLE IF NOT EXISTS nouvelle_table (
--     id INTEGER PRIMARY KEY AUTOINCREMENT,
--     nom TEXT NOT NULL,
--     date_creation DATETIME DEFAULT CURRENT_TIMESTAMP
-- );

-- Exemple: Ajouter une colonne
-- ALTER TABLE article ADD COLUMN nouvelle_colonne TEXT;

-- Exemple: Créer un index
-- CREATE INDEX IF NOT EXISTS idx_article_nouvelle ON article(nouvelle_colonne);

-- Enregistrer la version
INSERT OR REPLACE INTO app_version (version, date_migration) 
VALUES ('${NEW_VERSION}', datetime('now'));
EOF

# 5. Créer le script de génération du package
cat > "$WORK_DIR/generate-release.sh" << 'EOFSCRIPT'
#!/bin/bash

VERSION="NEW_VERSION_PLACEHOLDER"
PACKAGE_NAME="UnimaStock-v${VERSION}-Windows-Deploy"

echo "╔════════════════════════════════════════════════════════════════╗"
echo "║              Génération du Package v${VERSION}                 ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""

# Vérifier que la compilation est à jour
if [ ! -f "target/unimastock-${VERSION}.jar" ]; then
    echo "❌ Erreur: JAR non trouvé. Compilez d'abord avec: mvn clean package"
    exit 1
fi

# Nettoyer
echo "🧹 Nettoyage..."
rm -rf deploy/UnimaStock
mkdir -p deploy/UnimaStock/database deploy/UnimaStock/factures

# Copier les fichiers
echo "📦 Copie des fichiers..."
cp target/unimastock-${VERSION}.jar deploy/UnimaStock/
cp database/*.sql database/stock.db deploy/UnimaStock/database/
cp facture.properties deploy/UnimaStock/
cp UnimaStock-Setup.iss deploy/UnimaStock/
cp LICENSE.txt README.md deploy/UnimaStock/

# Copier les scripts
cp run-windows.bat install-java.bat update-database.bat deploy/UnimaStock/

# Créer le fichier VERSION
cat > deploy/UnimaStock/VERSION.txt << EOV
UnimaStock v${VERSION}
Date: $(date +%d/%m/%Y)

Voir NOTES_VERSION_${VERSION}.md pour les détails complets
EOV

# Copier les notes de version
if [ -f "NOTES_VERSION_${VERSION}.md" ]; then
    cp NOTES_VERSION_${VERSION}.md deploy/UnimaStock/
fi

# Créer le README d'installation
cat > deploy/UnimaStock/README-INSTALLATION.txt << EOFREADME
========================================
  INSTALLATION UnimaStock v${VERSION}
========================================

MÉTHODE RAPIDE
==============
1. Double-cliquez sur run-windows.bat
2. Connectez-vous avec admin/admin123

CRÉATION DE L'INSTALLATEUR
===========================
1. Installez Inno Setup: https://jrsoftware.org/isdl.php
2. Ouvrez UnimaStock-Setup.iss
3. Cliquez sur "Build" > "Compile"

MISE À JOUR
===========
1. Sauvegardez: copy database\\stock.db database\\stock.db.backup
2. Remplacez le fichier JAR
3. Lancez l'application

Pour plus de détails, consultez NOTES_VERSION_${VERSION}.md
EOFREADME

# Créer l'archive
echo "📦 Création de l'archive..."
cd deploy
tar -czf ${PACKAGE_NAME}.tar.gz UnimaStock/
cd ..

# Checksum
echo "🔐 Génération du checksum..."
shasum -a 256 deploy/${PACKAGE_NAME}.tar.gz > deploy/${PACKAGE_NAME}.tar.gz.sha256

# Copier à la racine
cp deploy/${PACKAGE_NAME}.tar.gz .
cp deploy/${PACKAGE_NAME}.tar.gz.sha256 .

echo ""
echo "✅ Package créé avec succès!"
echo ""
echo "📦 Fichier: ${PACKAGE_NAME}.tar.gz"
ls -lh ${PACKAGE_NAME}.tar.gz
echo ""
echo "🔐 Checksum:"
cat ${PACKAGE_NAME}.tar.gz.sha256
echo ""
echo "🚀 Prêt pour le déploiement!"
EOFSCRIPT

# Remplacer le placeholder
sed -i.bak "s/NEW_VERSION_PLACEHOLDER/$NEW_VERSION/g" "$WORK_DIR/generate-release.sh"
rm "$WORK_DIR/generate-release.sh.bak"
chmod +x "$WORK_DIR/generate-release.sh"

# 6. Créer un fichier TODO
cat > "$WORK_DIR/TODO.md" << EOF
# TODO pour v${NEW_VERSION}

## Phase 1: Développement
- [ ] Mettre à jour pom.xml avec version ${NEW_VERSION}
- [ ] Mettre à jour MainApp.java avec VERSION = "${NEW_VERSION}"
- [ ] Mettre à jour UnimaStock-Setup.iss avec version ${NEW_VERSION}
- [ ] Développer les nouvelles fonctionnalités
- [ ] Créer les tests

## Phase 2: Base de Données
- [ ] Compléter database/update_v${NEW_VERSION}.sql
- [ ] Tester la migration sur une copie de la BDD
- [ ] Vérifier que les données existantes sont préservées

## Phase 3: Tests
- [ ] Tester toutes les nouvelles fonctionnalités
- [ ] Tester la migration BDD
- [ ] Tester sur Windows
- [ ] Tester sur Mac (si applicable)

## Phase 4: Documentation
- [ ] Compléter NOTES_VERSION_${NEW_VERSION}.md
- [ ] Mettre à jour README.md
- [ ] Créer guide utilisateur si nécessaire

## Phase 5: Release
- [ ] Compiler: mvn clean package
- [ ] Générer le package: ./generate-release.sh
- [ ] Vérifier le checksum
- [ ] Tester l'installation sur une machine propre

## Phase 6: Distribution
- [ ] Publier le package
- [ ] Communiquer aux utilisateurs
- [ ] Fournir les instructions de mise à jour
EOF

echo "✅ Structure créée dans le dossier: $WORK_DIR"
echo ""
echo "📁 Fichiers créés:"
echo "   - PLANIFICATION_v${NEW_VERSION}.md"
echo "   - NOTES_VERSION_${NEW_VERSION}.md"
echo "   - database/update_v${NEW_VERSION}.sql"
echo "   - generate-release.sh"
echo "   - TODO.md"
echo ""
echo "📝 Prochaines étapes:"
echo "   1. Consultez $WORK_DIR/TODO.md"
echo "   2. Complétez $WORK_DIR/PLANIFICATION_v${NEW_VERSION}.md"
echo "   3. Développez les nouvelles fonctionnalités"
echo "   4. Testez tout"
echo "   5. Exécutez $WORK_DIR/generate-release.sh"
echo ""
echo "🚀 Bonne chance avec la version v${NEW_VERSION}!"
