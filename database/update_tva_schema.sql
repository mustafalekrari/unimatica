-- Mise à jour du schéma pour ajouter la colonne TVA
-- Exécuter ce script pour mettre à jour la base de données existante

-- Ajouter la colonne TVA à la table ligne_vente si elle n'existe pas
ALTER TABLE ligne_vente ADD COLUMN tva REAL DEFAULT 20.0;

-- Mettre à jour toutes les lignes existantes avec TVA 20%
UPDATE ligne_vente SET tva = 20.0 WHERE tva IS NULL;