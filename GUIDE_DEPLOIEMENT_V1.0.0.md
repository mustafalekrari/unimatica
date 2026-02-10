# Guide de Déploiement UnimaStock v1.0.0

## 📦 Package de Déploiement

**Fichier**: `UnimaStock-v1.0.0-Windows-Deploy.tar.gz` (44 MB)  
**Checksum SHA256**: `8262bfb12bf35bc79b60a8969d2f9e1a67745175cc860b2629cc729e40e22572`

## 🆕 Nouvelles Fonctionnalités v1.0.0

### Statistiques Financières Avancées
- **Mode MENSUEL**: Consultation des statistiques par mois avec navigation
- **Mode ANNUEL**: Consultation des statistiques par année
- **Mode BILAN TOTAL**: Vue d'ensemble de toutes les périodes
- Navigation intuitive avec boutons Précédent/Suivant
- Sélection rapide via ComboBox (mois et année)
- Calculs automatiques: Total Achats, Total Ventes, Gains/Pertes, Taux de Marge

### Autres Fonctionnalités
- Système de facturation PDF professionnel
- Configuration personnalisable des factures
- Gestion complète des achats et ventes
- Historique détaillé avec recherche
- Système d'authentification sécurisé
- Journalisation des activités

## 📋 Contenu du Package

```
UnimaStock/
├── unimastock-1.0.0.jar           # Application principale (44 MB)
├── run-windows.bat                # Lanceur Windows
├── install-java.bat               # Installation Java
├── update-database.bat            # Mise à jour BDD
├── UnimaStock-Setup.iss           # Script Inno Setup
├── facture.properties             # Configuration factures
├── LICENSE.txt                    # Licence
├── README.md                      # Documentation
├── README-INSTALLATION.txt        # Guide d'installation
├── VERSION.txt                    # Notes de version
├── database/
│   ├── stock.db                  # Base de données SQLite
│   ├── schema.sql                # Schéma complet
│   ├── init_data.sql             # Données initiales
│   ├── update_schema.sql         # Mise à jour schéma
│   ├── update_tva_schema.sql     # Mise à jour TVA
│   └── README.md                 # Documentation BDD
└── factures/                      # Dossier pour les factures PDF
```

## 🚀 Déploiement sur Windows

### Étape 1: Transférer le Package

1. Copiez `UnimaStock-v1.0.0-Windows-Deploy.tar.gz` sur votre machine Windows
2. Vérifiez l'intégrité avec le fichier `.sha256` (optionnel)

### Étape 2: Extraire le Package

**Option A: Avec 7-Zip (Recommandé)**
```
1. Téléchargez 7-Zip: https://www.7-zip.org/
2. Clic droit sur le fichier .tar.gz
3. 7-Zip > Extraire ici
4. Extraire à nouveau le fichier .tar obtenu
```

**Option B: Avec WinRAR**
```
1. Clic droit sur le fichier .tar.gz
2. Extraire ici
3. Extraire le fichier .tar
```

**Option C: Avec PowerShell**
```powershell
tar -xzf UnimaStock-v1.0.0-Windows-Deploy.tar.gz
```

### Étape 3: Créer l'Installateur (Optionnel)

Si vous voulez créer un installateur `.exe`:

1. **Installer Inno Setup 6**
   - Téléchargez: https://jrsoftware.org/isdl.php
   - Installez Inno Setup sur Windows

2. **Compiler l'installateur**
   ```
   1. Ouvrez "UnimaStock-Setup.iss" avec Inno Setup
   2. Cliquez sur "Build" > "Compile"
   3. L'installateur sera créé dans le dossier "Output"
   ```

3. **Distribuer l'installateur**
   - Le fichier `UnimaStock-Setup.exe` sera créé
   - Taille: ~45 MB
   - Peut être distribué aux utilisateurs finaux

### Étape 4: Installation

**Méthode A: Avec l'installateur (si créé)**
```
1. Double-cliquez sur "UnimaStock-Setup.exe"
2. Suivez l'assistant d'installation
3. L'application sera installée dans C:\Program Files\UnimaStock
4. Un raccourci sera créé sur le Bureau
```

