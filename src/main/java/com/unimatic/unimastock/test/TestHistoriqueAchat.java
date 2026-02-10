package com.unimatic.unimastock.test;

import com.unimatic.unimastock.dao.AchatDAO;
import com.unimatic.unimastock.model.Achat;

import java.sql.SQLException;
import java.util.List;

/**
 * Test pour vérifier l'historique des achats
 */
public class TestHistoriqueAchat {
    
    public static void main(String[] args) {
        try {
            System.out.println("=== TEST HISTORIQUE DES ACHATS ===");
            
            AchatDAO achatDAO = new AchatDAO();
            
            // Récupérer tous les achats
            List<Achat> achats = achatDAO.findAll();
            System.out.println("Nombre d'achats trouvés: " + achats.size());
            
            if (achats.isEmpty()) {
                System.out.println("❌ Aucun achat trouvé dans l'historique");
                return;
            }
            
            System.out.println("\n📋 LISTE DES ACHATS:");
            System.out.println("─".repeat(100));
            System.out.printf("%-5s %-15s %-25s %-20s %-8s %-12s %-12s %-10s%n",
                "ID", "Référence", "Article", "Fournisseur", "Qté", "Prix Unit.", "Total", "Utilisateur");
            System.out.println("─".repeat(100));
            
            for (Achat achat : achats) {
                System.out.printf("%-5d %-15s %-25s %-20s %-8d %-12.2f %-12.2f %-10s%n",
                    achat.getId(),
                    achat.getReferenceArticle() != null ? achat.getReferenceArticle() : "N/A",
                    achat.getNomArticle() != null ? achat.getNomArticle() : "N/A",
                    achat.getFournisseur(),
                    achat.getQuantite(),
                    achat.getPrixAchat(),
                    achat.getTotal(),
                    achat.getUtilisateur());
            }
            
            System.out.println("─".repeat(100));
            
            // Statistiques
            double totalAchats = achatDAO.getTotalAchats();
            int nombreAchats = achatDAO.getCountAchats();
            
            System.out.println("\n📊 STATISTIQUES:");
            System.out.println("  Nombre total d'achats: " + nombreAchats);
            System.out.println("  Montant total: " + String.format("%.2f DH", totalAchats));
            System.out.println("  Montant moyen par achat: " + String.format("%.2f DH", totalAchats / nombreAchats));
            
            // Test de recherche
            System.out.println("\n🔍 TEST DE RECHERCHE:");
            List<Achat> achatsPN = achatDAO.search("PN");
            System.out.println("  Achats contenant 'PN': " + achatsPN.size());
            
            List<Achat> achatsFournisseur = achatDAO.search("Test");
            System.out.println("  Achats du fournisseur 'Test': " + achatsFournisseur.size());
            
            System.out.println("\n✅ Test de l'historique terminé avec succès !");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur SQL: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}