# 📦 Guide de Déploiement Windows - UnimaStock

## ✅ Étape A - Sur macOS (DÉJÀ FAIT)

Vous avez déjà installé et configuré :
- ✅ **JDK 23** (Amazon Corretto)
- ✅ **Maven 3.9.12**
- ✅ **JavaFX** (via Maven)
- ✅ **SQLite** (via Maven)
- ✅ **Application développée et testée**

## 📦 Étape B - Générer le JAR sur macOS

### 1. Nettoyer et compiler le projet

```bash
cd ~/Desktop/unimatica
mvn clean package
```

Cela va créer un JAR dans `target/unimastock-1.0.0.jar`

### 2. Créer un JAR exécutable avec toutes les dépendances

Ajoutons d'abord le plugin Maven Shade pour créer un JAR "fat" (avec toutes les dépendances) :

```bash
# Le JAR sera créé dans target/unimastock-1.0.0-shaded.jar
```

### 3. Tester le JAR localement (optionnel)

```bash
java -jar target/unimastock-1.0.0.jar
```

### 4. Copier le JAR pour Windows

Le JAR est maintenant prêt à être transféré sur Windows :
- Fichier : `target/unimastock-1.0.0.jar`
- Taille : ~15-20 MB (avec toutes les dépendances)

## 🪟 Étape C - Sur Windows (Machine de production)

### Prérequis Windows

1. **Installer JDK 17 ou supérieur**
   - Télécharger : https://adoptium.net/
   - Choisir : Eclipse Temurin JDK 17 (LTS)
   - Installer avec les options par défaut
   - Vérifier : `java -version`

