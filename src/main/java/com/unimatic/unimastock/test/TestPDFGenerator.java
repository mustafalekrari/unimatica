package com.unimatic.unimastock.test;

import com.unimatic.unimastock.model.Article;
import com.unimatic.unimastock.model.LigneVente;
import com.unimatic.unimastock.model.Vente;
import com.unimatic.unimastock.util.PDFGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Test simple pour vérifier le PDFGenerator
 */
public class TestPDFGenerator {
    
    public static void main(String[] args) {
        try {
            System.out.println("🧪 Test du PDFGenerator...");
            
            // Créer une vente de test
            Vente vente = new Vente("Client Test", "0123456789", "Adresse Test");
            vente.setId(999);
            vente.setDateVente(LocalDateTime.now());
            
            // Créer un article de test
            Article article = new Article();
            article.setId(1);
            article.setReference("TEST-001");
            article.setNom("Article Test");
            article.setPrixVente(100.0);
            
            // Créer une ligne de vente
            LigneVente ligne = new LigneVente();
            ligne.setArticle(article);
            ligne.setQuantite(2);
            ligne.setPrix(100.0);
            ligne.setTva(20.0);
            
            List<LigneVente> lignes = new ArrayList<>();
            lignes.add(ligne);
            vente.setLignes(lignes);
            vente.calculerTotal();
            
            // Générer la facture
            PDFGenerator.genererFacture(vente);
            
            System.out.println("✅ Test terminé - Vérifiez le fichier factures/facture_999.pdf");
            
        } catch (Exception e) {
            System.err.println("❌ Erreur lors du test: " + e.getMessage());
            e.printStackTrace();
        }
    }
}