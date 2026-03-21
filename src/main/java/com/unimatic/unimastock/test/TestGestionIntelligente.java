package com.unimatic.unimastock.test;

import com.unimatic.unimastock.dao.ArticleDAO;
import com.unimatic.unimastock.model.Article;
import com.unimatic.unimastock.util.AlerteStock;
import com.unimatic.unimastock.util.PredictionVentes;
import com.unimatic.unimastock.util.RecommandationReapprovisionnement;

import java.sql.SQLException;
import java.util.List;

/**
 * Classe de test pour la gestion intelligente
 */
public class TestGestionIntelligente {
    
    public static void main(String[] args) {
        System.out.println("=== TEST GESTION INTELLIGENTE ===\n");
        
        try {
            // Test 1: Charger les articles
            System.out.println("1. Test chargement des articles...");
            ArticleDAO articleDAO = new ArticleDAO();
            List<Article> articles = articleDAO.findAll();
            System.out.println("   ✓ " + articles.size() + " articles trouvés");
            
            if (articles.isEmpty()) {
                System.out.println("   ⚠️ ATTENTION: Aucun article dans la base de données !");
                System.out.println("   → Créez des articles dans le module Articles");
                return;
            }
            
            // Afficher quelques articles
            System.out.println("\n   Articles:");
            for (int i = 0; i < Math.min(3, articles.size()); i++) {
                Article a = articles.get(i);
                System.out.println("   - " + a.getReference() + " | " + a.getNom() + " | Stock: " + a.getQuantite());
            }
            
            // Test 2: Prédictions
            System.out.println("\n2. Test prédictions de ventes...");
            List<PredictionVentes.ResultatPrediction> predictions = 
                PredictionVentes.calculerToutesPredictions();
            System.out.println("   ✓ " + predictions.size() + " prédictions générées");
            
            if (!predictions.isEmpty()) {
                PredictionVentes.ResultatPrediction pred = predictions.get(0);
                System.out.println("   Exemple: " + pred.getReference() + " | " + pred.getNom());
                System.out.println("   - Moy/jour: " + pred.getMoyenneVentesJour());
                System.out.println("   - Jours avant rupture: " + pred.getJoursAvantRupture());
                System.out.println("   - Tendance: " + pred.getTendance());
            }
            
            // Test 3: Alertes
            System.out.println("\n3. Test alertes de stock...");
            List<AlerteStock.Alerte> alertes = AlerteStock.genererAlertes();
            System.out.println("   ✓ " + alertes.size() + " alertes générées");
            
            AlerteStock.AlerteStats stats = AlerteStock.getStatistiques();
            System.out.println("   - Critiques: " + stats.getCritique());
            System.out.println("   - Urgentes: " + stats.getUrgent());
            System.out.println("   - Attention: " + stats.getAttention());
            
            if (!alertes.isEmpty()) {
                System.out.println("\n   Exemples d'alertes:");
                for (int i = 0; i < Math.min(3, alertes.size()); i++) {
                    AlerteStock.Alerte alerte = alertes.get(i);
                    System.out.println("   - " + alerte.getReference() + " | " + 
                                     alerte.getNiveau().getLibelle() + " | " + 
                                     alerte.getMessage());
                }
            }
            
            // Test 4: Recommandations
            System.out.println("\n4. Test recommandations de réapprovisionnement...");
            List<RecommandationReapprovisionnement.Recommandation> recommandations = 
                RecommandationReapprovisionnement.genererRecommandations();
            System.out.println("   ✓ " + recommandations.size() + " recommandations générées");
            
            if (!recommandations.isEmpty()) {
                System.out.println("\n   Exemples de recommandations:");
                for (int i = 0; i < Math.min(3, recommandations.size()); i++) {
                    RecommandationReapprovisionnement.Recommandation reco = recommandations.get(i);
                    System.out.println("   - " + reco.getReference() + " | " + 
                                     reco.getPriorite().getLibelle() + " | " +
                                     "Qté: " + reco.getQuantiteRecommandee());
                }
            }
            
            System.out.println("\n=== TOUS LES TESTS RÉUSSIS ✓ ===");
            
        } catch (SQLException e) {
            System.err.println("✗ ERREUR SQL: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("✗ ERREUR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