2. **Installer WiX Toolset** (pour créer l'installateur .exe)
   - Télécharger : https://wixtoolset.org/releases/
   - Version : WiX 3.11 ou supérieur
   - Installer avec les options par défaut

3. **Installer Maven** (optionnel, si vous voulez recompiler)
   - Télécharger : https://maven.apache.org/download.cgi
   - Extraire dans `C:\Program Files\Maven`
   - Ajouter au PATH

### Méthode 1 : Utiliser jpackage (Recommandé)

```cmd
# 1. Créer le dossier de travail
mkdir C:\UnimaStock-Build
cd C:\UnimaStock-Build

# 2. Copier le JAR depuis macOS
# (via USB, réseau, ou cloud)

# 3. Créer l'installateur Windows
jpackage ^
  --input . ^
  --name UnimaStock ^
  --main-jar unimastock-1.0.0.jar ^
  --main-class com.unimatic.unimastock.MainApp ^
  --type exe ^
  --icon icon.ico ^
  --app-version 1.0.0 ^
  --vendor "UNIMATICA" ^
  --description "Gestion de Stock et Facturation" ^
  --win-dir-chooser ^
  --win-menu ^
  --win-shortcut
```

### Méthode 2 : Utiliser Maven sur Windows

Si vous avez Maven installé sur Windows :

```cmd
# 1. Copier tout le projet sur Windows
# 2. Ouvrir CMD dans le dossier du projet
cd C:\UnimaStock

# 3. Compiler et packager
mvn clean package

# 4. Créer l'installateur
mvn jpackage:jpackage
```

## 📋 Configuration du pom.xml pour jpackage

Ajoutez ce plugin dans votre `pom.xml` :

```xml
<plugin>
    <groupId>org.panteleyev</groupId>
    <artifactId>jpackage-maven-plugin</artifactId>
    <version>1.6.0</version>
    <configuration>
        <name>UnimaStock</name>
        <appVersion>1.0.0</appVersion>
        <vendor>UNIMATICA</vendor>
        <destination>target/dist</destination>
        <module>com.unimatic.unimastock/com.unimatic.unimastock.MainApp</module>
        <runtimeImage>target/image</runtimeImage>
        <javaOptions>
            <option>-Dfile.encoding=UTF-8</option>
        </javaOptions>
        <winDirChooser>true</winDirChooser>
        <winMenu>true</winMenu>
        <winShortcut>true</winShortcut>
    </configuration>
</plugin>
```

## 🎯 Résultat attendu

Après l'exécution, vous obtiendrez :

### Sur Windows
- **Fichier** : `UnimaStock-1.0.0.exe` (installateur)
- **Taille** : ~80-100 MB (inclut Java Runtime)
- **Emplacement** : `target/dist/` ou dossier de sortie

### Fonctionnalités de l'installateur
- ✅ Installation dans `C:\Program Files\UnimaStock`
- ✅ Raccourci sur le bureau
- ✅ Entrée dans le menu Démarrer
- ✅ Java Runtime inclus (pas besoin d'installer Java)
- ✅ Désinstallation via Panneau de configuration

## 📁 Structure de l'application installée

```
C:\Program Files\UnimaStock\
├── UnimaStock.exe          # Exécutable principal
├── app\
│   └── unimastock-1.0.0.jar
├── runtime\                # Java Runtime inclus
│   └── ...
└── ...
```

## 🗂️ Données de l'application

Les données seront stockées dans :
```
C:\StockPneumatique\
├── database\
│   └── stock.db           # Base de données SQLite
└── factures\
    ├── facture_1.pdf
    ├── facture_2.pdf
    └── ...
```

## 🚀 Étapes simplifiées

### Sur macOS (maintenant)
```bash
cd ~/Desktop/unimatica
mvn clean package
# Le JAR est dans target/unimastock-1.0.0.jar
```

### Transférer sur Windows
- Copier `target/unimastock-1.0.0.jar` sur une clé USB
- Ou utiliser Google Drive, Dropbox, etc.

### Sur Windows
```cmd
# Installer JDK 17
# Installer WiX Toolset

# Créer l'installateur
jpackage --input . --name UnimaStock --main-jar unimastock-1.0.0.jar --main-class com.unimatic.unimastock.MainApp --type exe --win-dir-chooser --win-menu --win-shortcut
```

## 🎨 Créer une icône (optionnel)

Pour avoir une belle icône Windows :

1. Créer une image PNG 256x256 avec le logo UNIMATICA
2. Convertir en .ico : https://convertio.co/png-ico/
3. Nommer : `icon.ico`
4. Placer dans le dossier avec le JAR
5. Ajouter `--icon icon.ico` à la commande jpackage

## ⚠️ Notes importantes

### Compatibilité
- L'installateur créé sur Windows 10 fonctionne sur Windows 10/11
- Nécessite Windows 10 version 1809 ou supérieur

### Taille
- **JAR seul** : ~15-20 MB
- **Installateur avec JRE** : ~80-100 MB
- **Application installée** : ~150-200 MB

### Première exécution
Au premier lancement, l'application va :
1. Créer `C:\StockPneumatique\database\`
2. Créer `C:\StockPneumatique\factures\`
3. Initialiser la base de données
4. Créer les 3 utilisateurs par défaut
5. Créer 30 articles de test

## 🔧 Dépannage

### Erreur "module not found"
```cmd
# Utiliser --type app-image d'abord pour tester
jpackage --input . --name UnimaStock --main-jar unimastock-1.0.0.jar --main-class com.unimatic.unimastock.MainApp --type app-image
```

### Erreur "WiX not found"
- Vérifier que WiX est installé
- Ajouter au PATH : `C:\Program Files (x86)\WiX Toolset v3.11\bin`

### JAR ne démarre pas
```cmd
# Tester le JAR directement
java -jar unimastock-1.0.0.jar

# Vérifier les dépendances
jar tf unimastock-1.0.0.jar | findstr javafx
```

## 📞 Support

Si vous rencontrez des problèmes :
1. Vérifier que Java 17+ est installé
2. Vérifier que WiX est installé (pour .exe)
3. Tester le JAR avant de créer l'installateur
4. Consulter les logs dans `target/`

## ✅ Checklist finale

Avant de distribuer l'installateur :

- [ ] Tester l'installation sur une machine Windows propre
- [ ] Vérifier que l'application démarre
- [ ] Tester la connexion (admin/admin123)
- [ ] Créer un article de test
- [ ] Créer une vente de test
- [ ] Générer une facture PDF
- [ ] Tester l'impression
- [ ] Vérifier les logs admin
- [ ] Tester la déconnexion
- [ ] Vérifier la désinstallation

## 🎉 Prêt pour la production !

Une fois tous les tests validés, vous pouvez distribuer `UnimaStock-1.0.0.exe` à vos utilisateurs !
