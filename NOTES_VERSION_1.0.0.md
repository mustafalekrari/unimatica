# Notes de Version - UnimaStock v1.0.0

**Date de sortie**: 08 Février 2026  
**Taille du package**: 44 MB

## 🎉 Nouveautés Majeures

### 📊 Système de Statistiques Financières Avancé

#### Mode MENSUEL
- Consultation des statistiques par mois
- Navigation intuitive avec boutons ◀ Précédent / Suivant ▶
- Sélection rapide du mois via ComboBox (Janvier à Décembre)
- Sélection de l'année
- Affichage: "📅 [Mois] [Année]"

#### Mode ANNUEL
- Consultation des statistiques par année complète
- Navigation entre les années
- Sélection rapide de l'année via ComboBox
- Affichage: "📆 Année [Année]"

#### Mode BILAN TOTAL
- Vue d'ensemble de toutes les périodes
- Statistiques globales depuis le début
- Affichage: "📊 BILAN TOTAL"

#### Métriques Calculées
- **Total des Achats**: Somme de tous les achats (avec TVA)
- **Total des Ventes**: Somme de toutes les ventes (avec TVA)
- **Gains/Pertes**: Différence entre ventes et achats
- **Taux de Marge**: (Gains ÷ Ventes) × 100

#### Interface
- Cartes colorées pour chaque métrique
- Couleurs dynamiques pour les gains (vert/rouge/gris)
- Boutons toggle pour changer de mode
- Visibilité intelligente des contrôles selon le mode
- Bouton "Afficher les Détails" pour vue complète
- Section d'aide intégrée

### 🧾 Système de Facturation Professionnel

- Génération de factures PDF de qualité professionnelle
- Configuration personnalisable via interface graphique
- Champs personnalisés: SIRET, TVA, Code APE, etc.
- Calculs automatiques HT/TTC avec TVA
- Numérotation automatique des factures
- Stockage dans le dossier `factures/`

### 🛒 Gestion des Achats

- Enregistrement des achats fournisseurs
- Historique complet avec recherche
- Mise à jour automatique du stock
- Calcul du coût total avec TVA
- Filtrage par article, fournisseur, date

### 💰 Gestion des Ventes

- Interface de vente intuitive
- Panier multi-articles
- Calcul automatique des totaux
- Génération automatique de facture
- Historique détaillé des ventes
- Recherche par client, téléphone, date

### 📦 Gestion du Stock

- Suivi en temps réel des quantités
- Alertes de stock faible
- Recherche et filtrage avancés
- Ajout/modification/suppression d'articles
- Catégorisation des articles

### 🔐 Sécurité

- Système d'authentification robuste
- Gestion des utilisateurs
- Journalisation des activités
- Mots de passe sécurisés
- Sessions utilisateur

## 🔧 Améliorations Techniques

### Base de Données
- SQLite pour la portabilité
- Schéma optimisé avec index
- Support de la TVA sur tous les articles
- Scripts de migration inclus
- Sauvegarde automatique

### Performance
- Chargement rapide des données
- Requêtes SQL optimisées
- Cache intelligent
- Interface réactive

### Interface Utilisateur
- Design Material moderne
- Navigation intuitive
- Feedback visuel immédiat
- Responsive design
- Icônes expressives

## 📦 Contenu du Package

### Fichiers Principaux
- `unimastock-1.0.0.jar` (44 MB) - Application complète
- `run-windows.bat` - Lanceur Windows
- `install-java.bat` - Installation Java
- `update-database.bat` - Mise à jour BDD
- `UnimaStock-Setup.iss` - Script Inno Setup

### Configuration
- `facture.properties` - Configuration des factures
- `database/stock.db` - Base de données SQLite
- Scripts SQL de migration

### Documentation
- `README.md` - Documentation générale
- `README-INSTALLATION.txt` - Guide d'installation
- `VERSION.txt` - Notes de version
- `LICENSE.txt` - Licence

## 🔄 Migration depuis Version Antérieure

### Étapes de Migration

1. **Sauvegarde**
   ```batch
   copy database\stock.db database\stock.db.backup
   copy facture.properties facture.properties.backup
   ```

2. **Mise à jour**
   ```batch
   update-database.bat
   ```

3. **Vérification**
   - Testez la connexion
   - Vérifiez les données
   - Testez les statistiques

### Compatibilité
- ✅ Compatible avec les données existantes
- ✅ Migration automatique du schéma
- ✅ Conservation des configurations
- ✅ Pas de perte de données

## 🐛 Corrections de Bugs

### Factures
- ✅ Correction des calculs HT/TTC
- ✅ Correction des chemins de fichiers
- ✅ Suppression des messages redondants
- ✅ Amélioration de la mise en page

### Historique
- ✅ Affichage correct des achats
- ✅ Chargement des données TVA
- ✅ Filtrage et recherche optimisés

### Base de Données
- ✅ Ajout de la colonne TVA
- ✅ Correction des contraintes
- ✅ Optimisation des index

## ⚙️ Configuration Requise

### Minimum
- Windows 10 (64-bit)
- Java 17
- 4 GB RAM
- 500 MB disque
- Résolution 1280x720

### Recommandé
- Windows 11 (64-bit)
- Java 17 ou supérieur
- 8 GB RAM
- 1 GB disque
- Résolution 1920x1080

## 📊 Statistiques du Projet

- **Lignes de code**: ~15,000
- **Fichiers Java**: 50+
- **Fichiers FXML**: 13
- **Tables BDD**: 7
- **Dépendances**: JavaFX, iText, SQLite, MaterialFX

## 🎯 Fonctionnalités Testées

- ✅ Authentification utilisateur
- ✅ Gestion des articles
- ✅ Enregistrement des achats
- ✅ Enregistrement des ventes
- ✅ Génération de factures PDF
- ✅ Statistiques mensuelles
- ✅ Statistiques annuelles
- ✅ Statistiques globales
- ✅ Navigation entre périodes
- ✅ Calculs financiers
- ✅ Mise à jour du stock
- ✅ Recherche et filtrage
- ✅ Configuration des factures

## 🚀 Prochaines Versions (Roadmap)

### v1.1.0 (Prévu)
- Export des statistiques en Excel
- Graphiques de tendances
- Rapports personnalisables
- Sauvegarde cloud

### v1.2.0 (Prévu)
- Mode multi-utilisateurs avancé
- Gestion des fournisseurs
- Gestion des clients
- Inventaire physique

### v2.0.0 (Futur)
- Application web
- API REST
- Application mobile
- Synchronisation multi-appareils

## 📝 Notes Importantes

1. **Première installation**: Utilisez admin/admin123 puis changez le mot de passe
2. **Sauvegarde**: Sauvegardez régulièrement `database/stock.db`
3. **Java**: Version 17 minimum requise
4. **Factures**: Configurez vos informations avant la première vente
5. **Statistiques**: Les données sont calculées en temps réel

## 🙏 Remerciements

Merci d'utiliser UnimaStock! Vos retours sont précieux pour améliorer l'application.

## 📞 Support

- **Email**: support@unimatic.com
- **Documentation**: Incluse dans le package
- **Mises à jour**: Consultez GUIDE_MISES_A_JOUR.md

---

**Checksum SHA256**: `8262bfb12bf35bc79b60a8969d2f9e1a67745175cc860b2629cc729e40e22572`

**Développé avec ❤️ par Unimatic**
