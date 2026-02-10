@echo off
REM Script pour créer une nouvelle version de UnimaStock

echo ========================================
echo   Creation Nouvelle Version UnimaStock
echo ========================================
echo.

set /p NEW_VERSION="Entrez le numero de la nouvelle version (ex: 1.1.0): "

if "%NEW_VERSION%"=="" (
    echo [ERREUR] Numero de version requis
    pause
    exit /b 1
)

echo.
echo Creation de la version v%NEW_VERSION%...
echo.

REM Créer le dossier de travail
set WORK_DIR=release-v%NEW_VERSION%
mkdir "%WORK_DIR%" 2>nul
mkdir "%WORK_DIR%\database" 2>nul

REM Créer le fichier de planification
(
echo # Planification v%NEW_VERSION%
echo.
echo **Date de debut**: %DATE%
echo.
echo ## Objectifs
echo.
echo - [ ] Objectif 1
echo - [ ] Objectif 2
echo.
echo ## Modifications Base de Donnees
echo.
echo - [ ] Ajouter table: 
echo - [ ] Ajouter colonne: 
echo.
echo ## Fichiers a Creer
echo.
echo - [ ] Controller: 
echo - [ ] DAO: 
echo - [ ] Model: 
echo.
echo ## Tests
echo.
echo - [ ] Test fonctionnalite 1
echo - [ ] Test migration BDD
) > "%WORK_DIR%\PLANIFICATION_v%NEW_VERSION%.md"

REM Créer le fichier de notes de version
(
echo # Notes de Version v%NEW_VERSION%
echo.
echo **Date**: %DATE%
echo.
echo ## Nouvelles Fonctionnalites
echo.
echo - 
echo.
echo ## Ameliorations
echo.
echo - 
echo.
echo ## Corrections
echo.
echo - 
) > "%WORK_DIR%\NOTES_VERSION_%NEW_VERSION%.md"

REM Créer le script de migration
(
echo -- Script de migration vers v%NEW_VERSION%
echo -- Date: %DATE%
echo.
echo -- Exemple: Creer une table
echo -- CREATE TABLE IF NOT EXISTS nouvelle_table ^(
echo --     id INTEGER PRIMARY KEY AUTOINCREMENT,
echo --     nom TEXT NOT NULL
echo -- ^);
echo.
echo -- Enregistrer la version
echo INSERT OR REPLACE INTO app_version ^(version, date_migration^) 
echo VALUES ^('%NEW_VERSION%', datetime^('now'^)^);
) > "%WORK_DIR%\database\update_v%NEW_VERSION%.sql"

REM Créer le TODO
(
echo # TODO pour v%NEW_VERSION%
echo.
echo ## Phase 1: Developpement
echo - [ ] Mettre a jour pom.xml
echo - [ ] Mettre a jour MainApp.java
echo - [ ] Mettre a jour UnimaStock-Setup.iss
echo - [ ] Developper les fonctionnalites
echo.
echo ## Phase 2: Tests
echo - [ ] Tester les fonctionnalites
echo - [ ] Tester la migration BDD
echo.
echo ## Phase 3: Release
echo - [ ] Compiler: mvn clean package
echo - [ ] Generer le package
echo - [ ] Tester l'installation
) > "%WORK_DIR%\TODO.md"

echo.
echo [OK] Structure creee dans: %WORK_DIR%
echo.
echo Fichiers crees:
echo    - PLANIFICATION_v%NEW_VERSION%.md
echo    - NOTES_VERSION_%NEW_VERSION%.md
echo    - database\update_v%NEW_VERSION%.sql
echo    - TODO.md
echo.
echo Prochaines etapes:
echo    1. Consultez %WORK_DIR%\TODO.md
echo    2. Completez la planification
echo    3. Developpez les fonctionnalites
echo    4. Testez tout
echo    5. Generez le package
echo.
pause
