# 🧪 Tests de la Gestion Intelligente du Stock

## ✅ Checklist de vérification

### 1. Compilation
```bash
mvn clean compile
```
- [ ] Compilation réussie sans erreurs
- [ ] Aucun warning critique

### 2. Lancement de l'application
```bash
mvn javafx:run
```
- [ ] Application démarre correctement
- [ ] Écran de login s'affiche

### 3. Connexion
- [ ] Se connecter avec un utilisateur (admin ou user1/user2)
- [ ] Menu principal s'affiche

### 4. Accès au module
- [ ] Bouton "🤖 Gestion Intelligente" visible dans le menu
- [ ] Clic sur le bouton charge le module
- [ ] Aucune erreur dans la console

### 5. Onglet Prédictions
- [ ] Tableau des prédictions s'affiche
- [ ] Colonnes visibles : Référence, Nom, Stock, Moy/Jour, Moy/Mois, Jours avant rupture, Tendance
- [ ] Données chargées (si historique de ventes existe)
- [ ] Formatage conditionnel des jours (rouge/orange/jaune/vert)
- [ ] Icônes de tendance affichées (📈/📉/➡️)
- [ ] Bouton "📊 Voir Détails" fonctionne

### 6. Onglet Alertes
- [ ] Statistiques affichées (CRITIQUE, URGENT, ATTENTION, TOTAL)
- [ ] Tableau des alertes s'affiche
- [ ] Seuls les articles avec alertes sont listés
- [ ] Niveaux d'alerte colorés correctement
- [ ] Messages d'alerte contextuels

### 7. Onglet Recommandations
- [ ] ComboBox de filtrage visible
- [ ] Statistiques affichées (Nb articles, Coût total)
- [ ] Tableau des recommandations s'affiche
- [ ] Filtrage par priorité fonctionne
- [ ] Tooltip avec justification au survol
- [ ] Bouton "📋 Voir Détails" fonctionne
- [ ] Coûts formatés en MAD

### 8. Bouton Actualiser
- [ ] Bouton "🔄 Actualiser" visible
- [ ] Clic recharge toutes les données
- [ ] Pas d'erreur lors de l'actualisation

### 9. Tests avec données
#### Créer des données de test si nécessaire :

**Articles de test :**
1. Article avec stock bas (quantité ≤ seuil)
2. Article avec stock normal
3. Article sans historique de ventes
4. Article avec ventes récentes

**Ventes de test :**
1. Créer plusieurs ventes sur différentes périodes
2. Vérifier que les prédictions se mettent à jour

### 10. Tests de cas limites
- [ ] Article sans ventes : affiche ∞ jours
- [ ] Article sans prix d'achat : coût = 0.00 MAD
- [ ] Article sans fournisseur : "Non spécifié"
- [ ] Stock = 0 : alerte CRITIQUE
- [ ] Tendance HAUSSE : quantité recommandée augmentée

### 11. Interface utilisateur
- [ ] Styles CSS appliqués correctement
- [ ] Cartes de statistiques avec effet hover
- [ ] Tableaux avec lignes alternées
- [ ] Boutons avec effet hover
- [ ] Onglets cliquables et actifs
- [ ] Responsive (redimensionnement fenêtre)

### 12. Performance
- [ ] Chargement initial < 2 secondes
- [ ] Actualisation < 1 seconde
- [ ] Pas de lag lors du changement d'onglet
- [ ] Filtrage instantané

## 🐛 Problèmes potentiels et solutions

### Erreur : ClassNotFoundException
**Cause :** Classe non compilée ou package incorrect
**Solution :** 
```bash
mvn clean compile
```

### Erreur : FXMLLoadException
**Cause :** Fichier FXML introuvable ou erreur de syntaxe
**Solution :** Vérifier le chemin `/fxml/gestion-intelligente-view.fxml`

### Erreur : SQLException
**Cause :** Problème de connexion à la base de données
**Solution :** Vérifier que `stock.db` existe et est accessible

### Tableau vide
**Cause :** Pas de données dans la base
**Solution :** Créer des articles et des ventes de test

### Prédictions à ∞
**Cause :** Pas d'historique de ventes
**Solution :** Normal pour les nouveaux articles

### Coût estimé à 0
**Cause :** Prix d'achat non défini
**Solution :** Mettre à jour le prix d'achat dans le module Articles

## 📊 Scénarios de test complets

### Scénario 1 : Article critique
1. Créer un article avec stock = 2, seuil = 5
2. Créer plusieurs ventes de cet article
3. Ouvrir Gestion Intelligente
4. Vérifier :
   - Alerte CRITIQUE dans l'onglet Alertes
   - Jours avant rupture < 7 dans Prédictions
   - Recommandation avec priorité IMMÉDIATE

### Scénario 2 : Tendance à la hausse
1. Créer un article avec historique de ventes
2. Créer plus de ventes dans les 30 derniers jours
3. Ouvrir Gestion Intelligente
4. Vérifier :
   - Tendance = HAUSSE 📈
   - Quantité recommandée augmentée (+30%)

### Scénario 3 : Filtrage des recommandations
1. Ouvrir l'onglet Recommandations
2. Sélectionner "Immédiate" dans le filtre
3. Vérifier que seules les recommandations IMMÉDIATE s'affichent
4. Tester avec chaque priorité

### Scénario 4 : Détails et justifications
1. Sélectionner un article dans Prédictions
2. Cliquer sur "📊 Voir Détails"
3. Vérifier que le dialogue affiche toutes les infos
4. Faire de même pour Recommandations
5. Survoler une ligne de recommandation
6. Vérifier que le tooltip affiche la justification

## 📝 Rapport de test

**Date :** _______________  
**Testeur :** _______________  
**Version :** 1.0.0

**Résultat global :**
- [ ] ✅ Tous les tests passent
- [ ] ⚠️ Tests passent avec remarques mineures
- [ ] ❌ Problèmes critiques détectés

**Remarques :**
_________________________________________________________________
_________________________________________________________________
_________________________________________________________________

**Bugs identifiés :**
_________________________________________________________________
_________________________________________________________________
_________________________________________________________________

**Améliorations suggérées :**
_________________________________________________________________
_________________________________________________________________
_________________________________________________________________

## 🚀 Validation finale

Avant de considérer le module comme prêt pour la production :

1. [ ] Tous les tests unitaires passent
2. [ ] Tous les tests d'intégration passent
3. [ ] Interface testée sur différentes résolutions
4. [ ] Performance acceptable avec 100+ articles
5. [ ] Documentation utilisateur complète
6. [ ] Documentation technique complète
7. [ ] Code commenté et propre
8. [ ] Pas de warnings de compilation
9. [ ] Logs appropriés pour le débogage
10. [ ] Validation par l'utilisateur final

---

**Statut :** 🟡 En cours de test  
**Prochaine étape :** Tests utilisateurs
