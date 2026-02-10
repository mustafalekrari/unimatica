package com.unimatic.unimastock.test;

import com.unimatic.unimastock.dao.ModeleFactureDAO;
import com.unimatic.unimastock.model.ModeleFacture;

import java.sql.SQLException;

/**
 * Test simple pour vérifier la récupération du modèle actif
 */
public class TestModeleFacture {
    
    public static void main(String[] args) {
        try {
            ModeleFactureDAO dao = new ModeleFactureDAO();
            ModeleFacture modeleActif = dao.findActif();
            
            if (modeleActif != null) {
                System.out.println("✅ Modèle actif trouvé:");
                System.out.println("   ID: " + modeleActif.getId());
                System.out.println("   Nom: " + modeleActif.getNom());
                System.out.println("   Nom entreprise: " + modeleActif.getNomEntreprise());
                System.out.println("   Email: " + modeleActif.getEmailEntreprise());
                System.out.println("   Couleur principale: " + modeleActif.getCouleurPrincipale());
                System.out.println("   Texte pied de page: " + modeleActif.getTextePiedPage());
            } else {
                System.out.println("❌ Aucun modèle actif trouvé");
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}