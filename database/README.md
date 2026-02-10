# Configuration de la base de données SQLite

## Emplacement

La base de données SQLite est stockée localement :
```
C:/StockPneumatique/database/stock.db
```

## Initialisation automatique

L'application crée automatiquement :
- Le dossier `C:/StockPneumatique/database/`
- Le fichier `stock.db`
- Les tables nécessaires au premier lancement

## Structure

- **article** : Gestion des pièces pneumatiques
- **vente** : Enregistrement des ventes
- **ligne_vente** : Détails des articles vendus

## Outils de visualisation

Pour consulter la base de données :
- DB Browser for SQLite (https://sqlitebrowser.org/)
- DBeaver
- SQLite Studio
