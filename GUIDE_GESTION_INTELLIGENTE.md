# 📊 Guide de la Gestion Intelligente du Stock

## Vue d'ensemble

Le module de **Gestion Intelligente du Stock** apporte des fonctionnalités avancées d'analyse prédictive et de recommandations automatiques pour optimiser la gestion de votre inventaire.

## 🎯 Fonctionnalités principales

### 1. 📈 Prédiction des Ventes

Analyse l'historique des ventes pour prédire les besoins futurs.

**Indicateurs fournis :**
- **Moyenne par jour** : Nombre moyen d'unités vendues quotidiennement
- **Moyenne par semaine** : Projection sur 7 jours
- **Moyenne par mois** : Projection sur 30 jours
- **Jours avant rupture** : Estimation du temps restant avant épuisement du stock
- **Tendance** : Évolution des ventes (HAUSSE 📈, BAISSE 📉, STABLE ➡️)

**Calcul de la tendance :**
- Compare les ventes des 30 derniers jours avec les 30 jours précédents
- HAUSSE : +10% ou plus
- BAISSE : -10% ou moins
- STABLE : variation entre -10% et +10%

### 2. ⚠️ Alertes de Rupture de Stock

Système d'alertes intelligent avec 4 niveaux de priorité.

**Niveaux d'alerte :**

| Niveau | Icône | Conditions | Action recommandée |
|--------|-------|------------|-------------------|
| **CRITIQUE** | 🔴 | Stock = 0 OU ≤ seuil/2 OU rupture ≤ 3 jours | Réapprovisionnement immédiat |
| **URGENT** | 🟠 | Stock ≤ seuil OU rupture ≤ 7 jours | Commander rapidement |
| **ATTENTION** | 🟡 | Stock ≤ seuil×1.5 OU rupture ≤ 14 jours | Planifier commande |
| **NORMAL** | 🟢 | Stock > seuil×1.5 ET rupture > 14 jours | Aucune action |

**Statistiques affichées :**
- Nombre d'alertes critiques
- Nombre d'alertes urgentes
- Nombre d'alertes à surveiller
- Total des alertes actives

### 3. 🔄 Recommandations de Réapprovisionnement

Calcul automatique des quantités optimales à commander.

**Algorithme de calcul :**

1. **Quantité de base** : Ventes moyennes mensuelles × 1.2 (marge de sécurité 20%)

2. **Ajustement selon la tendance** :
   - HAUSSE : +30% (×1.3)
   - BAISSE : -20% (×0.8)
   - STABLE : Aucun ajustement

3. **Quantité minimale** : Maximum entre (seuil min × 2) et 10 unités

4. **Quantité finale** : Quantité optimale - Stock actuel

**Priorités de réapprovisionnement :**

| Priorité | Icône | Conditions |
|----------|-------|------------|
| **IMMÉDIATE** | 🔴 | Stock = 0 OU rupture ≤ 3 jours |
| **HAUTE** | 🟠 | Stock ≤ seuil/2 OU rupture ≤ 7 jours |
| **MOYENNE** | 🟡 | Stock ≤ seuil OU rupture ≤ 14 jours |
| **BASSE** | 🟢 | Autres cas |

**Informations fournies :**
- Quantité recommandée à commander
- Coût estimé de la commande
- Fournisseur associé
- Justification détaillée (visible au survol)

## 📋 Utilisation

### Accès au module

1. Connectez-vous à UnimaStock
2. Cliquez sur **"📊 Gestion Intelligente"** dans le menu latéral
3. Trois onglets sont disponibles :
   - **📈 Prédictions de Ventes**
   - **⚠️ Alertes de Stock**
   - **🔄 Recommandations de Réapprovisionnement**

### Onglet Prédictions

**Actions disponibles :**
- Visualiser les prédictions pour tous les articles
- Trier par colonne (référence, stock, jours avant rupture, etc.)
- Cliquer sur **"📊 Voir Détails"** pour afficher les informations complètes d'un article

**Interprétation :**
- **Jours avant rupture ≤ 7** : Rouge (critique)
- **Jours avant rupture ≤ 14** : Orange (urgent)
- **Jours avant rupture > 14** : Vert (normal)
- **∞** : Pas de ventes récentes ou stock très élevé

### Onglet Alertes

**Tableau de bord :**
- Vue d'ensemble avec compteurs par niveau d'alerte
- Liste détaillée des articles nécessitant une attention

**Filtrage automatique :**
- Seuls les articles avec alertes (non NORMAL) sont affichés
- Triés par niveau de criticité

### Onglet Recommandations

**Fonctionnalités :**
- **Filtre par priorité** : Sélectionnez "Toutes", "Immédiate", "Haute", "Moyenne" ou "Basse"
- **Statistiques** : Nombre d'articles et coût total estimé
- **Justification détaillée** : Survolez une ligne pour voir l'explication complète
- **Détails** : Cliquez sur **"📋 Voir Détails"** pour plus d'informations

**Informations affichées :**
- Référence et nom de l'article
- Fournisseur
- Stock actuel
- Quantité à commander
- Coût estimé
- Priorité

## 🔧 Configuration

### Paramètres influençant les calculs

1. **Seuil minimum** (défini par article)
   - Utilisé pour déterminer les niveaux d'alerte
   - Recommandation : 5-10 unités pour articles courants

2. **Prix d'achat** (défini par article)
   - Utilisé pour calculer le coût estimé des commandes
   - Important pour la planification budgétaire

