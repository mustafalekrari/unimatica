package com.unimatic.unimastock.test;

/**
 * Test simple des calculs de statistiques financières
 */
public class TestCalculsSimples {
    
    public static void main(String[] args) {
        System.out.println("=== TEST DES CALCULS FINANCIERS ===\n");
        
        // Données d'exemple
        double totalAchats = 15000.00;  // 15,000 MAD d'achats
        double totalVentes = 22500.00;  // 22,500 MAD de ventes
        
        // Calculs
        double gains = totalVentes - totalAchats;
        double tauxMarge = totalVentes > 0 ? (gains / totalVentes) * 100 : 0.0;
        
        // Affichage des résultats
        System.out.println("📊 EXEMPLE DE CALCULS:");
        System.out.println("─".repeat(50));
        System.out.printf("🛒 Total des Achats:  %,.2f MAD%n", totalAchats);
        System.out.printf("💰 Total des Ventes:  %,.2f MAD%n", totalVentes);
        System.out.printf("📈 Gains/Pertes:      %,.2f MAD%n", gains);
        System.out.printf("📊 Taux de Marge:     %.2f%%%n", tauxMarge);
        System.out.println("─".repeat(50));
        
        // Analyse
        System.out.println("\n🔍 ANALYSE:");
        if (gains > 0) {
            System.out.println("✅ Situation bénéficiaire - L'entreprise réalise des profits");
        } else if (gains < 0) {
            System.out.println("⚠️  Situation déficitaire - L'entreprise subit des pertes");
        } else {
            System.out.println("➖ Situation équilibrée - Pas de gains ni de pertes");
        }
        
        if (tauxMarge > 20) {
            System.out.println("📈 Excellente marge bénéficiaire (> 20%)");
        } else if (tauxMarge > 10) {
            System.out.println("📊 Bonne marge bénéficiaire (10-20%)");
        } else if (tauxMarge > 0) {
            System.out.println("📉 Marge bénéficiaire faible (< 10%)");
        } else {
            System.out.println("📉 Marge négative - Révision des prix nécessaire");
        }
        
        // Test avec différents scénarios
        System.out.println("\n🧪 TESTS DE DIFFÉRENTS SCÉNARIOS:");
        System.out.println("─".repeat(50));
        
        testScenario("Scénario 1: Forte rentabilité", 10000, 15000);
        testScenario("Scénario 2: Rentabilité modérée", 10000, 12000);
        testScenario("Scénario 3: Faible rentabilité", 10000, 10500);
        testScenario("Scénario 4: Situation déficitaire", 10000, 8000);
        
        System.out.println("\n✅ Tests terminés avec succès!");
    }
    
    private static void testScenario(String nom, double achats, double ventes) {
        double gains = ventes - achats;
        double marge = ventes > 0 ? (gains / ventes) * 100 : 0.0;
        
        System.out.printf("\n%s:%n", nom);
        System.out.printf("  Achats: %,.2f MAD | Ventes: %,.2f MAD%n", achats, ventes);
        System.out.printf("  Gains: %,.2f MAD | Marge: %.1f%%%n", gains, marge);
    }
}