**Méthode B: Installation manuelle**
```
1. Copiez le dossier "UnimaStock" où vous voulez
   (ex: C:\UnimaStock)
2. Double-cliquez sur "install-java.bat" si Java n'est pas installé
3. Double-cliquez sur "run-windows.bat" pour lancer l'application
```

## ⚙️ Configuration Requise

- **OS**: Windows 10/11 (64-bit)
- **Java**: Version 17 ou supérieure
- **RAM**: 4 GB minimum (8 GB recommandé)
- **Disque**: 500 MB d'espace libre
- **Résolution**: 1280x720 minimum

## 🔐 Première Connexion

**Identifiants par défaut:**
- Nom d'utilisateur: `admin`
- Mot de passe: `admin123`

⚠️ **IMPORTANT**: Changez le mot de passe après la première connexion!

## 📊 Utilisation des Statistiques

### Mode MENSUEL
1. Cliquez sur le bouton "📅 Mensuel"
2. Sélectionnez le mois dans la liste déroulante
3. Sélectionnez l'année
4. Utilisez les boutons ◀ ▶ pour naviguer entre les mois

### Mode ANNUEL
1. Cliquez sur le bouton "📆 Annuel"
2. Sélectionnez l'année dans la liste déroulante
3. Utilisez les boutons ◀ ▶ pour naviguer entre les années

### Mode BILAN TOTAL
1. Cliquez sur le bouton "📊 Bilan Total"
2. Consultez les statistiques globales de toutes les périodes

## 🔄 Mise à Jour depuis une Version Antérieure

Si vous avez déjà une version de UnimaStock:

1. **Sauvegarder vos données**
   ```
   copy database\stock.db database\stock.db.backup
   copy facture.properties facture.properties.backup
   ```

2. **Remplacer le fichier JAR**
   ```
   copy unimastock-1.0.0.jar C:\VotreInstallation\
   ```

3. **Mettre à jour la base de données**
   ```
   Double-cliquez sur update-database.bat
   ```

4. **Conserver votre configuration**
   - Gardez votre fichier `facture.properties`
   - Gardez votre dossier `factures/`

## 🛠️ Dépannage

### Java n'est pas reconnu
```
Solution: Exécutez install-java.bat et installez Java 17
```

### L'application ne démarre pas
```
1. Vérifiez que Java 17+ est installé: java -version
2. Vérifiez que le fichier .jar existe
3. Consultez les logs dans la console
```

### Base de données verrouillée
```
Solution: Fermez toutes les instances de l'application
```

### Factures non générées
```
1. Vérifiez que le dossier "factures/" existe
2. Vérifiez les permissions d'écriture
3. Configurez les informations dans Configuration > Factures
```

## 📝 Notes Importantes

1. **Base de données**: SQLite est utilisé, pas besoin de serveur SQL
2. **Réseau**: L'application peut fonctionner en réseau si la base est partagée
3. **Sauvegardes**: Sauvegardez régulièrement `database/stock.db`
4. **Factures**: Les PDF sont stockés dans le dossier `factures/`
5. **Configuration**: Personnalisez `facture.properties` pour vos besoins

## 📞 Support

Pour toute question ou assistance:
- Email: support@unimatic.com
- Documentation complète incluse dans le package

## ✅ Checklist de Déploiement

- [ ] Package transféré sur Windows
- [ ] Package extrait avec succès
- [ ] Java 17+ installé et vérifié
- [ ] Application lancée avec run-windows.bat
- [ ] Connexion réussie avec admin/admin123
- [ ] Mot de passe admin changé
- [ ] Configuration des factures complétée
- [ ] Test de création d'article
- [ ] Test de vente et génération de facture
- [ ] Test des statistiques (3 modes)
- [ ] Sauvegarde de la base de données configurée

---

**Version**: 1.0.0  
**Date**: 08/02/2026  
**Taille du package**: 44 MB  
**Checksum**: 8262bfb12bf35bc79b60a8969d2f9e1a67745175cc860b2629cc729e40e22572
