# 📘 Documentation Technique - UnimaStock

## 🏗️ Architecture

### Modèle MVC + DAO

```
src/main/java/com/unimatic/unimastock/
├── MainApp.java                    # Point d'entrée
├── model/                          # Modèles de données
│   ├── Article.java
│   ├── Vente.java
│   └── LigneVente.java
├── dao/                            # Accès base de données
│   ├── ArticleDAO.java
│   └── VenteDAO.java
├── controller/                     # Contrôleurs JavaFX
│   ├── MainController.java
│   ├── ArticlesController.java
│   ├── VenteController.java
│   ├── StockController.java
│   ├── HistoriqueController.java
│   └── ArticleDialog.java
└── util/                           # Utilitaires
    ├── DatabaseConnection.java
    ├── PDFGenerator.java
    ├── DialogUtil.java
    ├── CurrencyUtil.java
    └── DataInitializer.java
```

## 🗄️ Base de données SQLite

### Emplacement
```
C:/StockPneumatique/database/stock.db
```

### Schéma

#### Table `article`
| Colonne | Type | Description |
|---------|------|-------------|
| id | INTEGER PRIMARY KEY | Identifiant unique |
| reference | TEXT UNIQUE | Référence article |
| nom | TEXT | Nom de l'article |
| categorie | TEXT | Catégorie |
| quantite | INTEGER | Quantité en stock |
| prix_vente | REAL | Prix de vente |
| seuil_min | INTEGER | Seuil d'alerte |
| date_creation | TEXT | Date de création |
| date_modification | TEXT | Date de modification |

#### Table `vente`
| Colonne | Type | Description |
|---------|------|-------------|
| id | INTEGER PRIMARY KEY | Numéro de facture |
| nom_client | TEXT | Nom du client |
| telephone | TEXT | Téléphone |
| adresse | TEXT | Adresse (optionnel) |
| date_vente | TEXT | Date et heure |
| total | REAL | Montant total |

#### Table `ligne_vente`
| Colonne | Type | Description |
|---------|------|-------------|
| id | INTEGER PRIMARY KEY | Identifiant |
| id_vente | INTEGER | Référence vente |
| id_article | INTEGER | Référence article |
| quantite | INTEGER | Quantité vendue |
| prix | REAL | Prix unitaire |

## 🔄 Flux de données

### Processus de vente

1. **Sélection articles** → `VenteController.ajouterAuPanier()`
2. **Validation panier** → Vérification stock disponible
3. **Saisie client** → Validation champs obligatoires
4. **Enregistrement** → `VenteDAO.create()`
   - Transaction SQL (BEGIN/COMMIT)
   - Insertion vente
   - Insertion lignes_vente
   - Mise à jour stock articles
5. **Génération PDF** → `PDFGenerator.genererFacture()`

### Gestion du stock

- **Mise à jour automatique** lors des ventes
- **Alertes** si quantité ≤ seuil_min
- **Calcul valeur stock** : Σ(quantité × prix_vente)

## 📄 Génération PDF

### Bibliothèque
iText 8 (kernel + layout)

### Emplacement des factures
```
C:/StockPneumatique/factures/facture_{id}.pdf
```

### Contenu
- En-tête entreprise (UNIMATIC)
- Numéro de facture
- Date et heure
- Informations client
- Tableau des articles
- Total TTC

## 🔧 Configuration

### database.properties
```properties
db.url=jdbc:sqlite:C:/StockPneumatique/database/stock.db
db.driver=org.sqlite.JDBC
factures.path=C:/StockPneumatique/factures/
```

### pom.xml - Dépendances principales
- `javafx-controls` : Interface graphique
- `javafx-fxml` : Chargement FXML
- `sqlite-jdbc` : Driver SQLite
- `itext7-core` : Génération PDF

## 🎨 Interface utilisateur

### FXML + CSS
- **main-view.fxml** : Layout principal avec menu
- **articles-view.fxml** : Gestion articles
- **vente-view.fxml** : Module de vente
- **stock-view.fxml** : État du stock
- **style.css** : Styles personnalisés

### Composants JavaFX
- `TableView` : Affichage données
- `TextField` : Saisie texte
- `Button` : Actions
- `Dialog` : Formulaires modaux

## 🚀 Déploiement

### Compilation
```bash
mvn clean package
```

### Packaging Windows
```bash
jpackage --input target/ \
  --name UnimaStock \
  --main-jar unimastock-1.0.0.jar \
  --main-class com.unimatic.unimastock.MainApp \
  --type exe
```

### Distribution
- Fichier `.exe` autonome
- JRE embarqué (pas besoin d'installer Java)
- Installateur avec raccourcis

## 🔒 Sécurité

### Validation des données
- Vérification stock disponible avant vente
- Validation champs obligatoires
- Gestion des erreurs SQL

### Transactions
- Utilisation de transactions SQL pour les ventes
- Rollback en cas d'erreur
- Intégrité référentielle (FOREIGN KEY)

## 📊 Performance

### Optimisations
- Index sur colonnes fréquemment recherchées
- Connexion singleton à la base
- ObservableList pour mise à jour UI

### Limitations
- Application mono-utilisateur
- Base SQLite (max ~1 million d'enregistrements)
- Pas de cache (données rechargées à chaque vue)

## 🔮 Évolutions futures

### Version 2.0
- [ ] Authentification utilisateur
- [ ] Historique des ventes
- [ ] Statistiques et graphiques
- [ ] Export Excel
- [ ] Sauvegarde automatique
- [ ] Multi-langue
- [ ] Gestion des fournisseurs
- [ ] Commandes clients

### Améliorations techniques
- [ ] Cache des données
- [ ] Tests unitaires (JUnit)
- [ ] Logging (SLF4J)
- [ ] Configuration externe
- [ ] Mise à jour automatique

## 📞 Maintenance

### Sauvegarde
Sauvegarder régulièrement :
```
C:/StockPneumatique/database/stock.db
```

### Restauration
Remplacer le fichier `stock.db` par la sauvegarde

### Logs
Consulter la console pour les messages d'erreur

## 🛠️ Outils de développement

- **IDE** : IntelliJ IDEA / Eclipse / VS Code
- **Build** : Maven
- **Base de données** : DB Browser for SQLite
- **PDF** : Adobe Reader
- **Version** : Git

---

**Développé pour Unimatic - 2026**
