# CAHIER DES CHARGES — UnimaStock
## Application de Gestion de Stock et Facturation
### UNIMATICA — Version 1.0.0

---

## 1. PRÉSENTATION DU PROJET

### 1.1 Contexte

UNIMATICA est une entreprise commerciale basée au Maroc (Casablanca) qui a besoin d'un outil desktop pour gérer son stock, ses ventes, ses achats fournisseurs et sa facturation. L'application fonctionne hors-ligne et est déployable sur Windows.

### 1.2 Objectifs

- Centraliser la gestion du stock dans une seule application
- Automatiser la facturation client (génération PDF)
- Suivre les achats fournisseurs et les ventes
- Fournir des statistiques financières en temps réel
- Intégrer une couche IA pour anticiper les ruptures de stock
- Sécuriser l'accès par un système d'authentification multi-utilisateurs

---

## 2. SPÉCIFICATIONS TECHNIQUES

### 2.1 Stack technologique

| Composant | Technologie |
|-----------|-------------|
| Langage principal | Java 17 |
| Interface graphique | JavaFX 21 + FXML |
| Base de données | SQLite 3 (embarquée) |
| Génération PDF | iText 7 + Apache PDFBox |
| Composants UI | MaterialFX 11.17 |
| Couche IA | Python 3 + scikit-learn (LinearRegression) |
| Communication Java-Python | ProcessBuilder + JSON (Gson) |
| Build | Maven 3 |
| Déploiement | JAR + Inno Setup (installeur Windows) |

### 2.2 Architecture

```
┌─────────────────────────────────────────────────────┐
│                  Interface JavaFX                    │
│         (FXML + Controllers + CSS)                  │
├─────────────────────────────────────────────────────┤
│                  Couche Service                      │
│    (DAO, Utils, StatistiquesFinancieres, PDF...)    │
├──────────────────────┬──────────────────────────────┤
│   Base SQLite        │   Module IA Python            │
│   (stock.db)         │   (predict_stock.py)          │
│                      │   scikit-learn LinearRegression│
└──────────────────────┴──────────────────────────────┘
```

### 2.3 Structure de la base de données

| Table | Description |
|-------|-------------|
| `article` | Catalogue produits (référence, nom, catégorie, stock, prix, fournisseur, seuil_min) |
| `vente` | En-têtes des ventes (client, téléphone, adresse, date, total) |
| `ligne_vente` | Détail des lignes de vente (article, quantité, prix) |
| `achat` | Achats fournisseurs (article, fournisseur, quantité, prix, date) |
| `utilisateur` | Comptes utilisateurs (username, password, rôle) |
| `log_activite` | Journal d'audit (action, module, utilisateur, date) |
| `modele_facture` | Modèles de factures personnalisables (logo, couleurs, infos légales) |

### 2.4 Contraintes

