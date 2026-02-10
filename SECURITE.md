# 🔒 Système de Sécurité - UnimaStock

## Vue d'ensemble

Le système de sécurité a été implémenté avec les fonctionnalités suivantes :

### ✅ Authentification

- **Écran de connexion** au démarrage de l'application
- **3 profils pré-configurés** (pas d'inscription)
- Validation des identifiants
- Session utilisateur gérée par `SessionManager`

### 👥 Profils Utilisateurs

| Username | Mot de passe | Rôle | Accès |
|----------|--------------|------|-------|
| `admin` | `admin123` | ADMIN | Accès complet + Logs |
| `user1` | `user123` | USER | Accès normal |
| `user2` | `user123` | USER | Accès normal |

### 🔐 Contrôle d'accès

**Utilisateurs normaux (USER) :**
- ✅ Gestion des articles (ajout, modification, suppression)
- ✅ Création de ventes
- ✅ Consultation de l'historique des ventes
- ✅ Consultation du stock
- ❌ Accès aux logs d'activité

**Administrateur (ADMIN) :**
- ✅ Tous les accès des utilisateurs normaux
- ✅ **Accès aux logs d'activité** (menu "📊 Logs Admin")
- ✅ Visualisation de toutes les actions effectuées

### 📊 Logs d'Activité (Admin uniquement)

Le système enregistre automatiquement :

**Actions sur les articles :**
- Ajout d'article
- Modification d'article
- Suppression d'article

**Actions sur les ventes :**
- Création de vente (avec client et montant)

**Actions système :**
- Connexion utilisateur
- Déconnexion utilisateur

**Informations enregistrées :**
- Date et heure de l'action
- Utilisateur qui a effectué l'action
- Type d'action (AJOUT, MODIFICATION, SUPPRESSION, VENTE, CONNEXION, DECONNEXION)
- Module concerné (ARTICLES, VENTES, STOCK, SYSTEME)
- Détails de l'action

### 🎨 Interface

**Écran de connexion :**
- Design moderne avec dégradé violet
- Formulaire centré avec logo
- Affichage des comptes disponibles
- Messages d'erreur clairs

**Menu principal :**
- Affichage de l'utilisateur connecté (nom + rôle)
- Bouton "📊 Logs Admin" visible uniquement pour l'admin
- Bouton "🚪 Déconnexion" pour tous les utilisateurs

**Écran des logs (Admin) :**
- Table avec toutes les activités
- Filtres par utilisateur, module, action
- Statistiques (nombre total de logs)
- Actualisation en temps réel

## 🗄️ Base de données

### Table `utilisateur`

```sql
CREATE TABLE utilisateur (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    nom_complet TEXT NOT NULL,
    role TEXT NOT NULL CHECK(role IN ('ADMIN', 'USER')),
    actif INTEGER DEFAULT 1
);
```

### Table `log_activite`

```sql
CREATE TABLE log_activite (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    date_action TEXT DEFAULT (datetime('now')),
    utilisateur TEXT NOT NULL,
    action TEXT NOT NULL,
    module TEXT NOT NULL,
    details TEXT,
    reference_id INTEGER
);
```

## 📁 Fichiers créés/modifiés

### Nouveaux fichiers :

**Modèles :**
- `src/main/java/com/unimatic/unimastock/model/Utilisateur.java`
- `src/main/java/com/unimatic/unimastock/model/LogActivite.java`

**DAO :**
- `src/main/java/com/unimatic/unimastock/dao/UtilisateurDAO.java`
- `src/main/java/com/unimatic/unimastock/dao/LogActiviteDAO.java`

**Utilitaires :**
- `src/main/java/com/unimatic/unimastock/util/SessionManager.java`

**Contrôleurs :**
- `src/main/java/com/unimatic/unimastock/controller/LoginController.java`
- `src/main/java/com/unimatic/unimastock/controller/LogsController.java`

**Vues :**
- `src/main/resources/fxml/login-view.fxml`
- `src/main/resources/fxml/logs-view.fxml`

### Fichiers modifiés :

- `database/schema.sql` - Ajout des tables utilisateur et log_activite
- `src/main/java/com/unimatic/unimastock/MainApp.java` - Démarrage sur l'écran de login
- `src/main/java/com/unimatic/unimastock/controller/MainController.java` - Gestion session et logs
- `src/main/resources/fxml/main-view.fxml` - Ajout bouton logs et déconnexion
- `src/main/java/com/unimatic/unimastock/controller/ArticlesController.java` - Logging des actions
- `src/main/java/com/unimatic/unimastock/controller/VenteController.java` - Logging des ventes
- `src/main/resources/css/style.css` - Styles pour login et sécurité

## 🚀 Utilisation

### Première connexion

1. Lancer l'application : `mvn javafx:run`
2. L'écran de connexion s'affiche
3. Utiliser un des 3 comptes disponibles
4. Cliquer sur "Se connecter"

### Navigation

- L'utilisateur connecté est affiché dans le menu latéral
- Les utilisateurs normaux voient 4 menus : Articles, Vente, Historique, Stock
- L'admin voit un 5ème menu : "📊 Logs Admin"

### Consultation des logs (Admin)

1. Se connecter avec le compte `admin`
2. Cliquer sur "📊 Logs Admin"
3. Consulter toutes les activités
4. Utiliser les filtres pour rechercher des actions spécifiques

### Déconnexion

1. Cliquer sur "🚪 Déconnexion" dans le menu
2. Retour automatique à l'écran de connexion

## 🔐 Sécurité

### Points forts :
- ✅ Authentification obligatoire
- ✅ Gestion de session
- ✅ Contrôle d'accès par rôle
- ✅ Traçabilité complète des actions
- ✅ Logs immuables (pas de suppression)

### Améliorations futures possibles :
- 🔄 Hachage des mots de passe (bcrypt)
- 🔄 Gestion des tentatives de connexion échouées
- 🔄 Expiration de session après inactivité
- 🔄 Changement de mot de passe
- 🔄 Gestion des permissions plus fine
- 🔄 Export des logs en CSV/PDF

## 📝 Notes

- Les mots de passe sont actuellement en clair dans la base de données (pour simplicité)
- En production, il faudrait utiliser un algorithme de hachage (bcrypt, argon2)
- Les 3 comptes sont créés automatiquement au premier lancement
- Les logs sont limités à 1000 entrées pour les performances

## 🎯 Prochaine étape

Maintenant que la sécurité est en place, nous pouvons passer au **design et logo** :
- Logo UNIMATICA personnalisé
- Amélioration de l'interface
- Splash screen au démarrage
- Icônes et animations
