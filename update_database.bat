@echo off
echo Mise à jour de la base de données pour ajouter la colonne TVA...

REM Utiliser sqlite3 pour exécuter le script de mise à jour
sqlite3 database\stock.db < database\update_tva_schema.sql

echo Mise à jour terminée !
pause