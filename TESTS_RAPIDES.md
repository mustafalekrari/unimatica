# 🧪 Tests Rapides - UnimaStock

## ✅ Checklist de test

### 1️⃣ Compilation et lancement

```bash
# Compiler le projet
mvn clean install

# Lancer l'application
mvn javafx:run
```

**Résultat attendu** :
- ✅ Compilation sans erreur
- ✅ Fenêtre de l'application s'ouvre
- ✅ Menu latéral visible avec 3 boutons
- ✅ Vue "Articles" affichée par défaut
- ✅ 10 articles de test chargés

### 2️⃣ Test Gestion des Articles

#### Ajouter un article
1. Cliquer sur "➕ Ajouter"
2. Remplir le formulaire :
   - Référence : `TEST-001`
   - Nom : `Article de test`
   - Catégorie : `Test`
   - Quantité : `50`
   - Prix : `10.00`
   - Seuil : `5`
3. Cliquer "Valider"

**Résultat attendu** :
- ✅ Message "Article ajouté avec succès"
- ✅ Article visible dans le tableau
- ✅ Statut "✓ OK" (stock > seuil)

#### Modifier un article
1. Sélectionner un article
2. Cliquer "✏️ Modifier"
3. Changer la quantité à `2`
4. Valider

**Résultat attendu** :
- ✅ Quantité mise à jour
- ✅ Statut devient "⚠️ Stock bas" (si quantité ≤ seuil)

#### Rechercher un article
1. Taper "vérin" dans la barre de recherche
2. Cliquer "Rechercher"

**Résultat attendu** :
- ✅ Seuls les articles contenant "vérin" sont affichés

#### Supprimer un article
1. Sélectionner l'article TEST-001
2. Cliquer "🗑️ Supprimer"
3. Confirmer

**Résultat attendu** :
- ✅ Confirmation demandée
- ✅ Article supprimé du tableau

### 3️⃣ Test État du Stock

1. Cliquer sur "📊 État du Stock"

**Résultat attendu** :
- ✅ Statistiques affichées :
  - Total articles
  - Articles en stock bas
  - Valeur totale du stock
- ✅ Tableau des alertes stock bas
- ✅ Seuls les articles avec quantité ≤ seuil

### 4️⃣ Test Module de Vente

#### Ajouter au panier
1. Cliquer sur "🛒 Nouvelle Vente"
2. Sélectionner un article (ex: PN-001)
3. Saisir quantité : `2`
4. Cliquer "➕ Ajouter au panier"

**Résultat attendu** :
- ✅ Article ajouté au panier (centre)
- ✅ Total calculé automatiquement
- ✅ Quantité × Prix = Sous-total correct

#### Ajouter plusieurs articles
1. Sélectionner PN-003
2. Quantité : `5`
3. Ajouter au panier
4. Sélectionner PN-004
5. Quantité : `1`
6. Ajouter au panier

**Résultat attendu** :
- ✅ 3 lignes dans le panier
- ✅ Total = somme de tous les sous-totaux

#### Test stock insuffisant
1. Sélectionner un article avec peu de stock
2. Saisir quantité > stock disponible
3. Tenter d'ajouter

**Résultat attendu** :
- ✅ Message d'erreur "Stock insuffisant"
- ✅ Article non ajouté au panier

#### Retirer du panier
1. Sélectionner une ligne du panier
2. Cliquer "🗑️ Retirer"

**Résultat attendu** :
- ✅ Ligne supprimée
- ✅ Total recalculé

#### Valider une vente
1. Avoir au moins 1 article dans le panier
2. Remplir les infos client :
   - Nom : `Jean Dupont`
   - Téléphone : `0612345678`
   - Adresse : `123 Rue Test, Paris`
3. Cliquer "✓ Valider la vente"

**Résultat attendu** :
- ✅ Message "Vente enregistrée avec succès"
- ✅ Panier vidé
- ✅ Champs client réinitialisés
- ✅ Facture PDF créée dans `C:/StockPneumatique/factures/`

#### Test validation client
1. Ajouter un article au panier
2. Laisser les champs client vides
3. Cliquer "Valider la vente"

**Résultat attendu** :
- ✅ Message d'erreur "Informations manquantes"
- ✅ Vente non enregistrée

### 5️⃣ Test Génération PDF

1. Effectuer une vente complète
2. Ouvrir `C:/StockPneumatique/factures/`
3. Ouvrir le dernier PDF créé

**Résultat attendu** :
- ✅ Fichier `facture_X.pdf` créé
- ✅ En-tête "UNIMATIC"
- ✅ Numéro de facture
- ✅ Date et heure
- ✅ Informations client
- ✅ Tableau des articles
- ✅ Total correct

### 6️⃣ Test Mise à jour Stock

1. Noter la quantité d'un article (ex: PN-001 = 25)
2. Effectuer une vente de 2 unités de PN-001
3. Retourner dans "📦 Articles"
4. Vérifier la quantité de PN-001

**Résultat attendu** :
- ✅ Quantité = 25 - 2 = 23
- ✅ Stock mis à jour automatiquement

### 7️⃣ Test Base de Données

1. Fermer l'application
2. Vérifier que le fichier existe :
   ```
   C:/StockPneumatique/database/stock.db
   ```
3. Relancer l'application

**Résultat attendu** :
- ✅ Fichier `stock.db` créé
- ✅ Données persistées
- ✅ Articles toujours présents au redémarrage

### 8️⃣ Test Recherche en Temps Réel

1. Dans "Nouvelle Vente"
2. Taper dans la recherche d'articles : "raccord"

**Résultat attendu** :
- ✅ Filtrage automatique
- ✅ Seuls les articles correspondants affichés

## 🐛 Scénarios d'erreur à tester

### Erreur 1 : Quantité invalide
- Saisir une quantité négative ou texte
- **Attendu** : Message d'erreur

### Erreur 2 : Référence en double
- Créer un article avec une référence existante
- **Attendu** : Erreur SQL (UNIQUE constraint)

### Erreur 3 : Suppression article vendu
- Vendre un article
- Tenter de le supprimer
- **Attendu** : Erreur (FOREIGN KEY constraint)

## 📊 Résultats attendus globaux

| Test | Statut |
|------|--------|
| Compilation | ✅ |
| Lancement | ✅ |
| Ajout article | ✅ |
| Modification article | ✅ |
| Suppression article | ✅ |
| Recherche article | ✅ |
| État du stock | ✅ |
| Ajout au panier | ✅ |
| Validation vente | ✅ |
| Génération PDF | ✅ |
| Mise à jour stock | ✅ |
| Persistance données | ✅ |

## 🎯 Test de performance

### Charge normale
- 100 articles : ✅ Fluide
- 1000 articles : ✅ Acceptable
- 10000 articles : ⚠️ Ralentissement possible

### Ventes
- 10 ventes/jour : ✅ Optimal
- 100 ventes/jour : ✅ Bon
- 1000 ventes/jour : ⚠️ Considérer optimisations

## 📝 Notes de test

### Environnement de test
- OS : Windows 10/11
- Java : 17+
- RAM : 4GB minimum
- Espace disque : 100MB

### Données de test
- 10 articles pré-chargés
- Catégories variées
- Prix réalistes
- Stocks variés (certains bas)

## ✅ Validation finale

Avant de déployer, vérifier :
- [ ] Tous les tests passent
- [ ] Aucune erreur dans la console
- [ ] PDF générés correctement
- [ ] Base de données créée
- [ ] Interface responsive
- [ ] Pas de crash

---

**Tests réalisés le : [DATE]**
**Version testée : 1.0.0**
**Testeur : [NOM]**
