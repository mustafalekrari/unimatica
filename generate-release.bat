@echo off
REM Script de génération automatique de release UnimaStock pour Windows

set VERSION=%1
if "%VERSION%"=="" (
    echo ❌ Usage: generate-release.bat ^<version^>
    echo 📝 Exemple: generate-release.bat 1.1.0
    exit /b 1
)

echo 🚀 Génération de la release UnimaStock v%VERSION%
echo ================================================

REM 1. Vérifier que Maven est installé
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Maven n'est pas installé
    exit /b 1
)

REM 2. Nettoyer et compiler
echo 📦 Compilation du projet...
mvn clean compile package -q
if %errorlevel% neq 0 (
    echo ❌ Erreur de compilation
    exit /b 1
)

REM 3. Créer le dossier de déploiement
echo 📁 Création du package de déploiement...
set DEPLOY_DIR=deploy\UnimaStock-v%VERSION%
if exist "%DEPLOY_DIR%" rmdir /s /q "%DEPLOY_DIR%"
mkdir "%DEPLOY_DIR%"

REM 4. Copier les fichiers principaux
echo 📋 Copie des fichiers...
copy target\unimastock-*.jar "%DEPLOY_DIR%\unimastock-v%VERSION%.jar" >nul
xcopy database "%DEPLOY_DIR%\database\" /e /i /q >nul
mkdir "%DEPLOY_DIR%\factures" >nul 2>&1
copy facture.properties "%DEPLOY_DIR%\" >nul
copy UnimaStock-Setup.iss "%DEPLOY_DIR%\" >nul
copy LICENSE.txt "%DEPLOY_DIR%\" >nul
copy README.md "%DEPLOY_DIR%\" >nul

REM 5. Créer le script de lancement Windows
echo 🖥️ Création des scripts Windows...
(
echo @echo off
echo echo ========================================
echo echo       UNIMASTOCK v%VERSION% - Demarrage
echo echo ========================================
echo echo.
echo.
echo REM Verifier si Java est installe
echo java -version ^>nul 2^>^&1
echo if %%errorlevel%% neq 0 ^(
echo     echo ERREUR: Java n'est pas installe ou n'est pas dans le PATH
echo     echo Veuillez installer Java 17 ou superieur
echo     echo.
echo     pause
echo     exit /b 1
echo ^)
echo.
echo REM Creer les dossiers necessaires
echo if not exist "database" mkdir database
echo if not exist "factures" mkdir factures
echo.
echo REM Lancer l'application
echo echo Lancement d'UnimaStock v%VERSION%...
echo echo.
echo java -jar unimastock-v%VERSION%.jar
echo.
echo REM En cas d'erreur
echo if %%errorlevel%% neq 0 ^(
echo     echo.
echo     echo ERREUR: Impossible de lancer l'application
echo     echo Code d'erreur: %%errorlevel%%
echo     echo.
echo     pause
echo ^)
) > "%DEPLOY_DIR%\run-windows.bat"

REM 6. Créer le fichier de version
echo 📄 Création du fichier de version...
(
echo UNIMASTOCK - VERSION %VERSION%
echo Date de release: %date%
echo Build: %date%-%time%
echo.
echo NOUVEAUTÉS DE CETTE VERSION:
echo - [À compléter selon les modifications apportées]
echo.
echo CORRECTIONS:
echo - [À compléter selon les bugs corrigés]
echo.
echo TECHNOLOGIES:
echo - Java 17+
echo - SQLite 3.44
echo - iText 8.0 ^(PDF^)
echo - MaterialFX 11.17
echo - Maven
echo.
echo COMPATIBILITÉ:
echo - Windows 10/11 ^(64-bit recommandé^)
echo - macOS 10.15+
echo - Linux Ubuntu 20.04+
echo.
echo COMPTES PAR DÉFAUT:
echo - Admin: admin / admin123
echo - User1: user1 / user123
echo - User2: user2 / user123
) > "%DEPLOY_DIR%\VERSION.txt"

REM 7. Créer l'archive (nécessite 7-Zip ou tar)
echo 📦 Création de l'archive...
set ARCHIVE_NAME=UnimaStock-v%VERSION%-Windows-Deploy.tar.gz

REM Essayer avec tar (Windows 10+)
tar -czf "%ARCHIVE_NAME%" -C deploy "UnimaStock-v%VERSION%" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Archive créée avec tar
) else (
    REM Essayer avec 7-Zip
    "C:\Program Files\7-Zip\7z.exe" a -tgzip "%ARCHIVE_NAME%" "deploy\UnimaStock-v%VERSION%\*" >nul 2>&1
    if %errorlevel% equ 0 (
        echo ✅ Archive créée avec 7-Zip
    ) else (
        echo ⚠️ Archive non créée - installer 7-Zip ou utiliser Windows 10+
        echo 📁 Package disponible dans: %DEPLOY_DIR%
    )
)

REM 8. Afficher le résumé
echo.
echo ✅ Release v%VERSION% créée avec succès !
echo ================================================
if exist "%ARCHIVE_NAME%" (
    echo 📁 Archive: %ARCHIVE_NAME%
    for %%A in ("%ARCHIVE_NAME%") do echo 📊 Taille: %%~zA bytes
)
echo 📁 Dossier: %DEPLOY_DIR%
echo.
echo 📋 Contenu du package:
echo    - Application JAR v%VERSION%
echo    - Base de données SQLite
echo    - Scripts de lancement Windows
echo    - Configuration des factures
echo    - Documentation complète
echo.
echo 🚀 Prêt pour le déploiement !
echo.
echo 📝 N'oubliez pas de:
echo    1. Tester l'archive sur Windows
echo    2. Mettre à jour le changelog
echo    3. Documenter les nouveautés
echo    4. Distribuer aux utilisateurs
echo.
pause