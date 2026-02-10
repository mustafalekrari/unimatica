-- Données de test pour UnimaStock
-- Exécuter après la création des tables

INSERT INTO article (reference, nom, categorie, quantite, prix_vente, seuil_min) VALUES
('PN-001', 'Vérin pneumatique 50mm', 'Vérins', 25, 45.50, 5),
('PN-002', 'Électrovanne 5/2', 'Électrovannes', 15, 89.00, 3),
('PN-003', 'Raccord rapide 6mm', 'Raccords', 100, 3.50, 20),
('PN-004', 'Manomètre 0-10 bar', 'Instruments', 30, 25.00, 5),
('PN-005', 'Filtre régulateur', 'Traitement air', 12, 125.00, 3),
('PN-006', 'Vérin pneumatique 100mm', 'Vérins', 18, 78.00, 5),
('PN-007', 'Distributeur 3/2', 'Distributeurs', 22, 56.50, 5),
('PN-008', 'Silencieux M5', 'Accessoires', 50, 2.80, 15),
('PN-009', 'Tube polyuréthane 8mm', 'Tubes', 200, 1.50, 50),
('PN-010', 'Ventouse plate Ø50', 'Ventouses', 8, 35.00, 3);
-- Données de test pour les achats
INSERT INTO achat (id_article, fournisseur, quantite, prix_achat, total, utilisateur) VALUES
(1, 'Fournisseur Pneumatique SA', 50, 30.00, 1500.00, 'admin'),
(2, 'Électro-Composants SARL', 30, 65.00, 1950.00, 'admin'),
(3, 'Raccords & Cie', 200, 2.50, 500.00, 'user1'),
(4, 'Instruments Maroc', 40, 18.00, 720.00, 'admin'),
(5, 'Traitement Air Pro', 20, 95.00, 1900.00, 'user1'),
(6, 'Fournisseur Pneumatique SA', 25, 55.00, 1375.00, 'admin'),
(7, 'Électro-Composants SARL', 35, 42.00, 1470.00, 'user2'),
(8, 'Accessoires Industriels', 100, 2.00, 200.00, 'user1'),
(9, 'Tubes & Flexibles', 300, 1.20, 360.00, 'admin'),
(10, 'Ventouses Spécialisées', 15, 25.00, 375.00, 'user2');
-- Modèle de facture par défaut
INSERT INTO modele_facture (
    nom, description, actif, nom_entreprise, adresse_entreprise, 
    telephone_entreprise, email_entreprise, numero_rc, numero_if, 
    afficher_logo, afficher_conditions, texte_pied_page, conditions_vente,
    couleur_principale, couleur_secondaire, police_texte, taille_police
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
    1,
    1,
    'Merci de votre confiance - UNIMATICA',
    'Conditions de vente : Paiement à 30 jours. Retard de paiement : pénalités de 1,5% par mois.',
    '#2196F3',
    '#FFFFFF',
    'Arial',
    12
);