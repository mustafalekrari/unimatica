# 📊 Statistiques Financières - UnimaStock

## Vue d'ensemble

Le module de statistiques financières permet de calculer et d'afficher les indicateurs clés de performance de votre entreprise :

- **Total des Achats** : Montant total de tous les achats effectués
- **Total des Ventes** : Montant total de toutes les ventes réalisées  
- **Gains/Pertes** : Différence entre les ventes et les achats
- **Taux de Marge** : Pourcentage de marge bénéficiaire

## 🚀 Fonctionnalités Ajoutées

### 1. Classe `StatistiquesFinancieres`
**Fichier** : `src/main/java/com/unimatic/unimastock/util/StatistiquesFinancieres.java`

Méthodes principales :
```java
// Calcul du total des achats
public double getTotalAchats() throws SQLException

// Calcul du total des ventes  
public double getTotalVentes() throws SQLException

// Calcul des gains (ventes - achats)
public double getGains() throws SQLException

// Calcul du taux de marge en %
public double getTauxMarge() throws SQLException

// Récupération de toutes les statistiques
public StatistiquesResult getStatistiques() throws SQLException
```

### 2. Contrôleur `StatistiquesController`
**Fichier** : `src/main/java/com/unimatic/unimastock/controller/StatistiquesController.java`

- Interface utilisateur pour afficher les statistiques
- Actualisation automatique des données
- Affichage détaillé avec analyse

### 3. Interface FXML
**Fichier** : `src/main/resources/fxml/statistiques-view.fxml`

- Design Material avec cartes colorées
- Bouton d'actualisation
- Affichage des détails
- Zone d'informations explicatives

### 4. Styles CSS
**Ajouts dans** : `src/main/resources/css/style.css`

- Styles pour les cartes de statistiques
- Couleurs différenciées par type de donnée
- Effets hover et animations

## 📈 Calculs Effectués

### Formules Utilisées

1. **Total Achats** : `SUM(total) FROM achat`
2. **Total Ventes** : `SUM(total) FROM vente`  
3. **Gains** : `Total Ventes - Total Achats`
4. **Taux de Marge** : `(Gains ÷ Total Ventes) × 100`

### Interprétation des Résultats

| Taux de Marge | Interprétation |
|---------------|----------------|
| > 20% | 📈 Excellente marge bénéficiaire |
| 10-20% | 📊 Bonne marge bénéficiaire |
| 0-10% | 📉 Marge bénéficiaire faible |
| < 0% | ⚠️ Situation déficitaire |

## 🛠 Modifications de la Base de Données

### Table `achat` Ajoutée
```sql
CREATE TABLE IF NOT EXISTS achat (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_article INTEGER NOT NULL,
    fournisseur TEXT NOT NULL,
    quantite INTEGER NOT NULL,
    prix_achat REAL NOT NULL,
    total REAL NOT NULL,
    utilisateur TEXT NOT NULL,
    date_achat TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_article) REFERENCES article(id) ON DELETE RESTRICT
);
```

### Méthodes DAO Ajoutées

**VenteDAO** :
- `getTotalVentes()` : Calcule le montant total des ventes
- `getCountVentes()` : Compte le nombre de ventes

**AchatDAO** (existant) :
- `getTotalAchats()` : Calcule le montant total des achats
- `getCountAchats()` : Compte le nombre d'achats

## 🧪 Tests

### Test Simple
**Fichier** : `src/main/java/com/unimatic/unimastock/test/TestCalculsSimples.java`

Exécution :
```bash
mvn compile exec:java -Dexec.mainClass="com.unimatic.unimastock.test.TestCalculsSimples"
```

### Exemple de Résultats
```
📊 EXEMPLE DE CALCULS:
🛒 Total des Achats:  15,000.00 MAD
💰 Total des Ventes:  22,500.00 MAD
📈 Gains/Pertes:      7,500.00 MAD
📊 Taux de Marge:     33.33%

🔍 ANALYSE:
✅ Situation bénéficiaire - L'entreprise réalise des profits
📈 Excellente marge bénéficiaire (> 20%)
```

## 🎯 Utilisation

### 1. Intégration dans l'Application Principale

Pour ajouter les statistiques à votre menu principal, ajoutez un bouton dans votre interface :

```java
// Dans votre contrôleur principal
@FXML
private void ouvrirStatistiques() {
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/statistiques-view.fxml"));
        Parent root = loader.load();
        
        Stage stage = new Stage();
        stage.setTitle("Statistiques Financières - UnimaStock");
        stage.setScene(new Scene(root));
        stage.show();
        
    } catch (IOException e) {
        DialogUtil.showError("Erreur", "Impossible d'ouvrir les statistiques");
    }
}
```

### 2. Utilisation Programmatique

```java
// Créer une instance
StatistiquesFinancieres stats = new StatistiquesFinancieres();

// Récupérer les statistiques
StatistiquesResult result = stats.getStatistiques();

// Utiliser les données
double achats = result.getTotalAchats();
double ventes = result.getTotalVentes();
double gains = result.getGains();
double marge = result.getTauxMarge();
```

## 🔄 Mise à Jour Automatique

Les statistiques sont automatiquement mises à jour lors de :
- Chaque nouvel achat enregistré
- Chaque nouvelle vente effectuée
- Clic sur le bouton "Actualiser"

## 💡 Conseils d'Utilisation

1. **Surveillance Régulière** : Consultez les statistiques quotidiennement
2. **Analyse des Tendances** : Comparez les périodes pour identifier les évolutions
3. **Optimisation des Prix** : Utilisez le taux de marge pour ajuster vos prix
4. **Contrôle des Coûts** : Surveillez l'évolution du ratio achats/ventes

## 🚨 Points d'Attention

- Les calculs incluent toutes les données historiques
- Assurez-vous que les prix d'achat et de vente sont correctement saisis
- Les statistiques reflètent la situation globale, pas par période
- Pour des analyses temporelles, des développements supplémentaires seraient nécessaires

## 📋 Prochaines Améliorations Possibles

1. **Statistiques par Période** : Filtrage par dates
2. **Graphiques** : Visualisation des tendances
3. **Statistiques par Catégorie** : Analyse par type de produit
4. **Export** : Génération de rapports PDF
5. **Alertes** : Notifications en cas de marge faible

---

**Développé pour UnimaStock v1.0.0**  
*Système de gestion de stock pneumatique - Unimatic*