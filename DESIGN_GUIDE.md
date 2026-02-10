# 🎨 Guide de Design - UNIMATICA UnimaStock

## 🎯 Identité Visuelle

### Logo
- **Symbole principal:** 📦 (Boîte/Package)
- **Représente:** Gestion de stock, inventaire, organisation
- **Couleurs:** Bleu (#2196F3) et Orange (#FF9800)

### Palette de Couleurs

#### Couleurs Principales
- **Bleu Principal:** `#2196F3` - Confiance, professionnalisme, technologie
- **Bleu Foncé:** `#1565C0` - Stabilité, sérieux
- **Bleu Clair:** `#BBDEFB` - Clarté, accessibilité

#### Couleurs Secondaires
- **Orange:** `#FF9800` - Énergie, action, attention
- **Orange Foncé:** `#F57C00` - Chaleur, dynamisme
- **Orange Clair:** `#FFE0B2` - Convivialité

#### Couleurs de Statut
- **Succès:** `#4CAF50` (Vert)
- **Avertissement:** `#FF9800` (Orange)
- **Erreur:** `#F44336` (Rouge)
- **Information:** `#2196F3` (Bleu)

#### Couleurs Neutres
- **Fond:** `#F5F5F5` (Gris très clair)
- **Surface:** `#FFFFFF` (Blanc)
- **Texte Principal:** `#212121` (Noir)
- **Texte Secondaire:** `#757575` (Gris)
- **Séparateur:** `#BDBDBD` (Gris clair)

## 🖼️ Composants Visuels

### Splash Screen
- Fond dégradé bleu (#2196F3 → #1565C0)
- Logo central animé
- Barre de progression orange
- Texte blanc avec ombres
- Animation de fade-in/fade-out

### Écran de Connexion
- Fond bleu (#667eea)
- Carte blanche centrée avec ombres
- Logo 📦 en grand
- Titre "UNIMATICA" en gras
- Sous-titre "UnimaStock - Gestion de Stock"
- Localisation "Casablanca, Maroc"
- Champs de saisie avec bordures arrondies
- Bouton bleu avec effet hover

### En-tête Principal
- Dégradé bleu (#1976D2 → #1565C0)
- Logo 📦 + Titre "UnimaStock"
- Sous-titre "Gestion de Stock - UNIMATICA"
- Drapeau 🇲🇦 + "Casablanca, Maroc"
- Ombre portée

### Menu Latéral
- Fond dégradé bleu
- Boutons avec icônes emoji
- Effet hover avec fond semi-transparent
- Effet scale au survol (1.02x)
- Séparateur avant déconnexion
- Badge utilisateur avec rôle
- Bouton "Logs Admin" en orange (admin uniquement)
- Bouton "Déconnexion" en rouge

### Tableaux
- En-têtes bleus (#1976D2)
- Lignes alternées
- Effet hover bleu clair (#E3F2FD)
- Sélection bleu (#BBDEFB)
- Bordures arrondies
- Ombres légères

### Boutons
- **Primaire:** Bleu (#2196F3) avec texte blanc
- **Secondaire:** Gris (#757575) avec texte blanc
- **Succès:** Vert (#4CAF50)
- **Danger:** Rouge (#F44336)
- Effet hover: scale 1.05x
- Effet pressed: scale 0.98x
- Bordures arrondies (8px)
- Ombres portées

### Dialogues Personnalisés
- Fond semi-transparent (rgba(0,0,0,0.5))
- Carte blanche centrée
- Icônes colorées en grand (48px)
- Titres en gras
- Bordures arrondies (15px)
- Ombres importantes
- Animation de fade-in

### Champs de Saisie
- Fond gris clair (#F8F9FA)
- Bordure grise (#DEE2E6)
- Focus: bordure bleue (#2196F3) + ombre
- Bordures arrondies (8px)
- Padding confortable (12px)

## 📐 Typographie

### Polices
- **Principale:** Segoe UI, Roboto, Arial, sans-serif
- **Taille de base:** 14px

### Hiérarchie
- **Titre de page:** 28px, gras
- **Titre de section:** 20px, semi-gras
- **Titre d'application:** 28px, gras
- **Sous-titre:** 14-16px, normal
- **Corps de texte:** 14px, normal
- **Petit texte:** 11-12px, normal

## 🎭 Icônes

### Modules
- 📦 Articles
- 🛒 Nouvelle Vente
- 📋 Historique
- 📊 État du Stock
- 📊 Logs Admin

### Actions
- ➕ Ajouter
- ✏️ Modifier
- 🗑️ Supprimer
- 🔍 Rechercher
- 🔄 Actualiser
- 👁️ Voir
- 📄 PDF
- 🖨️ Imprimer

### Statut
- ✅ Succès
- ⚠️ Avertissement
- ❌ Erreur
- ℹ️ Information
- 🔔 Alerte

### Utilisateur
- 👤 Utilisateur
- 🚪 Déconnexion
- 👥 Client
- 📞 Téléphone
- 📍 Adresse

## ✨ Animations

### Transitions
- **Fade-in:** 300-500ms
- **Hover:** 200ms
- **Scale:** 150ms
- **Slide:** 300ms

### Effets
- **Hover sur boutons:** Scale 1.05x
- **Pressed sur boutons:** Scale 0.98x
- **Hover sur cartes:** Ombre plus importante
- **Hover sur lignes tableau:** Fond bleu clair
- **Focus sur champs:** Bordure bleue + ombre

## 🎨 Principes de Design

### Material Design
- Ombres portées pour la profondeur
- Bordures arrondies pour la douceur
- Couleurs vives mais professionnelles
- Espacement généreux
- Hiérarchie visuelle claire

### Accessibilité
- Contraste suffisant (WCAG AA)
- Tailles de texte lisibles
- Zones cliquables suffisamment grandes
- Feedback visuel sur toutes les actions

### Cohérence
- Même palette de couleurs partout
- Même style de boutons
- Même style de cartes
- Même typographie
- Même espacement

## 📱 Responsive

### Tailles minimales
- **Fenêtre:** 1000x600px
- **Login:** 500x650px (fixe)
- **Principale:** 1400x800px (recommandé)

### Adaptabilité
- Menu latéral fixe (220px)
- Zone de contenu flexible
- Tableaux avec scroll horizontal si nécessaire

## 🇲🇦 Localisation Maroc

### Éléments spécifiques
- Drapeau 🇲🇦 dans l'en-tête
- "Casablanca, Maroc" visible
- Devise: Dirham marocain (DH)
- Format: "1 250.50 DH"
- Langue: Français

## 🎯 Objectifs du Design

1. **Professionnel:** Inspirer confiance
2. **Moderne:** Interface actuelle et attractive
3. **Clair:** Navigation intuitive
4. **Efficace:** Actions rapides et évidentes
5. **Marocain:** Identité locale affirmée

## 📦 Fichiers de Design

- `src/main/resources/images/logo.svg` - Logo SVG
- `src/main/resources/css/style.css` - Styles CSS
- `src/main/java/com/unimatic/unimastock/util/ThemeColors.java` - Palette
- `src/main/java/com/unimatic/unimastock/util/IconManager.java` - Icônes
- `src/main/java/com/unimatic/unimastock/util/SplashScreen.java` - Splash
