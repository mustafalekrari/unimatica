# 🎨 Guide de l'Éditeur de Modèles de Factures

## 📋 Vue d'ensemble

L'éditeur de modèles de factures permet aux administrateurs de personnaliser entièrement l'apparence et le contenu des factures générées par UnimaStock.

## 🔑 **Accès Administrateur Uniquement**

Cette fonctionnalité est **exclusivement réservée aux administrateurs** :
- Connexion avec un compte admin requis
- Bouton "🎨 Modèles Factures" visible uniquement pour les admins
- Contrôle d'accès vérifié à chaque utilisation

## 🎯 **Fonctionnalités Principales**

### **1. Gestion des Modèles**
- ➕ **Créer** de nouveaux modèles
- ✏️ **Modifier** les modèles existants
- 🗑️ **Supprimer** les modèles non utilisés
- ✅ **Activer** un modèle comme défaut
- 📋 **Dupliquer** un modèle existant

### **2. Personnalisation Complète**

#### **🏢 Informations Entreprise**
```
- Nom de l'entreprise
- Adresse complète
- Téléphone et email
- Logo personnalisé
```

#### **📋 Informations Légales**
```
- Numéro RC (Registre de Commerce)
- Numéro IF (Identifiant Fiscal)
- Numéro CNSS
- Numéro de Patente
- Numéro TVA
```

#### **🎨 Mise en Forme**
```
- Couleurs personnalisées (principale/secondaire)
- Police de caractères
- Taille de police
- Options d'affichage (logo, QR code, conditions)
```

#### **📝 Textes Personnalisés**
```
- Texte de pied de page
- Conditions de vente
- Champs personnalisés (à venir)
```

## 🚀 **Guide d'Utilisation**

### **Étape 1 : Accéder à l'Éditeur**
1. Se connecter en tant qu'administrateur
2. Cliquer sur "🎨 Modèles Factures" dans le menu
3. L'éditeur s'ouvre avec deux onglets

### **Étape 2 : Gérer les Modèles**

#### **Créer un Nouveau Modèle**
```
1. Onglet "📋 Liste des Modèles"
2. Cliquer "➕ Nouveau Modèle"
3. Remplir les informations dans l'éditeur
4. Cliquer "💾 Sauvegarder"
```

#### **Modifier un Modèle Existant**
```
1. Sélectionner un modèle dans la liste
2. Cliquer "✏️ Modifier"
3. Effectuer les modifications
4. Cliquer "💾 Sauvegarder"
```

#### **Activer un Modèle**
```
1. Sélectionner le modèle souhaité
2. Cliquer "✅ Activer"
3. Le modèle devient le défaut pour toutes les factures
```

### **Étape 3 : Personnaliser le Modèle**

#### **Section Informations Entreprise**
- Saisir le nom officiel de l'entreprise
- Ajouter l'adresse complète
- Renseigner les coordonnées
- Choisir un logo (formats : PNG, JPG, GIF)

#### **Section Informations Légales**
- Remplir tous les numéros officiels
- Ces informations apparaîtront sur les factures
- Obligatoire pour la conformité légale

#### **Section Mise en Forme**
- **Couleur principale** : Utilisée pour les titres et bordures
- **Couleur secondaire** : Arrière-plan et éléments secondaires
- **Police** : Choisir parmi les polices disponibles
- **Taille** : Ajuster la lisibilité (8-24px)

#### **Section Textes Personnalisés**
- **Pied de page** : Message de remerciement, contact
- **Conditions de vente** : Termes et conditions légales

## 📊 **Exemple de Configuration**

### **Modèle Standard UNIMATICA**
```
🏢 Entreprise:
   Nom: UNIMATICA
   Adresse: Casablanca, Maroc
   Tél: +212 XXX XXX XXX
   Email: contact@unimatica.ma

📋 Légal:
   RC: XXXXXX
   IF: XXXXXXXX
   
🎨 Style:
   Couleur principale: #2196F3 (Bleu)
   Police: Arial, 12px
   
📝 Textes:
   Pied: "Merci de votre confiance - UNIMATICA"
   Conditions: "Paiement à 30 jours..."
```

## 🔄 **Workflow Recommandé**

### **Pour une Nouvelle Installation**
1. **Créer le modèle principal** avec toutes les informations
2. **Tester** avec une facture de démonstration
3. **Activer** le modèle une fois validé
4. **Créer des variantes** si nécessaire (différents clients, etc.)

### **Pour des Modifications**
1. **Dupliquer** le modèle actuel (sauvegarde)
2. **Modifier** la copie
3. **Tester** les changements
4. **Activer** la nouvelle version

## ⚠️ **Points d'Attention**

### **Sécurité**
- Seuls les admins peuvent modifier les modèles
- Les modifications affectent toutes les futures factures
- Impossible de supprimer le modèle actif

### **Compatibilité**
- Formats de logo supportés : PNG, JPG, JPEG, GIF
- Taille de logo recommandée : 200x100px maximum
- Couleurs au format hexadécimal (#RRGGBB)

### **Performance**
- Un seul modèle actif à la fois
- Les modifications sont appliquées immédiatement
- Sauvegarde automatique en base de données

## 🎨 **Conseils de Design**

### **Couleurs**
- **Bleu (#2196F3)** : Professionnel, confiance
- **Vert (#4CAF50)** : Croissance, succès
- **Orange (#FF9800)** : Énergie, créativité
- **Gris (#757575)** : Neutre, élégant

### **Typographie**
- **Arial** : Lisible, universel
- **Calibri** : Moderne, professionnel
- **Times New Roman** : Classique, formel

### **Logo**
- Format PNG avec transparence recommandé
- Résolution suffisante pour l'impression
- Contraste adapté aux couleurs choisies

## 🔧 **Dépannage**

### **Problème : Modèle non sauvegardé**
- Vérifier que tous les champs obligatoires sont remplis
- S'assurer d'avoir les droits administrateur
- Contrôler la connexion à la base de données

### **Problème : Logo non affiché**
- Vérifier le chemin du fichier logo
- S'assurer que le fichier existe et est accessible
- Contrôler le format du fichier (PNG, JPG, GIF)

### **Problème : Couleurs non appliquées**
- Utiliser le format hexadécimal (#RRGGBB)
- Éviter les couleurs trop claires pour le texte
- Tester le contraste pour la lisibilité

## 📈 **Évolutions Futures**

### **Fonctionnalités Prévues**
- 🔧 **Champs personnalisés** avancés
- 👁️ **Prévisualisation** en temps réel
- 📊 **Templates** prédéfinis
- 🌍 **Multi-langues** pour les factures
- 📱 **Responsive** pour différents formats

---

**L'éditeur de modèles de factures offre une flexibilité totale pour adapter UnimaStock aux besoins spécifiques de chaque entreprise !** 🎉