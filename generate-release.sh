#!/bin/bash
# Script de génération automatique de release UnimaStock

VERSION=$1
if [ -z "$VERSION" ]; then
    echo "❌ Usage: ./generate-release.sh <version>"
    echo "📝 Exemple: ./generate-release.sh 1.1.0"
    exit 1
fi

echo "🚀 Génération de la release UnimaStock v$VERSION"
echo "================================================"

# 1. Vérifier que Maven est installé
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven n'est pas installé"
    exit 1
fi

# 2. Nettoyer et compiler
echo "📦 Compilation du projet..."
mvn clean compile package -q
if [ $? -ne 0 ]; then
    echo "❌ Erreur de compilation"
    exit 1
fi

# 3. Créer le dossier de déploiement
echo "📁 Création du package de déploiement..."
DEPLOY_DIR="deploy/UnimaStock-v$VERSION"
rm -rf "$DEPLOY_DIR"
mkdir -p "$DEPLOY_DIR"

# 4. Copier les fichiers principaux
echo "📋 Copie des fichiers..."
cp target/unimastock-*.jar "$DEPLOY_DIR/unimastock-v$VERSION.jar"
cp -r database "$DEPLOY_DIR/"
mkdir -p "$DEPLOY_DIR/factures"
cp facture.properties "$DEPLOY_DIR/"
cp UnimaStock-Setup.iss "$DEPLOY_DIR/"
cp LICENSE.txt "$DEPLOY_DIR/"
cp README.md "$DEPLOY_DIR/"

# 5. Créer le script de lancement Windows
echo "🖥️ Création des scripts Windows..."
cat > "$DEPLOY_DIR/run-windows.bat" << EOF
@echo off
echo ========================================
echo       UNIMASTOCK v$VERSION - Demarrage
echo ========================================
echo.

REM Verifier si Java est installe
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERREUR: Java n'est pas installe ou n'est pas dans le PATH
    echo Veuillez installer Java 17 ou superieur
    echo.
    pause
    exit /b 1
)

REM Creer les dossiers necessaires
if not exist "database" mkdir database
if not exist "factures" mkdir factures

REM Lancer l'application
echo Lancement d'UnimaStock v$VERSION...
echo.
java -jar unimastock-v$VERSION.jar

REM En cas d'erreur
if %errorlevel% neq 0 (
    echo.
    echo ERREUR: Impossible de lancer l'application
    echo Code d'erreur: %errorlevel%
    echo.
    pause
)
EOF

# 6. Créer le script d'installation Java
cat > "$DEPLOY_DIR/install-java.bat" << 'EOF'
@echo off
echo ========================================
echo    INSTALLATION JAVA POUR UNIMASTOCK
echo ========================================
echo.
echo Ce script vous aide a installer Java 17 requis pour UnimaStock
echo.
echo Options d'installation:
echo 1. Telecharger Java depuis Oracle (recommande)
echo 2. Telecharger OpenJDK (gratuit)
echo 3. Verifier si Java est deja installe
echo.

:menu
set /p choice="Votre choix (1-3): "

if "%choice%"=="1" (
    echo Ouverture du site Oracle Java...
    start https://www.oracle.com/java/technologies/downloads/#java17
    goto end
)

if "%choice%"=="2" (
    echo Ouverture du site OpenJDK...
    start https://adoptium.net/temurin/releases/?version=17
    goto end
)

if "%choice%"=="3" (
    echo Verification de Java...
    java -version
    if %errorlevel% equ 0 (
        echo Java est installe et fonctionnel !
    ) else (
        echo Java n'est pas installe ou non configure
    )
    goto end
)

echo Choix invalide, veuillez reessayer
goto menu

:end
echo.
echo Apres installation de Java, lancez run-windows.bat
pause
EOF

# 7. Créer le fichier de version
echo "📄 Création du fichier de version..."
cat > "$DEPLOY_DIR/VERSION.txt" << EOF
UNIMASTOCK - VERSION $VERSION
Date de release: $(date +"%B %Y")
Build: $(date +"%Y%m%d-%H%M")

NOUVEAUTÉS DE CETTE VERSION:
- [À compléter selon les modifications apportées]

CORRECTIONS:
- [À compléter selon les bugs corrigés]

TECHNOLOGIES:
- Java 17+
- SQLite 3.44
- iText 8.0 (PDF)
- MaterialFX 11.17
- Maven

COMPATIBILITÉ:
- Windows 10/11 (64-bit recommandé)
- macOS 10.15+
- Linux Ubuntu 20.04+

COMPTES PAR DÉFAUT:
- Admin: admin / admin123
- User1: user1 / user123
- User2: user2 / user123
EOF

# 8. Créer le guide d'installation
cat > "$DEPLOY_DIR/README-INSTALLATION.txt" << EOF
========================================
    UNIMASTOCK v$VERSION - INSTALLATION
========================================

CONTENU DU PACKAGE:
- unimastock-v$VERSION.jar    : Application principale
- database/                   : Base de données SQLite
- factures/                   : Dossier des factures PDF
- facture.properties          : Configuration des factures
- run-windows.bat             : Script de lancement
- install-java.bat            : Assistant installation Java
- UnimaStock-Setup.iss        : Script Inno Setup
- VERSION.txt                 : Informations de version

INSTALLATION RAPIDE:
1. Extraire tous les fichiers dans un dossier
2. Double-cliquer sur "install-java.bat" si Java n'est pas installé
3. Double-cliquer sur "run-windows.bat" pour lancer l'application

PRÉREQUIS:
- Windows 10/11 (64-bit recommandé)
- Java 17 ou supérieur
- 2 GB RAM minimum
- 500 MB espace disque

SUPPORT:
- Email: support@unimatica.ma
- Version: $VERSION
- Date: $(date +"%B %Y")

Développé par UNIMATICA
EOF

# 9. Créer l'archive
echo "📦 Création de l'archive tar.gz..."
ARCHIVE_NAME="UnimaStock-v$VERSION-Windows-Deploy.tar.gz"
tar -czf "$ARCHIVE_NAME" -C deploy "UnimaStock-v$VERSION"

# 10. Générer le checksum
echo "🔐 Génération du checksum..."
shasum -a 256 "$ARCHIVE_NAME" > "$ARCHIVE_NAME.sha256"

# 11. Afficher le résumé
echo ""
echo "✅ Release v$VERSION créée avec succès !"
echo "================================================"
echo "📁 Archive: $ARCHIVE_NAME"
echo "📊 Taille: $(ls -lh "$ARCHIVE_NAME" | awk '{print $5}')"
echo "🔐 Checksum: $ARCHIVE_NAME.sha256"
echo ""
echo "📋 Contenu du package:"
echo "   - Application JAR v$VERSION"
echo "   - Base de données SQLite"
echo "   - Scripts de lancement Windows"
echo "   - Configuration des factures"
echo "   - Documentation complète"
echo ""
echo "🚀 Prêt pour le déploiement !"
echo ""
echo "📝 N'oubliez pas de:"
echo "   1. Tester l'archive sur Windows"
echo "   2. Mettre à jour le changelog"
echo "   3. Documenter les nouveautés"
echo "   4. Distribuer aux utilisateurs"
EOF