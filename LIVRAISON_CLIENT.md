# 📦 UnimaStock - Livraison Client v1.0.0

## 🎯 Fichiers à transférer au client

### Fichier principal
- **`target/unimastock-1.0.0.jar`** (45 MB)
  - Application complète avec toutes les dépendances
  - Prête pour créer l'installateur Windows

### Documentation
- **`IDENTIFIANTS_CLIENT.md`** - Identifiants de connexion (à fournir séparément)
- **`GUIDE_DEPLOIEMENT_WINDOWS.md`** - Instructions complètes pour Windows
- **`README.md`** - Documentation générale de l'application

---

## 🔐 Sécurité

Les identifiants par défaut ont été **masqués** de l'interface de connexion pour la sécurité. Ils sont fournis dans un document séparé (`IDENTIFIANTS_CLIENT.md`) à remettre au client de manière sécurisée.

---

## 🪟 Installation sur Windows

Le client devra :

1. **Installer les prérequis** :
   - JDK 17+ : https://adoptium.net/
   - WiX Toolset : https://wixtoolset.org/releases/

2. **Créer l'installateur** :
   ```cmd
   jpackage --input . --name UnimaStock --main-jar unimastock-1.0.0.jar --main-class com.unimatic.unimastock.MainApp --type exe --win-dir-chooser --win-menu --win-shortcut
   ```

3. **Distribuer** :
   - L'installateur `UnimaStock-1.0.0.exe` sera créé (~80-100 MB)
   - Inclut Java Runtime (pas besoin d'installer Java séparément)
   - Installation automatique avec raccourcis

---

## ✅ Fonctionnalités incluses

### Gestion des articles
- ✅ Ajout, modification, suppression d'articles
- ✅ Recherche et filtrage
- ✅ 30 articles de test pré-chargés

### Gestion des ventes
- ✅ Création de ventes avec plusieurs articles
- ✅ Calcul automatique des totaux
- ✅ Génération automatique de factures PDF
- ✅ Mise à jour automatique du stock

### Historique des ventes
- ✅ Consultation de toutes les ventes
- ✅ Recherche par client ou téléphone
- ✅ Statistiques (nombre de ventes, montant total)
- ✅ Visualisation des détails de chaque vente
- ✅ Ouverture des factures PDF
- ✅ Impression directe des factures

### État du stock
- ✅ Vue d'ensemble du stock
- ✅ Alertes pour stock faible (< 10 unités)
- ✅ Statistiques (valeur totale, nombre d'articles)

### Sécurité
- ✅ Système d'authentification
- ✅ 3 profils utilisateurs (1 admin + 2 users)
- ✅ Logs d'activité pour l'administrateur
- ✅ Traçabilité de toutes les actions

### Design
- ✅ Interface moderne Material Design
- ✅ Logo UNIMATICA
- ✅ Couleurs et animations professionnelles
- ✅ Mode plein écran
- ✅ Responsive et optimisé

---

## 💾 Données de l'application

L'application crée automatiquement :

```
C:\StockPneumatique\
├── database\
│   └── stock.db           # Base de données SQLite
└── factures\
    ├── facture_1.pdf
    ├── facture_2.pdf
    └── ...
```

---

## 🔧 Support technique

### Première utilisation
1. Lancer l'application
2. Se connecter avec les identifiants fournis
3. Explorer les 30 articles de test
4. Créer une vente de test
5. Consulter l'historique

### En cas de problème
- Vérifier que Windows 10/11 est à jour
- Vérifier que l'application a les droits d'écriture sur `C:\StockPneumatique\`
- Consulter le guide de déploiement pour le dépannage

---

## 📋 Checklist de livraison

- [x] JAR compilé et testé
- [x] Identifiants masqués de l'interface
- [x] Documentation complète
- [x] Guide de déploiement Windows
- [x] Identifiants fournis séparément
- [ ] Test sur machine Windows propre (à faire par le client)
- [ ] Création de l'installateur Windows (à faire par le client)

---

## 📞 Contact

**UNIMATICA**  
Casablanca, Maroc  
UnimaStock v1.0.0

---

## 🎉 Prêt pour la production

L'application est complète et prête à être déployée. Le client peut maintenant créer l'installateur Windows et commencer à l'utiliser en production.

**Bonne utilisation !**
