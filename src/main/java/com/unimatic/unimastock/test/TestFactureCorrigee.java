package com.unimatic.unimastock.test;

import com.unimatic.unimastock.dao.VenteDAO;
import com.unimatic.unimastock.model.Article;
import com.unimatic.unimastock.model.LigneVente;
import com.unimatic.unimastock.model.Vente;
import com.unimatic.unimastock.util.PDFGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Test pour vérifier la génération de factures avec TVA correcte
 */
public class TestFactureCorrigee {
    
    public static void main(String[] args) {
        try {
            System.out.println("=== TEST GÉNÉRATION FACTURE CORRIGÉE ===");
            
            // Créer une vente de test
            Vente vente = new Vente();
            vente.setId(999);
            vente.setNomClient("Test Client SARL");
            vente.setTelephone("+212 6 12 34 56 78");
            vente.setAdresse("123 Rue de Test, Casablanca 20000");
            vente.setDateVente(LocalDateTime.now());
            
            // Créer des lignes de vente avec des articles réalistes
            List<LigneVente> lignes = new ArrayList<>();
            
            // Article 1: Vérin pneumatique
            Article article1 = new Article();
            article1.setId(1);
            article1.setReference("PN-001");
            article1.setNom("Vérin pneumatique 50mm");
            
            LigneVente ligne1 = new LigneVente();
            ligne1.setArticle(article1);
            ligne1.setIdArticle(1);
            ligne1.setQuantite(2);
            ligne1.setPrix(45.50); // Prix HT
            ligne1.setTva(20.0); // TVA 20%
            lignes.add(ligne1);
            
            // Article 2: Électrovanne
            Article article2 = new Article();
            article2.setId(2);
            article2.setReference("PN-002");
            article2.setNom("Électrovanne 5/2");
            
            LigneVente ligne2 = new LigneVente();
            ligne2.setArticle(article2);
            ligne2.setIdArticle(2);
            ligne2.setQuantite(1);
            ligne2.setPrix(89.00); // Prix HT
            ligne2.setTva(20.0); // TVA 20%
            lignes.add(ligne2);
            
            // Article 3: Raccords (TVA différente pour test)
            Article article3 = new Article();
            article3.setId(3);
            article3.setReference("PN-003");
            article3.setNom("Raccord rapide 6mm");
            
            LigneVente ligne3 = new LigneVente();
            ligne3.setArticle(article3);
            ligne3.setIdArticle(3);
            ligne3.setQuantite(10);
            ligne3.setPrix(3.50); // Prix HT
            ligne3.setTva(10.0); // TVA 10% pour test
            lignes.add(ligne3);
            
            vente.setLignes(lignes);
            
            // Calculer le total TTC
            double totalTTC = 0;
            for (LigneVente ligne : lignes) {
                totalTTC += ligne.getSousTotalTTC();
            }
            vente.setTotal(totalTTC);
            
            System.out.println("Vente créée:");
            System.out.println("  Client: " + vente.getNomClient());
            System.out.println("  Téléphone: " + vente.getTelephone());
            System.out.println("  Adresse: " + vente.getAdresse());
            System.out.println("  Nombre d'articles: " + lignes.size());
            System.out.println("  Total TTC: " + String.format("%.2f DH", totalTTC));
            
            // Détail des calculs
            System.out.println("\nDétail des calculs:");
            double totalHT = 0, totalTVA = 0;
            for (LigneVente ligne : lignes) {
                double ht = ligne.getPrix() * ligne.getQuantite();
                double tva = ht * (ligne.getTva() / 100);
                double ttc = ht + tva;
                
                totalHT += ht;
                totalTVA += tva;
                
                System.out.printf("  %s: %d x %.2f DH HT (TVA %.0f%%) = %.2f DH TTC%n",
                    ligne.getArticle().getNom(),
                    ligne.getQuantite(),
                    ligne.getPrix(),
                    ligne.getTva(),
                    ttc);
            }
            
            System.out.printf("\nTotaux calculés:%n");
            System.out.printf("  Total HT: %.2f DH%n", totalHT);
            System.out.printf("  Total TVA: %.2f DH%n", totalTVA);
            System.out.printf("  Total TTC: %.2f DH%n", totalHT + totalTVA);
            
            // Générer la facture PDF
            System.out.println("\nGénération de la facture PDF...");
            PDFGenerator.genererFacture(vente);
            
            System.out.println("✓ Test terminé avec succès !");
            System.out.println("✓ Vérifiez le fichier: factures/facture_999.pdf");
            
        } catch (Exception e) {
            System.err.println("✗ Erreur lors du test: " + e.getMessage());
            e.printStackTrace();
        }
    }
}