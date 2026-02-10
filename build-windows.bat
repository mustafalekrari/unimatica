@echo off
echo ========================================
echo  UnimaStock - Build Windows Installer
echo ========================================
echo.

echo Etape 1: Nettoyage et compilation...
call mvn clean package
if %ERRORLEVEL% NEQ 0 (
    echo ERREUR: La compilation a echoue
    pause
    exit /b 1
)

echo.
echo Etape 2: Creation de l'installateur Windows...
jpackage --input target ^
  --name UnimaStock ^
  --main-jar unimastock-1.0.0.jar ^
  --main-class com.unimatic.unimastock.MainApp ^
  --type exe ^
  --win-dir-chooser ^
  --win-menu ^
  --win-shortcut ^
  --app-version 1.0.0 ^
  --vendor "Unimatic" ^
  --description "Application de gestion de stock et facturation"

if %ERRORLEVEL% NEQ 0 (
    echo ERREUR: La creation de l'installateur a echoue
    pause
    exit /b 1
)

echo.
echo ========================================
echo  Build termine avec succes!
echo  L'installateur se trouve dans le dossier courant
echo ========================================
pause
