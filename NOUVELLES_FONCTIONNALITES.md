# 🎉 Nouvelles Fonctionnalités - UnimaStock v1.1

## ✨ Améliorations apportées

### 1. 🎨 Dialogues personnalisés (Résolution problème plein écran)

**Problème résolu** : Les dialogues `Alert` de JavaFX faisaient sortir du mode plein écran sur macOS.

**Solution** : Création de `DialogUtil` avec des dialogues personnalisés Material Design qui restent dans l'application.

#### Caractéristiques
- ✅ Restent dans l'application (pas de sortie du plein écran)
- ✅ Design Material moderne
- ✅ Animations fluides
- ✅ Icônes colorées selon le type
- ✅ Fermeture automatique pour les succès (3 secondes)

#### Types de dialogues
```java
DialogUtil.showSuccess("Titre", "Message");  // Vert avec ✓
DialogUtil.showError("Titre", "Message");    // Rouge avec ✗
DialogUtil.showWarning("Titre", "Message");  // Orange avec ⚠
DialogUtil.showInfo("Titre", "Message");     // Bleu avec ℹ
boolean ok = DialogUtil.showConfirmation("Titre", "Message?"); // Avec boutons
```

### 2. 📋 Module Historique des Ventes

**Nouveau menu** : "📋 Historique" ajouté dans le menu latéral

#### Fonctionnalités

##### Vue d'ensemble
- 📊 **Statistiques** : Total des ventes et montant total
- 🔍 **Recherche** : Par nom de client ou téléphone
- 📅 **Tri** : Ventes triées par date (plus récentes en premier)

##### Tableau des ventes
| Colonne | Description |
|---------|-------------|
| N° Facture | Numéro unique de la vente |
| Date | Date et heure de la vente |
| Client | Nom du client |
| Téléphone | Numéro de téléphone |
| Total | Montant total en € |
| Actions | Boutons Voir et PDF |

##### Actions disponibles
- **👁️ Voir** : Affiche les détails de la vente
- **📄 PDF** : Ouvre la facture PDF directement

##### Détails de la vente
Affiche automatiquement quand on sélectionne une vente :
- Informations client complètes
- Date et heure exacte
- Total de la vente
- **Tableau des articles vendus** :
  - Référence
  - Nom de l'article
  - Quantité
  - Prix unitaire
  - Total par ligne

### 3. 🔄 Améliorations VenteDAO

Ajout de méthodes pour l'historique :

```java
// Récupérer toutes les ventes
List<Vente> findAll()

// Récupérer une vente avec ses détails
Vente findById(int id)

// Rechercher des ventes
List<Vente> search(String keyword)

// Récupérer les lignes d'une vente
List<LigneVente> findLignesByVenteId(int venteId)
```

### 4. 📄 Ouverture automatique des PDF

- Clic sur le bouton "📄 PDF" ouvre directement la facture
- Utilise l'application PDF par défaut du système
- Gestion des erreurs si le fichier n'existe pas

## 🎯 Utilisation

### Consulter l'historique

1. Cliquer sur **"📋 Historique"** dans le menu
2. Voir toutes les ventes dans le tableau
3. Utiliser la recherche pour filtrer
4. Cliquer sur une vente pour voir les détails

### Voir une facture

1. Dans l'historique, cliquer sur **"📄 PDF"**
2. La facture s'ouvre automatiquement
3. Imprimer ou sauvegarder depuis le lecteur PDF

### Rechercher une vente

1. Taper le nom du client ou téléphone
2. Cliquer sur **"🔍 Rechercher"**
3. Les résultats s'affichent instantanément

## 📊 Statistiques affichées

- **Total ventes** : Nombre total de ventes enregistrées
- **Montant total** : Somme de toutes les ventes en €

## 🎨 Design

### Dialogues Material
- Fond blanc avec ombres portées
- Icônes grandes et colorées
- Boutons avec effets hover
- Coins arrondis (12px)

### Historique
- Tableau moderne avec hover
- Boutons d'action colorés
- Panneau de détails élégant
- Statistiques en haut

## 🔧 Fichiers modifiés/créés

### Nouveaux fichiers
- `src/main/java/com/unimatic/unimastock/util/DialogUtil.java`
- `src/main/java/com/unimatic/unimastock/controller/HistoriqueController.java`
- `src/main/resources/fxml/historique-view.fxml`

### Fichiers modifiés
- `src/main/java/com/unimatic/unimastock/controller/ArticlesController.java`
- `src/main/java/com/unimatic/unimastock/controller/VenteController.java`
- `src/main/java/com/unimatic/unimastock/controller/MainController.java`
- `src/main/java/com/unimatic/unimastock/dao/VenteDAO.java`
- `src/main/resources/fxml/main-view.fxml`

## 🚀 Prochaines améliorations possibles

### Court terme
- [ ] Export Excel de l'historique
- [ ] Filtres par date (aujourd'hui, cette semaine, ce mois)
- [ ] Graphiques des ventes
- [ ] Impression directe sans ouvrir le PDF

### Moyen terme
- [ ] Statistiques avancées (meilleurs clients, articles les plus vendus)
- [ ] Envoi de factures par email
- [ ] Annulation de ventes
- [ ] Notes sur les ventes

## 📝 Notes techniques

### Gestion des dates
- Format d'affichage : `dd/MM/yyyy HH:mm`
- Stockage SQLite : TEXT au format ISO
- Parsing automatique avec gestion d'erreurs

### Performance
- Chargement optimisé des ventes
- Détails chargés à la demande
- Pas de cache (données toujours à jour)

### Compatibilité
- ✅ macOS (testé)
- ✅ Windows (compatible)
- ✅ Mode plein écran (dialogues restent dans l'app)

---

**Version** : 1.1.0  
**Date** : 18 janvier 2026  
**Statut** : ✅ Opérationnel