- Application 100% hors-ligne (pas de serveur, pas d'internet requis)
- Base de données locale SQLite dans le dossier `database/`
- Factures PDF générées dans le dossier `factures/`
- Devise : MAD (Dirham marocain)
- Langue : Français
- Déploiement cible : Windows 10/11

---

## 3. MODULES FONCTIONNELS

---

### MODULE 1 — Authentification et Sécurité

**Connexion :**
- Écran de login avec username / mot de passe
- Authentification contre la table `utilisateur`
- Redirection vers l'application principale après connexion réussie

**Gestion des rôles :**
- Rôle `ADMIN` : accès complet (logs, éditeur factures, configuration)
- Rôle `USER` : accès aux ventes, achats, stock, statistiques
- Les boutons réservés aux admins sont masqués pour les utilisateurs normaux

**Comptes par défaut :**
- `admin` / `admin123` (ADMIN)
- `user1` / `user123` (USER)
- `user2` / `user123` (USER)

**Journal d'audit :**
- Enregistrement automatique de chaque action (connexion, vente, achat, modification...)
- Accessible uniquement aux admins via le menu "Logs"

**Règles métier :**
- Un utilisateur inactif ne peut pas se connecter
- Chaque action significative est tracée dans `log_activite`
- La session est maintenue via `SessionManager` (singleton)

---

### MODULE 2 — Gestion des Articles

**Liste des articles :**
- Tableau : Référence, Nom, Catégorie, Quantité, Prix vente, Prix achat, Fournisseur, Seuil min
- Recherche en temps réel (par référence, nom, catégorie)
- Indicateur visuel si stock ≤ seuil minimum

**CRUD :**
- Ajout avec validation (référence unique, champs obligatoires)
- Modification
- Suppression avec confirmation (impossible si lié à des ventes)

**Modèle Article :**

| Champ | Type | Contrainte |
|-------|------|------------|
| id | INTEGER | PK, AUTOINCREMENT |
| reference | TEXT | UNIQUE, NOT NULL |
| nom | TEXT | NOT NULL |
| categorie | TEXT | - |
| quantite | INTEGER | DEFAULT 0 |
| prix_vente | REAL | NOT NULL |
| prix_achat | REAL | DEFAULT 0 |
| fournisseur | TEXT | DEFAULT '' |
| seuil_min | INTEGER | DEFAULT 5 |

---

### MODULE 3 — Gestion des Ventes

**Nouvelle vente :**
- Saisie client : nom, téléphone, adresse
- Ajout de lignes : article, quantité, prix unitaire
- Calcul automatique du total
- Vérification du stock disponible avant validation
- Décrément automatique du stock à la validation

**Génération de facture PDF :**
- Génération automatique après chaque vente validée
- Numérotation automatique
- Informations entreprise depuis le modèle actif
- Sauvegarde dans `factures/` + impression directe possible

**Historique des ventes :**
- Liste avec filtres (date, client)
- Détail d'une vente (lignes, articles, prix)
- Réimpression d'une facture existante

**Règles métier :**
- Impossible de vendre une quantité supérieure au stock disponible
- Le prix de vente peut être modifié à la saisie (avec confirmation)

---

### MODULE 4 — Gestion des Achats

**Nouvel achat :**
- Sélection article, saisie fournisseur, quantité, prix d'achat
- Calcul automatique du total (quantité × prix)
- Validation → incrément automatique du stock

**Historique des achats :**
- Liste : référence, nom, fournisseur, quantité, prix, total, date
- Filtres par date et fournisseur

**Règles métier :**
- Quantité et prix d'achat doivent être > 0
- Le stock est mis à jour immédiatement après validation

---

### MODULE 5 — État du Stock

- Tableau de tous les articles avec stock actuel
- Mise en évidence des articles en rupture ou sous seuil minimum
- Filtres : tous / stock bas / rupture
- Indicateurs colorés : vert (normal), orange (attention), rouge (critique/rupture)

---

### MODULE 6 — Statistiques Financières

**Modes d'affichage :**
- Bilan total (toutes périodes)
- Vue mensuelle (navigation mois par mois)
- Vue annuelle (navigation année par année)

**Indicateurs :**
- Total des achats (MAD)
- Total des ventes (MAD)
- Gains / Pertes (MAD) — vert si positif, rouge si négatif
- Taux de marge (%)

**Formules :**
```
Gains = Total Ventes - Total Achats
Taux de marge = (Gains / Total Ventes) × 100
```

---

### MODULE 7 — Gestion Intelligente du Stock (IA)

**Architecture IA :**
```
Java → export CSV (ventes) + JSON (stocks) → Python predict_stock.py
     → scikit-learn LinearRegression → JSON résultats → Java affichage
```
Fallback automatique vers calculs Java si Python non installé.

**Onglet 1 — Prédictions de Ventes :**
- Moyenne ventes/jour et /mois par régression linéaire
- Jours avant rupture (coloré selon urgence)
- Tendance : HAUSSE / STABLE / BAISSE (basée sur la pente du modèle)

**Modèle IA :**
- `LinearRegression` scikit-learn si ≥ 3 points de données
- X = numéro du jour, y = quantité vendue
- Pente > 0.05 → HAUSSE, < -0.05 → BAISSE, sinon STABLE

**Onglet 2 — Alertes de Stock :**

| Niveau | Condition | Couleur |
|--------|-----------|---------|
| CRITIQUE 🔴 | Stock = 0 ou rupture ≤ 3 jours | #d32f2f |
| URGENT 🟠 | Stock ≤ seuil_min ou rupture ≤ 7 jours | #f57c00 |
| ATTENTION 🟡 | Stock ≤ seuil_min×1.5 ou rupture ≤ 14 jours | #fbc02d |
| NORMAL 🟢 | Aucune alerte | #388e3c |

**Onglet 3 — Recommandations de Réapprovisionnement :**

Calcul quantité recommandée :
```
base = total_ventes_30j × 1.2  (marge sécurité 20%)
si HAUSSE : base × 1.3  |  si BAISSE : base × 0.8
minimum = max(seuil_min × 2, 10)
qte_commander = max(base, minimum) - stock_actuel
```

Calcul coût estimé :
```
si prix_achat > 0 : coût = qte × prix_achat
sinon             : coût = qte × (prix_vente × 0.7)
```

Priorités : IMMÉDIATE / HAUTE / MOYENNE / BASSE
Filtrage par priorité + affichage coût total estimé

---

### MODULE 8 — Facturation

**Modèles de factures :**
- Plusieurs modèles, un seul actif à la fois
- Personnalisation : nom entreprise, adresse, téléphone, email, logo
- Informations légales : RC, IF, CNSS, Patente, TVA
- Couleurs, police, taille, pied de page, conditions de vente
- Options : QR code, logo, conditions

**Éditeur de modèles (Admin uniquement) :**
- Interface visuelle de modification
- Champs personnalisés (TEXT, NUMBER, DATE, BOOLEAN)

**Génération PDF :**
- iText 7 pour la génération, PDFBox pour l'impression
- Sauvegarde automatique dans `factures/`
- Numérotation séquentielle

---

### MODULE 9 — Administration

**Journal des activités (Admin uniquement) :**
- Tous les logs avec filtres (date, utilisateur, module, action)
- Colonnes : date/heure, utilisateur, action, module, détails

**Gestion des utilisateurs :**
- Comptes prédéfinis (admin, user1, user2)
- Rôles ADMIN / USER
- Champ `actif` pour désactiver sans supprimer

---

## 4. INTERFACE UTILISATEUR

### 4.1 Structure de navigation

```
Écran Login
    └── Application principale
            ├── 📦 Articles
            ├── 🛒 Nouvelle Vente
            ├── 📋 Historique Ventes
            ├── 🏪 Achats
            ├── 📜 Historique Achats
            ├── 📊 Stock
            ├── 💰 Statistiques
            ├── 🤖 Gestion Intelligente (IA)
            ├── 🖨️ Éditeur Factures (Admin)
            ├── ⚙️ Config Facture (Admin)
            └── 📝 Logs (Admin)
```

### 4.2 Charte graphique

- Style : Material Design (MaterialFX)
- Couleur principale : `#2196F3` (bleu)
- Police : Arial, 12pt
- Devise : MAD (Dirham marocain)
- Langue : Français

---

## 5. SÉCURITÉ

| Aspect | Implémentation |
|--------|----------------|
| Authentification | Username + mot de passe en base |
| Gestion des rôles | ADMIN / USER avec masquage des fonctions sensibles |
| Audit | Journal complet de toutes les actions |
| Données | Base SQLite locale, pas d'exposition réseau |
| Session | Singleton `SessionManager` en mémoire |

---

## 6. DÉPLOIEMENT

### 6.1 Packaging

- `mvn package` → JAR avec toutes les dépendances (maven-shade-plugin)
- Script Inno Setup (`UnimaStock-Setup.iss`) → installeur `.exe` Windows

### 6.2 Prérequis

- Java 17+ (JRE)
- Python 3 + scikit-learn (optionnel, pour le module IA)
  ```
  pip install numpy scikit-learn
  ```

### 6.3 Structure des dossiers

```
UnimaStock/
├── UnimaStock.jar
├── database/stock.db
├── factures/
└── src/main/python/predict_stock.py
```

---

## 7. TABLEAU DE BORD DES MODULES

| # | Module | Rôle requis | Statut |
|---|--------|-------------|--------|
| 1 | Authentification & Sécurité | Tous | ✅ Implémenté |
| 2 | Gestion des Articles | USER+ | ✅ Implémenté |
| 3 | Gestion des Ventes | USER+ | ✅ Implémenté |
| 4 | Gestion des Achats | USER+ | ✅ Implémenté |
| 5 | État du Stock | USER+ | ✅ Implémenté |
| 6 | Statistiques Financières | USER+ | ✅ Implémenté |
| 7 | Gestion Intelligente (IA) | USER+ | ✅ Implémenté |
| 8 | Facturation PDF | USER+ | ✅ Implémenté |
| 9 | Administration / Logs | ADMIN | ✅ Implémenté |

---

*UnimaStock v1.0.0 — UNIMATICA — Mars 2026*
