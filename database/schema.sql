-- Base de données SQLite UnimaStock pour Unimatic
-- Fichier: C:/StockPneumatique/database/stock.db

-- Table des articles
CREATE TABLE IF NOT EXISTS article (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    reference TEXT UNIQUE NOT NULL,
    nom TEXT NOT NULL,
    categorie TEXT,
    quantite INTEGER DEFAULT 0,
    prix_vente REAL NOT NULL,
    seuil_min INTEGER DEFAULT 5,
    date_creation TEXT DEFAULT CURRENT_TIMESTAMP,
    date_modification TEXT DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_reference ON article(reference);
CREATE INDEX IF NOT EXISTS idx_categorie ON article(categorie);

-- Table des ventes
CREATE TABLE IF NOT EXISTS vente (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nom_client TEXT NOT NULL,
    telephone TEXT NOT NULL,
    adresse TEXT,
    date_vente TEXT DEFAULT CURRENT_TIMESTAMP,
    total REAL NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_date ON vente(date_vente);
CREATE INDEX IF NOT EXISTS idx_client ON vente(nom_client);

-- Table des lignes de vente
CREATE TABLE IF NOT EXISTS ligne_vente (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_vente INTEGER NOT NULL,
    id_article INTEGER NOT NULL,
    quantite INTEGER NOT NULL,
    prix REAL NOT NULL,
    tva REAL DEFAULT 20.0,
    FOREIGN KEY (id_vente) REFERENCES vente(id) ON DELETE CASCADE,
    FOREIGN KEY (id_article) REFERENCES article(id) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_vente ON ligne_vente(id_vente);
CREATE INDEX IF NOT EXISTS idx_article ON ligne_vente(id_article);

-- Table des utilisateurs (3 profils fixes)
CREATE TABLE IF NOT EXISTS utilisateur (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    nom_complet TEXT NOT NULL,
    role TEXT NOT NULL CHECK(role IN ('ADMIN', 'USER')),
    actif INTEGER DEFAULT 1
);

-- Table des logs d'activité (visible uniquement par admin)
CREATE TABLE IF NOT EXISTS log_activite (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    date_action TEXT DEFAULT (datetime('now')),
    utilisateur TEXT NOT NULL,
    action TEXT NOT NULL,
    module TEXT NOT NULL,
    details TEXT,
    reference_id INTEGER
);

CREATE INDEX IF NOT EXISTS idx_log_date ON log_activite(date_action);
CREATE INDEX IF NOT EXISTS idx_log_user ON log_activite(utilisateur);
CREATE INDEX IF NOT EXISTS idx_log_module ON log_activite(module);

-- Table des achats
CREATE TABLE IF NOT EXISTS achat (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    id_article INTEGER NOT NULL,
    fournisseur TEXT NOT NULL,
    quantite INTEGER NOT NULL,
    prix_achat REAL NOT NULL,
    total REAL NOT NULL,
    utilisateur TEXT NOT NULL,
    date_achat TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_article) REFERENCES article(id) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_achat_date ON achat(date_achat);
CREATE INDEX IF NOT EXISTS idx_achat_article ON achat(id_article);
CREATE INDEX IF NOT EXISTS idx_achat_fournisseur ON achat(fournisseur);

-- Table des modèles de factures personnalisables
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
);

CREATE INDEX IF NOT EXISTS idx_modele_facture_actif ON modele_facture(actif);

-- Insertion des 3 utilisateurs fixes
-- Mots de passe en clair pour simplicité (à hasher en production)
INSERT INTO utilisateur (username, password, nom_complet, role) VALUES
('admin', 'admin123', 'Administrateur', 'ADMIN'),
('user1', 'user123', 'Utilisateur 1', 'USER'),
('user2', 'user123', 'Utilisateur 2', 'USER');

-- Données de test (optionnel)
INSERT INTO article (reference, nom, categorie, quantite, prix_vente, seuil_min) VALUES
('PN-001', 'Vérin pneumatique 50mm', 'Vérins', 25, 45.50, 5),
('PN-002', 'Électrovanne 5/2', 'Électrovannes', 15, 89.00, 3),
('PN-003', 'Raccord rapide 6mm', 'Raccords', 100, 3.50, 20),
('PN-004', 'Manomètre 0-10 bar', 'Instruments', 30, 25.00, 5),
('PN-005', 'Filtre régulateur', 'Traitement air', 12, 125.00, 3);
