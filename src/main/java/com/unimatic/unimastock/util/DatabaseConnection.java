package com.unimatic.unimastock.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Gestionnaire de connexion à la base de données SQLite
 */
public class DatabaseConnection {
    
    private static DatabaseConnection instance;
    private Connection connection;
    private String url;
    private static final String DB_PATH = "database/";
    private static final String DB_FILE = "stock.db";
    
    private DatabaseConnection() {
        initializeDatabase();
        loadProperties();
    }
    
    private void initializeDatabase() {
        try {
            // Créer les dossiers nécessaires
            Path dbPath = Paths.get(DB_PATH);
            Path facturesPath = Paths.get("factures/");
            
            if (!Files.exists(dbPath)) {
                Files.createDirectories(dbPath);
                System.out.println("Dossier database créé : " + DB_PATH);
            }
            
            if (!Files.exists(facturesPath)) {
                Files.createDirectories(facturesPath);
                System.out.println("Dossier factures créé : factures/");
            }
            
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la création des dossiers", e);
        }
    }
    
    private void loadProperties() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("database.properties")) {
            if (input == null) {
                throw new RuntimeException("Fichier database.properties introuvable");
            }
            props.load(input);
            this.url = props.getProperty("db.url");
            
            // Charger le driver SQLite
            Class.forName(props.getProperty("db.driver"));
            
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Erreur lors du chargement de la configuration", e);
        }
    }
    
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }
    
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url);
            createTablesIfNotExist();
        }
        return connection;
    }
    
    private void createTablesIfNotExist() throws SQLException {
        String createArticleTable = """
            CREATE TABLE IF NOT EXISTS article (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                reference TEXT UNIQUE NOT NULL,
                nom TEXT NOT NULL,
                categorie TEXT,
                quantite INTEGER DEFAULT 0,
                prix_vente REAL NOT NULL,
                prix_achat REAL DEFAULT 0,
                fournisseur TEXT DEFAULT '',
                seuil_min INTEGER DEFAULT 5,
                date_creation TEXT DEFAULT (datetime('now')),
                date_modification TEXT DEFAULT (datetime('now'))
            )
        """;
        
        String createVenteTable = """
            CREATE TABLE IF NOT EXISTS vente (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom_client TEXT NOT NULL,
                telephone TEXT NOT NULL,
                adresse TEXT,
                date_vente TEXT DEFAULT (datetime('now')),
                total REAL NOT NULL
            )
        """;
        
        String createLigneVenteTable = """
            CREATE TABLE IF NOT EXISTS ligne_vente (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_vente INTEGER NOT NULL,
                id_article INTEGER NOT NULL,
                quantite INTEGER NOT NULL,
                prix REAL NOT NULL,
                FOREIGN KEY (id_vente) REFERENCES vente(id) ON DELETE CASCADE,
                FOREIGN KEY (id_article) REFERENCES article(id) ON DELETE RESTRICT
            )
        """;
        
        String createUtilisateurTable = """
            CREATE TABLE IF NOT EXISTS utilisateur (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                nom_complet TEXT NOT NULL,
                role TEXT NOT NULL CHECK(role IN ('ADMIN', 'USER')),
                actif INTEGER DEFAULT 1
            )
        """;
        
        String createLogActiviteTable = """
            CREATE TABLE IF NOT EXISTS log_activite (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date_action TEXT DEFAULT (datetime('now')),
                utilisateur TEXT NOT NULL,
                action TEXT NOT NULL,
                module TEXT NOT NULL,
                details TEXT,
                reference_id INTEGER
            )
        """;
        
        String createAchatTable = """
            CREATE TABLE IF NOT EXISTS achat (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_article INTEGER NOT NULL,
                fournisseur TEXT NOT NULL,
                quantite INTEGER NOT NULL,
                prix_achat REAL NOT NULL,
                total REAL NOT NULL,
                date_achat TEXT DEFAULT (datetime('now')),
                utilisateur TEXT NOT NULL,
                FOREIGN KEY (id_article) REFERENCES article(id) ON DELETE CASCADE
            )
        """;
        
        String createModeleFactureTable = """
            CREATE TABLE IF NOT EXISTS modele_facture (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                description TEXT,
                actif INTEGER DEFAULT 0,
                
                -- Informations entreprise
                nom_entreprise TEXT,
                adresse_entreprise TEXT,
                telephone_entreprise TEXT,
                email_entreprise TEXT,
                logo_path TEXT,
                
                -- Informations légales
                numero_rc TEXT,
                numero_if TEXT,
                numero_cnss TEXT,
                numero_patente TEXT,
                numero_tva TEXT,
                
                -- Champs personnalisés (JSON)
                champs_personnalises TEXT,
                
                -- Options d'affichage
                afficher_logo INTEGER DEFAULT 1,
                afficher_qrcode INTEGER DEFAULT 0,
                afficher_conditions INTEGER DEFAULT 1,
                
                -- Textes personnalisés
                texte_pied_page TEXT,
                conditions_vente TEXT,
                
                -- Mise en forme
                couleur_principale TEXT DEFAULT '#2196F3',
                couleur_secondaire TEXT DEFAULT '#FFFFFF',
                police_texte TEXT DEFAULT 'Arial',
                taille_police INTEGER DEFAULT 12,
                
                -- Métadonnées
                date_creation TEXT DEFAULT CURRENT_TIMESTAMP,
                date_modification TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """;
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createArticleTable);
            stmt.execute(createVenteTable);
            stmt.execute(createLigneVenteTable);
            stmt.execute(createUtilisateurTable);
            stmt.execute(createLogActiviteTable);
            stmt.execute(createAchatTable);
            stmt.execute(createModeleFactureTable);
            
            // Ajouter les colonnes prix_achat et fournisseur si elles n'existent pas
            try {
                stmt.execute("ALTER TABLE article ADD COLUMN prix_achat REAL DEFAULT 0");
                System.out.println("✓ Colonne prix_achat ajoutée");
            } catch (SQLException e) {
                // La colonne existe déjà
            }
            
            try {
                stmt.execute("ALTER TABLE article ADD COLUMN fournisseur TEXT DEFAULT ''");
                System.out.println("✓ Colonne fournisseur ajoutée");
            } catch (SQLException e) {
                // La colonne existe déjà
            }
            
            // Créer les index
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_reference ON article(reference)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_categorie ON article(categorie)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_date ON vente(date_vente)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_client ON vente(nom_client)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_vente ON ligne_vente(id_vente)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_article ON ligne_vente(id_article)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_log_date ON log_activite(date_action)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_log_user ON log_activite(utilisateur)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_log_module ON log_activite(module)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_achat_article ON achat(id_article)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_achat_date ON achat(date_achat)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_modele_facture_actif ON modele_facture(actif)");
            
            // Insérer les utilisateurs par défaut si la table est vide
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM utilisateur");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO utilisateur (username, password, nom_complet, role) VALUES " +
                           "('admin', 'admin123', 'Administrateur', 'ADMIN'), " +
                           "('user1', 'user123', 'Utilisateur 1', 'USER'), " +
                           "('user2', 'user123', 'Utilisateur 2', 'USER')");
                System.out.println("✓ Utilisateurs par défaut créés");
            }
            
            // Insérer un modèle de facture par défaut si la table est vide
            var rsModele = stmt.executeQuery("SELECT COUNT(*) FROM modele_facture");
            if (rsModele.next() && rsModele.getInt(1) == 0) {
                stmt.execute("""
                    INSERT INTO modele_facture (
                        nom, description, actif, nom_entreprise, adresse_entreprise, 
                        telephone_entreprise, email_entreprise, numero_rc, numero_if,
                        texte_pied_page, conditions_vente, couleur_principale, couleur_secondaire,
                        police_texte, taille_police, afficher_logo, afficher_qrcode, afficher_conditions
                    ) VALUES (
                        'Modèle Standard UNIMATICA',
                        'Modèle de facture standard pour UNIMATICA',
                        1,
                        'UNIMATICA',
                        'Casablanca, Maroc',
                        '+212 XXX XXX XXX',
                        'contact@unimatica.ma',
                        'RC XXXXXX',
                        'IF XXXXXXXX',
                        'Merci de votre confiance - UNIMATICA',
                        'Conditions de vente : Paiement à 30 jours. Retard de paiement : pénalités de 1,5% par mois.',
                        '#2196F3',
                        '#FFFFFF',
                        'Arial',
                        12,
                        1,
                        0,
                        1
                    )
                """);
                System.out.println("✓ Modèle de facture par défaut créé");
            }
            
            System.out.println("✓ Tables créées avec succès");
        }
    }
    
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
