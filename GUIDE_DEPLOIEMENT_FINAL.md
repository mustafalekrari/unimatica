# 🚀 GUIDE DE DÉPLOIEMENT UNIMASTOCK v1.0.0

## 📦 FICHIER GÉNÉRÉ

**Fichier principal :** `UnimaStock-v1.0.0-Windows-Deploy.tar.gz` (44 MB)
**Checksum :** `UnimaStock-v1.0.0-Windows-Deploy.tar.gz.sha256`

## 📋 CONTENU DU PACKAGE

```
UnimaStock/
├── unimastock-1.0.0.jar          # Application principale (JAR exécutable)
├── database/                     # Base de données SQLite
│   ├── stock.db                  # Base de données avec données de test
│   ├── schema.sql                # Schéma de base
│   ├── init_data.sql             # Données initiales
│   └── update_tva_schema.sql     # Mise à jour TVA
├── factures/                     # Dossier des factures PDF (vide)
├── facture.properties            # Configuration des factures
├── run-windows.bat               # Script de lancement Windows
├── install-java.bat              # Assistant installation Java
├── update-database.bat           # Mise à jour base de données
├── UnimaStock-Setup.iss          # Script Inno Setup
├── README-INSTALLATION.txt       # Guide d'installation
├── VERSION.txt                   # Informations de version
└── LICENSE.txt                   # Licence
```

## 🔧 ÉTAPES DE DÉPLOIEMENT SUR WINDOWS

### 1. **Extraction du package**
```bash
# Sur Windows avec 7-Zip, WinRAR ou PowerShell
tar -xzf UnimaStock-v1.0.0-Windows-Deploy.tar.gz
```

### 2. **Installation Java (si nécessaire)**
- Double-cliquer sur `install-java.bat`
- Suivre les instructions pour installer Java 17+

### 3. **Lancement rapide**
- Double-cliquer sur `run-windows.bat`
- L'application se lance automatiquement

### 4. **Création d'un installateur (optionnel)**
- Installer [Inno Setup](https://jrsoftware.org/isinfo.php)
- Ouvrir `UnimaStock-Setup.iss` avec Inno Setup
- Compiler pour créer `UnimaStock-Setup.exe`
- Distribuer l'installateur aux utilisateurs finaux

## 👥 COMPTES PAR DÉFAUT

| Utilisateur | Mot de passe | Rôle  |
|-------------|--------------|-------|
| admin       | admin123     | Admin |
| user1       | user123      | User  |
| user2       | user123      | User  |

## ✅ FONCTIONNALITÉS INCLUSES

- ✅ **Gestion des articles** : Ajout, modification, suivi des stocks
- ✅ **Système de ventes** : Interface complète avec calculs HT/TTC/TVA
- ✅ **Gestion des achats** : Enregistrement et historique
- ✅ **Factures PDF** : Génération automatique avec modèle professionnel
- ✅ **Configuration** : Personnalisation des informations entreprise
- ✅ **Statistiques** : Totaux des achats, ventes, gains/pertes
- ✅ **Historiques** : Ventes et achats avec recherche
- ✅ **Multi-utilisateurs** : Admin et utilisateurs standards

## 🔍 VÉRIFICATION D'INTÉGRITÉ

```bash
# Vérifier le checksum SHA256
shasum -a 256 -c UnimaStock-v1.0.0-Windows-Deploy.tar.gz.sha256
```

## 🆘 SUPPORT ET DÉPANNAGE

### Problèmes courants :

1. **"Java n'est pas reconnu"**
   - Installer Java 17+ depuis Oracle ou OpenJDK
   - Vérifier la variable PATH Windows

2. **"Base de données verrouillée"**
   - Fermer toutes les instances d'UnimaStock
   - Redémarrer l'application

3. **"Factures ne s'ouvrent pas"**
   - Vérifier les permissions du dossier `factures/`
   - Installer un lecteur PDF (Adobe Reader)

4. **"Interface ne s'affiche pas correctement"**
   - Vérifier la résolution d'écran (minimum 1024x768)
   - Mettre à jour les pilotes graphiques

## 📞 CONTACT

- **Email :** support@unimatica.ma
- **Version :** 1.0.0 Final
- **Date :** Février 2026

## 🎯 PRÊT POUR LA PRODUCTION

Le package `UnimaStock-v1.0.0-Windows-Deploy.tar.gz` contient tout le nécessaire pour déployer UnimaStock sur Windows. L'application est **100% fonctionnelle** et prête pour vos utilisateurs !

**Bonne installation ! 🚀**