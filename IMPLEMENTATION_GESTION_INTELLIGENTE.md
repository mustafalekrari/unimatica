# 📦 Implémentation de la Gestion Intelligente du Stock

## 🎯 Objectif

Ajouter un système de gestion de stock intelligent à UnimaStock avec :
1. **Prédiction des ventes** basée sur l'historique
2. **Alertes de rupture de stock** avec niveaux de priorité
3. **Recommandations automatiques de réapprovisionnement**

## 📁 Fichiers créés

### 1. Classes utilitaires (Backend)

#### `src/main/java/com/unimatic/unimastock/util/PredictionVentes.java`
**Responsabilité :** Calcul des prédictions de ventes

**Fonctionnalités :**
- Analyse de l'historique des ventes par article
- Calcul des moyennes (jour, semaine, mois)
- Estimation des jours avant rupture
- Détection des tendances (HAUSSE, BAISSE, STABLE)
- Calcul de la quantité recommandée

**Méthodes principales :**
```java
public static ResultatPrediction calculerPrediction(Article article)
public static List<ResultatPrediction> calculerToutesPredictions()
private static String calculerTendance(int idArticle, Connection conn)
```

**Classe interne :**
```java
public static class ResultatPrediction {
    private int idArticle;
    private String reference;
    private String nom;
    private double moyenneVentesJour;
    private double moyenneVentesSemaine;
    private double moyenneVentesMois;
    private int quantiteActuelle;
    private int joursAvantRupture;
    private int quantiteRecommandee;
    private String tendance;
}
```

#### `src/main/java/com/unimatic/unimastock/util/AlerteStock.java`
**Responsabilité :** Génération des alertes de stock

**Fonctionnalités :**
- Analyse du niveau de stock par article
- Classification par niveau d'alerte (CRITIQUE, URGENT, ATTENTION, NORMAL)
- Génération de messages d'alerte contextuels
- Statistiques des alertes

**Méthodes principales :**
```java
public static List<Alerte> genererAlertes()
public static Alerte analyserArticle(Article article)
public static AlerteStats getStatistiques()
```

**Énumérations :**
```java
public enum NiveauAlerte {
    CRITIQUE("🔴 CRITIQUE", "#d32f2f"),
    URGENT("🟠 URGENT", "#f57c00"),
    ATTENTION("🟡 ATTENTION", "#fbc02d"),
    NORMAL("🟢 NORMAL", "#388e3c")
}
```

**Classes internes :**
```java
public static class Alerte { ... }
public static class AlerteStats { ... }
```

#### `src/main/java/com/unimatic/unimastock/util/RecommandationReapprovisionnement.java`
**Responsabilité :** Calcul des recommandations de réapprovisionnement

**Fonctionnalités :**
- Calcul de la quantité optimale à commander
- Ajustement selon les tendances
- Détermination de la priorité
- Estimation du coût
- Génération de justifications détaillées

**Méthodes principales :**
```java
public static List<Recommandation> genererRecommandations()
public static Recommandation analyserReapprovisionnement(Article article)
private static int calculerQuantiteOptimale(Article article, ResultatPrediction prediction)
private static Priorite determinerPriorite(int quantiteActuelle, int seuilMin, int joursRestants)
private static String genererJustification(Article article, ResultatPrediction prediction, int qteRecommandee)
public static double calculerCoutTotal(List<Recommandation> recommandations)
public static List<Recommandation> filtrerParPriorite(List<Recommandation> recommandations, Priorite priorite)
```

**Énumérations :**
```java
public enum Priorite {
    IMMEDIATE("🔴 IMMÉDIATE", 1),
    HAUTE("🟠 HAUTE", 2),
    MOYENNE("🟡 MOYENNE", 3),
    BASSE("🟢 BASSE", 4)
}
```

### 2. Contrôleur (Frontend)

#### `src/main/java/com/unimatic/unimastock/controller/GestionInteligenteController.java`
**Responsabilité :** Gestion de l'interface utilisateur

**Fonctionnalités :**
- Affichage des prédictions dans un tableau
- Affichage des alertes avec statistiques
- Affichage des recommandations avec filtrage
- Formatage conditionnel des cellules
- Tooltips avec justifications
- Dialogues de détails

**Méthodes principales :**
```java
public void initialize(URL location, ResourceBundle resources)
private void configurerTablePredictions()
private void configurerTableAlertes()
private void configurerTableRecommandations()
@FXML private void chargerDonnees()
private void filtrerRecommandations()
@FXML private void afficherDetailsPrediction()
@FXML private void afficherDetailsRecommandation()
```

### 3. Interface FXML

#### `src/main/resources/fxml/gestion-intelligente-view.fxml`
**Responsabilité :** Définition de l'interface graphique

**Structure :**
- VBox principal avec padding
- En-tête avec titre et bouton actualiser
- TabPane avec 3 onglets :
  1. **Prédictions de Ventes** : TableView avec 7 colonnes
  2. **Alertes de Stock** : Statistiques + TableView avec 6 colonnes
  3. **Recommandations** : Filtres + Statistiques + TableView avec 7 colonnes

