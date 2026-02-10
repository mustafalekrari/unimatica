# 📦 Nouvelles Fonctionnalités - Gestion des Achats

## ✅ Modifications effectuées

### 1. Modèle Article enrichi
- ✅ Ajout du champ **`prixAchat`** (prix d'achat)
- ✅ Ajout du champ **`fournisseur`** (nom du fournisseur)
- ✅ Base de données mise à jour automatiquement

### 2. Dialog d'ajout/modification d'article
- ✅ Nouveau champ "Fournisseur"
- ✅ Nouveau champ "Prix d'achat (DH)"
- ✅ Ordre des champs :
  1. Référence
  2. Nom
  3. Catégorie
  4. Quantité
  5. **Fournisseur** (nouveau)
  6. **Prix d'achat** (nouveau)
  7. Prix de vente
  8. Seuil minimum

### 3. Confirmation de prix lors des ventes
- ✅ Nouveau dialog `PrixConfirmationDialog`
- ✅ S'affiche lors de l'ajout d'un article au panier
- ✅ Affiche :
  - Référence et nom de l'article
  - Quantité sélectionnée
  - Prix normal
  - Champ modifiable pour le prix unitaire
- ✅ Permet de faire des réductions facilement
- ✅ Le prix confirmé est utilisé pour calculer le total

## 🎯 Utilisation

### Ajouter un article avec fournisseur
1. Aller dans "📦 Articles"
2. Cliquer sur "Ajouter"
3. Remplir tous les champs incluant :
   - Fournisseur : ex. "Michelin Maroc"
   - Prix d'achat : ex. 350 DH
   - Prix de vente : ex. 500 DH

### Faire une vente avec réduction
1. Aller dans "💰 Vente"
2. Sélectionner un article
3. Entrer la quantité
4. Cliquer sur "Ajouter au panier"
5. **Dialog de confirmation apparaît** :
   - Prix normal affiché
   - Modifier le prix si réduction (ex: 500 → 450 DH)
   - Valider
6. L'article est ajouté au panier avec le prix modifié

## 📋 À faire ensuite

### Historique d'Achat (en cours)
- [ ] Créer le modèle `Achat`
- [ ] Créer le DAO `AchatDAO`
- [ ] Créer l'interface `historique-achat-view.fxml`
- [ ] Créer le contrôleur `HistoriqueAchatController`
- [ ] Ajouter le menu "📦 Historique d'Achat"
- [ ] Afficher pour chaque produit :
  - Nom du produit
  - Fournisseur
  - Prix d'achat
  - Date d'achat
  - Quantité achetée

### Masquage des informations d'achat
- [ ] Masquer les colonnes "Prix d'achat" et "Fournisseur" pour les utilisateurs normaux
- [ ] Visible uniquement pour les administrateurs
- [ ] Ajouter vérification du rôle dans ArticlesController

## 🔧 Fichiers modifiés

1. `src/main/java/com/unimatic/unimastock/model/Article.java`
2. `src/main/java/com/unimatic/unimastock/dao/ArticleDAO.java`
3. `src/main/java/com/unimatic/unimastock/controller/ArticleDialog.java`
4. `src/main/java/com/unimatic/unimastock/controller/VenteController.java`
5. `src/main/java/com/unimatic/unimastock/util/DatabaseConnection.java`

## 🆕 Fichiers créés

1. `src/main/java/com/unimatic/unimastock/controller/PrixConfirmationDialog.java`

---

**Status** : Compilation réussie ✅  
**Prochaine étape** : Tester l'application et créer l'historique d'achat
