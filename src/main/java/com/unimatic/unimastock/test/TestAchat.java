package com.unimatic.unimastock.test;

import com.unimatic.unimastock.dao.AchatDAO;
import com.unimatic.unimastock.dao.ArticleDAO;
import com.unimatic.unimastock.model.Achat;
import com.unimatic.unimastock.model.Article;

import java.sql.SQLException;
import java.util.List;

/**
 * Test pour vérifier le système d'achat
 */
public class TestAchat {
    
    public static void main(String[] args) {
        try {
            System.out.println("=== TEST SYSTÈME D'ACHAT ===");
            
            AchatDAO achatDAO = new AchatDAO();
            ArticleDAO articleDAO = new ArticleDAO();
            
            // Vérifier les articles existants
            List<Article> articles = articleDAO.findAll();
            System.out.println("Nombre d'articles disponibles: " + articles.size());
            
            if (articles.isEmpty()) {
                System.out.println("❌ Aucun article trouvé dans la base de données");
                return;
            }
            
            // Prendre le premier article pour le test
            Article article = articles.get(0);
            System.out.println("Article sélectionné: " + article.getReference() + " - " + article.getNom());
            System.out.println("Stock actuel: " + article.getQuantite());
            
            // Créer un achat de test
            Achat achat = new Achat(
                article.getId(),
                "Fournisseur Test",
                10,
                25.50,
                "admin"
            );
            
            System.out.println("\nCréation d'un achat:");
            System.out.println("  Article: " + article.getNom());
            System.out.println("  Fournisseur: " + achat.getFournisseur());
            System.out.println("  Quantité: " + achat.getQuantite());
            System.out.println("  Prix unitaire: " + achat.getPrixAchat() + " DH");
            System.out.println("  Total: " + achat.getTotal() + " DH");
            
            // Sauvegarder l'achat
            achatDAO.create(achat);
            System.out.println("✅ Achat sauvegardé avec ID: " + achat.getId());
            
            // Mettre à jour le stock
            int ancienStock = article.getQuantite();
            article.setQuantite(article.getQuantite() + achat.getQuantite());
            articleDAO.update(article);
            System.out.println("✅ Stock mis à jour: " + ancienStock + " → " + article.getQuantite());
            
            // Vérifier que l'achat est bien enregistré
            List<Achat> achats = achatDAO.findAll();
            System.out.println("\nNombre d'achats dans la base: " + achats.size());
            
            if (!achats.isEmpty()) {
                Achat dernierAchat = achats.get(0);
                System.out.println("Dernier achat:");
                System.out.println("  ID: " + dernierAchat.getId());
                System.out.println("  Article: " + dernierAchat.getNomArticle());
                System.out.println("  Référence: " + dernierAchat.getReferenceArticle());
                System.out.println("  Fournisseur: " + dernierAchat.getFournisseur());
                System.out.println("  Quantité: " + dernierAchat.getQuantite());
                System.out.println("  Prix: " + dernierAchat.getPrixAchat() + " DH");
                System.out.println("  Total: " + dernierAchat.getTotal() + " DH");
                System.out.println("  Date: " + dernierAchat.getDateAchat());
                System.out.println("  Utilisateur: " + dernierAchat.getUtilisateur());
            }
            
            // Statistiques
            double totalAchats = achatDAO.getTotalAchats();
            int nombreAchats = achatDAO.getCountAchats();
            
            System.out.println("\nStatistiques:");
            System.out.println("  Nombre total d'achats: " + nombreAchats);
            System.out.println("  Montant total des achats: " + totalAchats + " DH");
            
            System.out.println("\n✅ Test terminé avec succès !");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur SQL: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}