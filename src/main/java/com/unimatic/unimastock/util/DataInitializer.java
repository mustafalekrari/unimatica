package com.unimatic.unimastock.util;

import com.unimatic.unimastock.dao.ArticleDAO;
import com.unimatic.unimastock.model.Article;

import java.sql.SQLException;

/**
 * Utilitaire pour initialiser des données de test
 */
public class DataInitializer {
    
    public static void initializeSampleData() {
        ArticleDAO articleDAO = new ArticleDAO();
        
        try {
            // Vérifier si des articles existent déjà
            if (!articleDAO.findAll().isEmpty()) {
                System.out.println("Des articles existent déjà dans la base");
                return;
            }
            
            // Créer 30 articles de test variés
            Article[] articles = {
                // Vérins (5)
                new Article("PN-001", "Vérin pneumatique 50mm", "Vérins", 25, 45.50, 5),
                new Article("PN-006", "Vérin pneumatique 100mm", "Vérins", 18, 78.00, 5),
                new Article("PN-011", "Vérin pneumatique 150mm", "Vérins", 12, 95.00, 3),
                new Article("PN-012", "Vérin double effet 80mm", "Vérins", 20, 68.50, 5),
                new Article("PN-013", "Vérin compact 40mm", "Vérins", 30, 38.00, 8),
                
                // Électrovannes (5)
                new Article("PN-002", "Électrovanne 5/2", "Électrovannes", 15, 89.00, 3),
                new Article("PN-014", "Électrovanne 3/2", "Électrovannes", 22, 75.00, 5),
                new Article("PN-015", "Électrovanne 5/3", "Électrovannes", 10, 125.00, 3),
                new Article("PN-016", "Électrovanne bistable", "Électrovannes", 8, 145.00, 2),
                new Article("PN-017", "Électrovanne miniature", "Électrovannes", 25, 55.00, 5),
                
                // Raccords (5)
                new Article("PN-003", "Raccord rapide 6mm", "Raccords", 100, 3.50, 20),
                new Article("PN-018", "Raccord rapide 8mm", "Raccords", 80, 4.20, 15),
                new Article("PN-019", "Raccord rapide 10mm", "Raccords", 60, 5.50, 15),
                new Article("PN-020", "Raccord coudé 6mm", "Raccords", 70, 4.80, 15),
                new Article("PN-021", "Raccord en T 8mm", "Raccords", 50, 6.20, 10),
                
                // Instruments (5)
                new Article("PN-004", "Manomètre 0-10 bar", "Instruments", 30, 25.00, 5),
                new Article("PN-022", "Manomètre 0-16 bar", "Instruments", 25, 32.00, 5),
                new Article("PN-023", "Pressostat électronique", "Instruments", 12, 85.00, 3),
                new Article("PN-024", "Débitmètre", "Instruments", 8, 125.00, 2),
                new Article("PN-025", "Capteur de pression", "Instruments", 15, 95.00, 3),
                
                // Traitement air (3)
                new Article("PN-005", "Filtre régulateur", "Traitement air", 12, 125.00, 3),
                new Article("PN-026", "Filtre à air", "Traitement air", 20, 45.00, 5),
                new Article("PN-027", "Lubrificateur", "Traitement air", 15, 68.00, 3),
                
                // Distributeurs (2)
                new Article("PN-007", "Distributeur 3/2", "Distributeurs", 22, 56.50, 5),
                new Article("PN-028", "Distributeur 5/2", "Distributeurs", 18, 72.00, 4),
                
                // Accessoires (3)
                new Article("PN-008", "Silencieux M5", "Accessoires", 50, 2.80, 15),
                new Article("PN-029", "Silencieux M7", "Accessoires", 40, 3.50, 12),
                new Article("PN-030", "Support de fixation", "Accessoires", 60, 8.50, 15),
                
                // Tubes (1)
                new Article("PN-009", "Tube polyuréthane 8mm", "Tubes", 200, 1.50, 50),
                
                // Ventouses (1)
                new Article("PN-010", "Ventouse plate Ø50", "Ventouses", 8, 35.00, 3)
            };
            
            for (Article article : articles) {
                articleDAO.create(article);
            }
            
            System.out.println("✓ " + articles.length + " articles de test initialisés avec succès");
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'initialisation des données: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
