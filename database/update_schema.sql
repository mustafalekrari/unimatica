-- Script de mise à jour du schéma pour ajouter les statistiques financières
-- À exécuter si la table 'achat' n'existe pas encore

-- Vérifier et créer la table des achats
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

-- Créer les index pour optimiser les performances
CREATE INDEX IF NOT EXISTS idx_achat_date ON achat(date_achat);
CREATE INDEX IF NOT EXISTS idx_achat_article ON achat(id_article);
CREATE INDEX IF NOT EXISTS idx_achat_fournisseur ON achat(fournisseur);

-- Insérer des données de test si la table est vide
INSERT OR IGNORE INTO achat (id_article, fournisseur, quantite, prix_achat, total, utilisateur) 
SELECT 1, 'Fournisseur Pneumatique SA', 50, 30.00, 1500.00, 'admin'
WHERE NOT EXISTS (SELECT 1 FROM achat LIMIT 1);

INSERT OR IGNORE INTO achat (id_article, fournisseur, quantite, prix_achat, total, utilisateur) 
SELECT 2, 'Électro-Composants SARL', 30, 65.00, 1950.00, 'admin'
WHERE NOT EXISTS (SELECT 1 FROM achat WHERE id = 2);

INSERT OR IGNORE INTO achat (id_article, fournisseur, quantite, prix_achat, total, utilisateur) 
SELECT 3, 'Raccords & Cie', 200, 2.50, 500.00, 'user1'
WHERE NOT EXISTS (SELECT 1 FROM achat WHERE id = 3);

INSERT OR IGNORE INTO achat (id_article, fournisseur, quantite, prix_achat, total, utilisateur) 
SELECT 4, 'Instruments Maroc', 40, 18.00, 720.00, 'admin'
WHERE NOT EXISTS (SELECT 1 FROM achat WHERE id = 4);

INSERT OR IGNORE INTO achat (id_article, fournisseur, quantite, prix_achat, total, utilisateur) 
SELECT 5, 'Traitement Air Pro', 20, 95.00, 1900.00, 'user1'
WHERE NOT EXISTS (SELECT 1 FROM achat WHERE id = 5);

-- Afficher un message de confirmation
SELECT 'Mise à jour du schéma terminée avec succès!' as message;