**Composants clés :**
- TableView pour chaque onglet
- Labels pour les statistiques
- ComboBox pour le filtrage
- Boutons d'action

### 4. Styles CSS

#### `src/main/resources/css/style.css` (ajouts)
**Responsabilité :** Styles visuels du module

**Styles ajoutés :**
- `.main-container` : Conteneur principal
- `.tab-content` : Contenu des onglets
- `.section-subtitle` : Sous-titres
- `.stats-container` : Conteneur de statistiques
- `.stat-card` : Cartes de statistiques avec hover
- `.stat-label-small`, `.stat-value-small` : Labels et valeurs
- `.hint-text` : Texte d'aide
- `.table-cell-*` : Styles conditionnels pour les cellules
- `.tendance-*` : Styles pour les tendances
- `.tooltip` : Tooltips améliorés
- `.combo-box` : Styles pour les ComboBox
- `.tab-pane`, `.tab` : Styles pour les onglets

### 5. Documentation

#### `GUIDE_GESTION_INTELLIGENTE.md`
**Contenu :**
- Vue d'ensemble du module
- Description détaillée des 3 fonctionnalités
- Guide d'utilisation
- Exemples concrets
- Conseils d'optimisation
- Dépannage

#### `IMPLEMENTATION_GESTION_INTELLIGENTE.md` (ce fichier)
**Contenu :**
- Architecture technique
- Fichiers créés
- Algorithmes utilisés
- Instructions d'intégration

## 🔧 Algorithmes implémentés

### 1. Prédiction des ventes

```
POUR chaque article:
    1. Récupérer l'historique des ventes (ligne_vente + vente)
    2. Calculer le total vendu et la période d'historique
    3. Calculer moyenne_jour = total_vendu / jours_historique
    4. Calculer moyenne_semaine = moyenne_jour × 7
    5. Calculer moyenne_mois = moyenne_jour × 30
    6. Calculer jours_avant_rupture = stock_actuel / moyenne_jour
    7. Calculer tendance (30 derniers jours vs 30 précédents):
       - SI variation > +10% ALORS "HAUSSE"
       - SI variation < -10% ALORS "BAISSE"
       - SINON "STABLE"
    8. Calculer quantité_recommandée = moyenne_mois × 1.2
```

### 2. Génération des alertes

```
POUR chaque article:
    1. Récupérer prédiction (jours_avant_rupture)
    2. Déterminer niveau:
       - SI stock = 0 OU stock ≤ seuil/2 OU jours ≤ 3 ALORS CRITIQUE
       - SINON SI stock ≤ seuil OU jours ≤ 7 ALORS URGENT
       - SINON SI stock ≤ seuil×1.5 OU jours ≤ 14 ALORS ATTENTION
       - SINON NORMAL
    3. Générer message contextuel
    4. SI niveau ≠ NORMAL ALORS ajouter à la liste
```

### 3. Recommandations de réapprovisionnement

```
POUR chaque article avec stock ≤ seuil OU jours ≤ 14:
    1. Calculer quantité_base = moyenne_mois × 1.2
    2. Ajuster selon tendance:
       - SI HAUSSE ALORS quantité_base × 1.3
       - SI BAISSE ALORS quantité_base × 0.8
    3. Appliquer minimum = MAX(seuil × 2, 10)
    4. Calculer quantité_finale = MAX(quantité_ajustée, minimum) - stock_actuel
    5. Déterminer priorité:
       - SI stock = 0 OU jours ≤ 3 ALORS IMMEDIATE
       - SINON SI stock ≤ seuil/2 OU jours ≤ 7 ALORS HAUTE
       - SINON SI stock ≤ seuil OU jours ≤ 14 ALORS MOYENNE
       - SINON BASSE
    6. Calculer coût = quantité_finale × prix_achat
    7. Générer justification détaillée
```

## 🔗 Intégration dans UnimaStock

### Étape 1 : Ajouter le menu

Dans `MainController.java` ou le fichier gérant le menu principal :

```java
@FXML
private void ouvrirGestionIntelligente() {
    try {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/fxml/gestion-intelligente-view.fxml")
        );
        Parent root = loader.load();
        contentArea.getChildren().setAll(root);
    } catch (IOException e) {
        e.printStackTrace();
        DialogUtil.showError("Erreur", "Impossible de charger le module: " + e.getMessage());
    }
}
```

Dans le fichier FXML du menu principal, ajouter :

```xml
<Button text="📊 Gestion Intelligente" 
        onAction="#ouvrirGestionIntelligente" 
        styleClass="menu-button"/>
```

### Étape 2 : Vérifier les dépendances

Assurez-vous que les classes suivantes existent et sont accessibles :
- `Article` (model)
- `DatabaseConnection` (util)
- `DialogUtil` (util)
- `CurrencyUtil` (util)
- `VenteDAO` (dao)

