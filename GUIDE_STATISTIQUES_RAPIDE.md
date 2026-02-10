# 🚀 Guide de Démarrage Rapide - Statistiques Financières

## ✅ Fonctionnalités Ajoutées

### 1. **📈 Statistiques Financières**
- **Accès** : Menu principal → "📈 Statistiques"
- **Calculs automatiques** :
  - Total des achats
  - Total des ventes
  - Gains/Pertes (ventes - achats)
  - Taux de marge en %

### 2. **🛒 Gestion des Achats**
- **Accès** : Menu principal → "🛒 Nouvel Achat"
- **Fonctionnalités** :
  - Enregistrement des achats
  - Mise à jour automatique du stock
  - Historique des achats

### 3. **📊 Interface Améliorée**
- Nouveau design avec cartes colorées
- Boutons d'actualisation
- Affichage des détails
- Styles Material Design

## 🎯 Utilisation Immédiate

### Étape 1 : Mise à Jour de la Base de Données
```sql
-- Exécuter ce script dans votre base SQLite
-- Fichier: database/update_schema.sql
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

### Étape 2 : Lancer l'Application
```bash
mvn javafx:run
```

### Étape 3 : Tester les Fonctionnalités

1. **Ajouter un Achat** :
   - Cliquez sur "🛒 Nouvel Achat"
   - Sélectionnez un article
   - Saisissez fournisseur, quantité, prix
   - Cliquez "Ajouter Achat"

2. **Voir les Statistiques** :
   - Cliquez sur "📈 Statistiques"
   - Consultez les totaux et gains
   - Cliquez "Actualiser" pour mettre à jour

## 📋 Menu Principal Mis à Jour

```
📦 Articles              ← Gestion des articles
🛒 Nouvelle Vente        ← Enregistrer une vente
📋 Historique            ← Historique des ventes
💰 Historique Achats     ← Historique des achats
🛒 Nouvel Achat         ← 🆕 NOUVEAU : Ajouter un achat
📊 État du Stock         ← Consulter le stock
📈 Statistiques         ← 🆕 NOUVEAU : Voir les gains
📊 Logs Admin           ← Logs (admin seulement)
```

## 💡 Exemple de Résultats

### Statistiques Affichées
```
🛒 Total des Achats:  10,350.00 MAD
💰 Total des Ventes:  15,750.00 MAD
📈 Gains/Pertes:       5,400.00 MAD
📊 Taux de Marge:      34.29%

🔍 ANALYSE: ✅ Excellente marge bénéficiaire (> 20%)
```

### Workflow Typique
1. **Réception de marchandises** → "🛒 Nouvel Achat"
2. **Vente aux clients** → "🛒 Nouvelle Vente"  
3. **Suivi des performances** → "📈 Statistiques"
4. **Analyse des tendances** → Comparer les périodes

## 🔧 Personnalisation

### Modifier les Seuils d'Analyse
Dans `StatistiquesController.java` :
```java
if (tauxMarge > 20) {
    // Excellente marge (modifiable)
} else if (tauxMarge > 10) {
    // Bonne marge (modifiable)
}
```

### Ajouter des Filtres par Date
Possibilité d'extension pour :
- Statistiques mensuelles
- Comparaisons annuelles
- Graphiques de tendances

## ⚡ Tests Rapides

### Test 1 : Ajouter un Achat
```
Article: PN-001 (Vérin pneumatique 50mm)
Fournisseur: Test Fournisseur
Quantité: 10
Prix d'achat: 25.00 MAD
→ Total calculé: 250.00 MAD
```

### Test 2 : Vérifier les Statistiques
```
Avant achat: Total achats = X MAD
Après achat: Total achats = X + 250.00 MAD
Gains recalculés automatiquement
```

## 🎨 Interface Utilisateur

### Cartes de Statistiques
- **Orange** : Total des achats
- **Bleu** : Total des ventes  
- **Vert** : Gains positifs
- **Rouge** : Pertes (si négatif)
- **Violet** : Taux de marge

### Boutons d'Action
- **🔄 Actualiser** : Met à jour les données
- **📋 Afficher Détails** : Popup avec informations complètes
- **🧮 Calculer** : Calcul automatique des totaux

## 🚨 Points d'Attention

1. **Données Cohérentes** : Vérifiez que les prix d'achat et de vente sont corrects
2. **Mise à Jour** : Les statistiques se mettent à jour automatiquement
3. **Sauvegarde** : Les données sont sauvegardées en base SQLite
4. **Permissions** : Tous les utilisateurs peuvent voir les statistiques

## 📞 Support

En cas de problème :
1. Vérifiez que la table `achat` existe dans la base
2. Compilez avec `mvn compile`
3. Consultez les logs d'erreur dans la console
4. Vérifiez les permissions de fichiers

---

**🎉 Félicitations ! Votre système de gestion de stock dispose maintenant d'un module complet de statistiques financières !**