3. **Fournisseur** (défini par article)
   - Affiché dans les recommandations
   - Facilite la passation de commandes

### Optimisation des prédictions

Pour des prédictions plus précises :
- Maintenez un historique de ventes d'au moins 60 jours
- Enregistrez toutes les ventes dans le système
- Mettez à jour régulièrement les informations articles

## 📊 Exemples d'utilisation

### Cas 1 : Article en rupture imminente

**Situation :**
- Article : Vérin pneumatique 50mm
- Stock actuel : 3 unités
- Seuil minimum : 5 unités
- Moyenne ventes/jour : 1.2 unités
- Jours avant rupture : 2 jours

**Alertes générées :**
- Niveau : 🔴 CRITIQUE
- Message : "Stock critique (3 unités) - Rupture dans 2 jours"

**Recommandation :**
- Priorité : 🔴 IMMÉDIATE
- Quantité à commander : 42 unités
- Justification : "Stock critique: rupture prévue dans 2 jours. Ventes moyennes: 1.2/jour, 36.0/mois. Commander 42 unités pour couvrir 30 jours + marge de sécurité."

### Cas 2 : Article avec tendance à la hausse

**Situation :**
- Article : Électrovanne 5/2
- Stock actuel : 8 unités
- Seuil minimum : 3 unités
- Moyenne ventes/jour : 0.8 unités
- Tendance : HAUSSE (+25%)
- Jours avant rupture : 10 jours

**Alertes générées :**
- Niveau : 🟠 URGENT
- Message : "Stock faible (8 unités) - Rupture dans 10 jours"

**Recommandation :**
- Priorité : 🟠 HAUTE
- Quantité à commander : 29 unités (ajusté +30% pour la hausse)
- Justification : "Stock faible: rupture prévue dans 10 jours. Ventes moyennes: 0.8/jour, 24.0/mois. 📈 Tendance à la hausse (+30% recommandé). Commander 29 unités pour couvrir 30 jours + marge de sécurité."

### Cas 3 : Stock normal

**Situation :**
- Article : Raccord rapide 6mm
- Stock actuel : 85 unités
- Seuil minimum : 20 unités
- Moyenne ventes/jour : 2.5 unités
- Jours avant rupture : 34 jours

**Alertes générées :**
- Aucune (niveau NORMAL)

**Recommandation :**
- Aucune (stock suffisant)

## 💡 Conseils d'utilisation

### Consultation quotidienne
- Vérifiez les alertes CRITIQUES chaque matin
- Planifiez les commandes pour les alertes URGENTES

### Consultation hebdomadaire
- Analysez les prédictions de ventes
- Identifiez les tendances émergentes
- Préparez les commandes pour les alertes ATTENTION

### Consultation mensuelle
- Examinez les recommandations de réapprovisionnement
- Ajustez les seuils minimums si nécessaire
- Analysez les coûts de réapprovisionnement

### Optimisation du stock
1. **Réduire les ruptures** : Suivez les alertes CRITIQUES et URGENTES
2. **Optimiser les coûts** : Groupez les commandes par fournisseur
3. **Améliorer la rotation** : Identifiez les articles à faible rotation
4. **Anticiper les besoins** : Utilisez les tendances pour ajuster les stocks

## 🔄 Actualisation des données

Le bouton **"🔄 Actualiser"** recalcule toutes les données en temps réel :
- Prédictions basées sur l'historique complet
- Alertes selon le stock actuel
- Recommandations avec les dernières tendances

**Recommandation :** Actualisez après chaque vente ou achat important.

## 📈 Indicateurs de performance

### Taux de rupture de stock
- Objectif : < 5% des articles en rupture
- Suivi : Nombre d'alertes CRITIQUES avec stock = 0

### Délai moyen avant rupture
- Objectif : > 14 jours pour 80% des articles
- Suivi : Colonne "Jours avant rupture" dans les prédictions

### Précision des prédictions
- Améliore avec le temps et l'historique
- Nécessite au moins 60 jours de données pour être fiable

## ⚙️ Intégration avec les autres modules

### Module Articles
- Les seuils minimums définis influencent les alertes
- Les prix d'achat sont utilisés pour les coûts estimés

### Module Ventes
- Chaque vente met à jour les prédictions
- L'historique est analysé pour les tendances

### Module Achats
- Les recommandations facilitent la création d'achats
- Les fournisseurs sont pré-remplis

### Module Statistiques
- Les données de prédiction enrichissent les analyses
- Les tendances complètent les statistiques financières

## 🆘 Dépannage

### Prédictions à ∞ jours
**Cause :** Aucune vente récente ou moyenne très faible
**Solution :** Vérifiez l'historique des ventes, ajustez le seuil minimum

### Recommandations trop élevées
**Cause :** Tendance à la hausse ou marge de sécurité importante
**Solution :** Normal pour anticiper la demande, ajustez si nécessaire

### Pas d'alertes affichées
**Cause :** Tous les stocks sont au niveau NORMAL
**Solution :** Excellent ! Votre stock est bien géré

### Coût estimé à 0
**Cause :** Prix d'achat non défini pour l'article
**Solution :** Mettez à jour le prix d'achat dans le module Articles

## 📞 Support

Pour toute question ou suggestion d'amélioration :
- Consultez la documentation technique
- Contactez l'administrateur système
- Vérifiez les logs d'activité pour le diagnostic

---

**Version :** 1.0.0  
**Date :** Mars 2026  
**Module :** Gestion Intelligente du Stock  
**Développé pour :** UnimaStock - Unimatic
