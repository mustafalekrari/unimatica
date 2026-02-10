# 🇲🇦 Conversion en Dirham marocain (MAD) - UnimaStock

## ✅ Modifications apportées

### 1. Création de `CurrencyUtil`

Nouvelle classe utilitaire pour le formatage de la devise marocaine :

```java
CurrencyUtil.format(1250.50)      // → "1 250.50 DH"
CurrencyUtil.formatMAD(1250.50)   // → "1 250.50 MAD"
CurrencyUtil.getSymbol()          // → "DH"
CurrencyUtil.getCode()            // → "MAD"
```

**Caractéristiques** :
- Séparateur de milliers : espace
- Séparateur décimal : point
- Symbole : DH (Dirham)
- Code ISO : MAD

### 2. Mise à jour des interfaces (FXML)

#### articles-view.fxml
- ✅ `Prix (€)` → `Prix (DH)`

#### vente-view.fxml
- ✅ `Prix Unit.` → `Prix Unit. (DH)`
- ✅ `Total` → `Total (DH)`

#### historique-view.fxml
- ✅ `Total (€)` → `Total (DH)`
- ✅ `Prix Unit.` → `Prix Unit. (DH)`
- ✅ `Total` → `Total (DH)`

### 3. Mise à jour des contrôleurs

#### VenteController.java
```java
// Avant
lblTotal.setText(String.format("%.2f €", total));

// Après
lblTotal.setText(CurrencyUtil.format(total));
```

#### HistoriqueController.java
```java
// Statistiques
lblMontantTotal.setText(CurrencyUtil.format(montant));

// Détails
lblDetailTotal.setText(CurrencyUtil.format(venteComplete.getTotal()));
```

#### StockController.java
```java
// Valeur du stock
lblValeurStock.setText(CurrencyUtil.format(valeurStock));
```

### 4. Mise à jour du générateur PDF

#### PDFGenerator.java

**En-tête amélioré** :
```
UNIMATIC
Pièces de Machines Pneumatiques
Casablanca, Maroc
```

**Tableau** :
- `Prix Unit. (DH)` au lieu de `Prix Unit.`
- `Total (DH)` au lieu de `Total`

**Total** :
```
TOTAL: 1 250.50 DH
```

**Pied de page** :
```
Merci de votre confiance!
Montant en Dirham marocain (MAD)
```

## 📊 Exemples de formatage

| Montant | Affichage |
|---------|-----------|
| 100 | 100.00 DH |
| 1250.50 | 1 250.50 DH |
| 15000 | 15 000.00 DH |
| 125000.75 | 125 000.75 DH |

## 🎯 Résultat

### Avant (Euro)
- Prix : `45.50 €`
- Total : `1,250.50 €`

### Après (Dirham)
- Prix : `45.50 DH`
- Total : `1 250.50 DH`

## 📄 Facture PDF

### Exemple de facture

```
═══════════════════════════════════════
            UNIMATIC
   Pièces de Machines Pneumatiques
          Casablanca, Maroc
═══════════════════════════════════════

FACTURE N° 1
Date: 18/01/2026 14:30

CLIENT
Nom: STEPH
Téléphone: 0622973712
Adresse: TIT MELUL CASABLANCA

┌─────┬──────────────────┬─────┬──────────┬──────────┐
│ Réf │ Article          │ Qté │ Prix (DH)│ Total(DH)│
├─────┼──────────────────┼─────┼──────────┼──────────┤
│PN-01│ Vérin 50mm       │  2  │  45.50   │  91.00   │
│PN-03│ Raccord 6mm      │  10 │   3.50   │  35.00   │
└─────┴──────────────────┴─────┴──────────┴──────────┘

                        TOTAL: 126.00 DH

        Merci de votre confiance!
    Montant en Dirham marocain (MAD)
```

## 🔧 Fichiers modifiés

### Nouveaux fichiers
- ✅ `src/main/java/com/unimatic/unimastock/util/CurrencyUtil.java`

### Fichiers modifiés
- ✅ `src/main/java/com/unimatic/unimastock/controller/VenteController.java`
- ✅ `src/main/java/com/unimatic/unimastock/controller/HistoriqueController.java`
- ✅ `src/main/java/com/unimatic/unimastock/controller/StockController.java`
- ✅ `src/main/java/com/unimatic/unimastock/util/PDFGenerator.java`
- ✅ `src/main/resources/fxml/articles-view.fxml`
- ✅ `src/main/resources/fxml/vente-view.fxml`
- ✅ `src/main/resources/fxml/historique-view.fxml`

## 🇲🇦 Localisation marocaine

L'application est maintenant entièrement localisée pour le Maroc :
- ✅ Devise : Dirham marocain (MAD/DH)
- ✅ Localisation : Casablanca, Maroc
- ✅ Format des nombres : Espace comme séparateur de milliers
- ✅ Factures conformes aux standards marocains

---

**Version** : 1.2.0  
**Date** : 18 janvier 2026  
**Statut** : ✅ Opérationnel
