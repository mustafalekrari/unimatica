# 🔧 Intégration des Statistiques dans le Menu Principal

## Modifications Nécessaires

### 1. Contrôleur Principal (✅ Déjà fait)

La méthode `showStatistiques()` a été ajoutée dans `MainController.java` :

```java
@FXML
private void showStatistiques() {
    loadView("/fxml/statistiques-view.fxml");
    statusLabel.setText("Statistiques financières");
}
```

### 2. Interface FXML Principale

Ajoutez ce bouton dans votre fichier FXML principal (probablement `main-view.fxml`) :

```xml
<!-- Bouton Statistiques dans le menu latéral -->
<Button text="📊 Statistiques" 
        onAction="#showStatistiques" 
        styleClass="menu-button"
        maxWidth="Infinity" />
```

**Position recommandée** : Entre le bouton "Stock" et "Logs" dans le menu latéral.

### 3. Exemple Complet de Menu Latéral

```xml
<VBox styleClass="sidebar" spacing="5">
    <!-- Autres boutons du menu -->
    <Button text="📦 Articles" onAction="#showArticles" styleClass="menu-button" maxWidth="Infinity" />
    <Button text="💰 Nouvelle Vente" onAction="#showVente" styleClass="menu-button" maxWidth="Infinity" />
    <Button text="📋 Historique Ventes" onAction="#showHistorique" styleClass="menu-button" maxWidth="Infinity" />
    <Button text="🛒 Historique Achats" onAction="#showHistoriqueAchat" styleClass="menu-button" maxWidth="Infinity" />
    <Button text="📊 Stock" onAction="#showStock" styleClass="menu-button" maxWidth="Infinity" />
    
    <!-- NOUVEAU : Bouton Statistiques -->
    <Button text="📊 Statistiques" onAction="#showStatistiques" styleClass="menu-button" maxWidth="Infinity" />
    
    <!-- Bouton Admin (si applicable) -->
    <Button fx:id="btnLogs" text="📜 Logs" onAction="#showLogs" styleClass="menu-button" maxWidth="Infinity" />
</VBox>
```

## 🎨 Styles CSS (✅ Déjà ajoutés)

Les styles pour les statistiques ont été ajoutés dans `style.css` :
- `.stat-card` : Cartes des statistiques
- `.stat-value-*` : Couleurs différenciées par type
- `.info-box` : Zone d'informations

## 🚀 Test de l'Intégration

### 1. Compilation
```bash
mvn compile
```

### 2. Exécution
```bash
mvn javafx:run
```

### 3. Navigation
1. Connectez-vous à l'application
2. Cliquez sur "📊 Statistiques" dans le menu
3. Vérifiez l'affichage des données
4. Testez le bouton "Actualiser"

## 📱 Aperçu de l'Interface

```
┌─────────────────────────────────────────────────────────────┐
│ 📊 Statistiques Financières                    🔄 Actualiser │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────────┐    ┌─────────────────┐                │
│  │ 🛒 Total Achats │    │ 💰 Total Ventes │                │
│  │   15,000.00 MAD │    │   22,500.00 MAD │                │
│  └─────────────────┘    └─────────────────┘                │
│                                                             │
│  ┌─────────────────┐    ┌─────────────────┐                │
│  │ 📈 Gains/Pertes │    │ 📊 Taux de Marge│                │
│  │    7,500.00 MAD │    │         33.33 % │                │
│  └─────────────────┘    └─────────────────┘                │
│                                                             │
│              📋 Afficher les Détails                        │
│                                                             │
│  ┌─────────────────────────────────────────────────────────┐│
│  │ ℹ️ Informations                                         ││
│  │ • Les gains représentent la différence entre...        ││
│  │ • Le taux de marge est calculé comme...                ││
│  └─────────────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────────────┘
```

## 🔄 Mise à Jour Automatique

Les statistiques se mettent à jour automatiquement :
- ✅ Lors de chaque nouvelle vente
- ✅ Lors de chaque nouvel achat  
- ✅ En cliquant sur "Actualiser"

## 🎯 Points de Contrôle

### ✅ Vérifications Techniques
- [ ] Le bouton "Statistiques" apparaît dans le menu
- [ ] Le clic charge correctement la vue
- [ ] Les données s'affichent (même si zéro)
- [ ] Le bouton "Actualiser" fonctionne
- [ ] Les couleurs s'appliquent correctement

### ✅ Vérifications Fonctionnelles  
- [ ] Les totaux correspondent aux données réelles
- [ ] Le calcul des gains est correct
- [ ] Le taux de marge est cohérent
- [ ] L'affichage des détails fonctionne

## 🐛 Dépannage

### Problème : Bouton non visible
**Solution** : Vérifiez que le bouton est ajouté dans le bon fichier FXML

### Problème : Erreur au clic
**Solution** : Vérifiez que la méthode `showStatistiques()` existe dans le contrôleur

### Problème : Vue vide
**Solution** : Vérifiez que le fichier `statistiques-view.fxml` est dans `src/main/resources/fxml/`

### Problème : Données incorrectes
**Solution** : Vérifiez que la table `achat` existe dans la base de données

## 📋 Checklist d'Intégration

- [x] ✅ Classe `StatistiquesFinancieres` créée
- [x] ✅ Contrôleur `StatistiquesController` créé  
- [x] ✅ Interface FXML `statistiques-view.fxml` créée
- [x] ✅ Styles CSS ajoutés
- [x] ✅ Méthode `showStatistiques()` ajoutée au MainController
- [x] ✅ Table `achat` ajoutée au schéma
- [x] ✅ Méthodes DAO mises à jour
- [ ] ⏳ Bouton ajouté au menu principal (FXML)
- [ ] ⏳ Test complet de l'intégration

---

**Note** : Une fois le bouton ajouté au menu principal, les statistiques financières seront pleinement intégrées à UnimaStock !