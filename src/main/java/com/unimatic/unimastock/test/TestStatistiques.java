package com.unimatic.unimastock.test;

import com.unimatic.unimastock.util.StatistiquesFinancieres;

/**
 * Classe de test pour les statistiques financières
 */
public class TestStatistiques {
    
    public static void main(String[] args) {
        System.out.println("=== TEST DES STATISTIQUES FINANCIÈRES ===\n");
        
        try {
            StatistiquesFinancieres stats = new StatistiquesFinancieres();
            
            // Récupérer les statistiques
            StatistiquesFinancieres.StatistiquesResult result = stats.getStatistiques();
            
            // Afficher les résultats
            System.out.println("📊 RÉSULTATS DES CALCULS:");
            System.out.println("─".repeat(50));
            System.out.printf("🛒 Total des Achats:  %,.2f MAD%n", result.getTotalAchats());
            System.out.printf("💰 Total des Ventes:  %,.2f MAD%n", result.getTotalVentes());
            System.out.printf("📈 Gains/Pertes:      %,.2f MAD%n", result.getGains());
            System.out.printf("📊 Taux de Marge:     %.2f%%%n", result.getTauxMarge());
            System.out.println("─".repeat(50));
            
            // Analyse des résultats
            System.out.println("\n🔍 ANALYSE:");
            if (result.getGains() > 0) {
                System.out.println("✅ Situation bénéficiaire - L'entreprise réalise des profits");
            } else if (result.getGains() < 0) {
                System.out.println("⚠️  Situation déficitaire - L'entreprise subit des pertes");
            } else {
                System.out.println("➖ Situation équilibrée - Pas de gains ni de pertes");
            }
            
            if (result.getTauxMarge() > 20) {
                System.out.println("📈 Excellente marge bénéficiaire (> 20%)");
            } else if (result.getTauxMarge() > 10) {
                System.out.println("📊 Bonne marge bénéficiaire (10-20%)");
            } else if (result.getTauxMarge() > 0) {
                System.out.println("📉 Marge bénéficiaire faible (< 10%)");
            } else {
                System.out.println("📉 Marge négative - Révision des prix nécessaire");
            }
            
            System.out.println("\n✅ Test terminé avec succès!");
            
        } catch (Exception e) {
            System.err.println("❌ Erreur lors du test: " + e.getMessage());
            e.printStackTrace();
        }
    }
}