### Étape 3 : Tester le module

1. Compiler le projet : `mvn clean compile`
2. Lancer l'application
3. Se connecter
4. Cliquer sur "📊 Gestion Intelligente"
5. Vérifier chaque onglet :
   - Prédictions : Affichage des données
   - Alertes : Compteurs et liste
   - Recommandations : Filtrage et détails

## 📊 Requêtes SQL utilisées

### Historique des ventes par article
```sql
SELECT 
    COALESCE(SUM(lv.quantite), 0) as total_vendu,
    COUNT(DISTINCT v.id) as nb_ventes,
    MIN(v.date_vente) as premiere_vente,
    MAX(v.date_vente) as derniere_vente
FROM ligne_vente lv
JOIN vente v ON lv.id_vente = v.id
WHERE lv.id_article = ?
```

### Calcul de la tendance
```sql
SELECT 
    SUM(CASE WHEN date(v.date_vente) >= date('now', '-30 days') 
        THEN lv.quantite ELSE 0 END) as recent,
    SUM(CASE WHEN date(v.date_vente) >= date('now', '-60 days') 
        AND date(v.date_vente) < date('now', '-30 days') 
        THEN lv.quantite ELSE 0 END) as precedent
FROM ligne_vente lv
JOIN vente v ON lv.id_vente = v.id
WHERE lv.id_article = ?
```

### Liste des articles
```sql
SELECT * FROM article ORDER BY reference
```

## 🎨 Formatage conditionnel

### Jours avant rupture
- **Rouge** (≤ 3 jours) : `-fx-text-fill: #d32f2f; -fx-font-weight: bold;`
- **Orange** (≤ 7 jours) : `-fx-text-fill: #f57c00; -fx-font-weight: bold;`
- **Jaune** (≤ 14 jours) : `-fx-text-fill: #fbc02d;`
- **Vert** (> 14 jours) : `-fx-text-fill: #388e3c;`

### Tendances
- **HAUSSE** : 📈 Vert `#2e7d32`
- **BAISSE** : 📉 Rouge `#d32f2f`
- **STABLE** : ➡️ Gris `#757575`

### Niveaux d'alerte
- **CRITIQUE** : 🔴 `#d32f2f`
- **URGENT** : 🟠 `#f57c00`
- **ATTENTION** : 🟡 `#fbc02d`
- **NORMAL** : 🟢 `#388e3c`

## 🔍 Points d'attention

### Performance
- Les calculs sont effectués à la demande (bouton Actualiser)
- Optimisation possible : cache des résultats avec invalidation
- Pour de grandes bases de données, envisager l'indexation des tables

### Précision des prédictions
- Nécessite au moins 30 jours d'historique pour être fiable
- Idéalement 60+ jours pour la détection de tendances
- Les articles sans historique affichent ∞ jours

### Gestion des cas limites
- Articles sans ventes : jours_avant_rupture = 999
- Articles sans prix d'achat : coût estimé = 0
- Articles sans fournisseur : "Non spécifié"

## 🚀 Améliorations futures possibles

### Court terme
1. Export des recommandations en PDF/Excel
2. Envoi d'emails automatiques pour alertes critiques
3. Historique des prédictions pour analyse de précision

### Moyen terme
1. Machine Learning pour prédictions plus avancées
2. Détection de saisonnalité
3. Prédiction par catégorie d'articles
4. Intégration avec les fournisseurs (API)

### Long terme
1. Optimisation multi-critères (coût, délai, qualité)
2. Prédiction de la demande par client
3. Analyse ABC des articles
4. Tableau de bord temps réel avec graphiques

## 📝 Notes de développement

### Technologies utilisées
- **JavaFX** : Interface graphique
- **SQLite** : Base de données
- **JDBC** : Accès aux données
- **CSS** : Styles visuels

### Patterns de conception
- **DAO** : Accès aux données
- **MVC** : Séparation des responsabilités
- **Factory** : Création des alertes et recommandations
- **Strategy** : Calcul des quantités selon la tendance

### Conventions de code
- Noms de classes en PascalCase
- Noms de méthodes en camelCase
- Constantes en UPPER_SNAKE_CASE
- Commentaires JavaDoc pour les méthodes publiques

## ✅ Checklist d'intégration

- [x] Classes utilitaires créées
- [x] Contrôleur implémenté
- [x] Interface FXML définie
- [x] Styles CSS ajoutés
- [x] Documentation rédigée
- [ ] Menu principal mis à jour
- [ ] Tests unitaires (optionnel)
- [ ] Tests d'intégration
- [ ] Validation utilisateur

## 📞 Support technique

Pour toute question sur l'implémentation :
1. Consulter ce document
2. Vérifier le guide utilisateur
3. Examiner les commentaires dans le code
4. Tester avec des données de démonstration

---

**Version :** 1.0.0  
**Date :** Mars 2026  
**Développeur :** Kiro AI Assistant  
**Projet :** UnimaStock - Unimatic
