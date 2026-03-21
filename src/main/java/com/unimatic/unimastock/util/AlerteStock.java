package com.unimatic.unimastock.util;

import com.unimatic.unimastock.model.Article;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Système d'alertes de stock intelligent
 */
public class AlerteStock {
    
    public enum NiveauAlerte {
        CRITIQUE("🔴 CRITIQUE", "#d32f2f"),
        URGENT("🟠 URGENT", "#f57c00"),
        ATTENTION("🟡 ATTENTION", "#fbc02d"),
        NORMAL("🟢 NORMAL", "#388e3c");
        
        private final String libelle;
        private final String couleur;
        
        NiveauAlerte(String libelle, String couleur) {
            this.libelle = libelle;
            this.couleur = couleur;
        }
        
        public String getLibelle() { return libelle; }
        public String getCouleur() { return couleur; }
    }
    
    /**
     * Alerte de stock pour un article
     */
    public static class Alerte {
        private int idArticle;
        private String reference;
        private String nom;
        private int quantiteActuelle;
        private int seuilMin;
        private NiveauAlerte niveau;
        private String message;
        private int joursAvantRupture;
        private int quantiteRecommandee;
        
        public Alerte(int idArticle, String reference, String nom, int quantiteActuelle, int seuilMin) {
            this.idArticle = idArticle;
            this.reference = reference;
            this.nom = nom;
            this.quantiteActuelle = quantiteActuelle;
            this.seuilMin = seuilMin;
        }
        
        // Getters et Setters
        public int getIdArticle() { return idArticle; }
        public String getReference() { return reference; }
        public String getNom() { return nom; }
        public int getQuantiteActuelle() { return quantiteActuelle; }
        public int getSeuilMin() { return seuilMin; }
        public NiveauAlerte getNiveau() { return niveau; }
        public void setNiveau(NiveauAlerte niveau) { this.niveau = niveau; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public int getJoursAvantRupture() { return joursAvantRupture; }
        public void setJoursAvantRupture(int joursAvantRupture) { this.joursAvantRupture = joursAvantRupture; }
        public int getQuantiteRecommandee() { return quantiteRecommandee; }
        public void setQuantiteRecommandee(int quantiteRecommandee) { this.quantiteRecommandee = quantiteRecommandee; }
    }
    
    /**
     * Génère les alertes pour tous les articles
     */
    public static List<Alerte> genererAlertes() throws SQLException {
        List<Alerte> alertes = new ArrayList<>();
        
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sql = "SELECT * FROM article ORDER BY quantite ASC, reference";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String reference = rs.getString("reference");
                String nom = rs.getString("nom");
                int quantite = rs.getInt("quantite");
                int seuilMin = rs.getInt("seuil_min");
                
                // Créer l'article pour calculer la prédiction
                Article article = new Article();
                article.setId(id);
                article.setReference(reference);
                article.setNom(nom);
                article.setQuantite(quantite);
                article.setSeuilMin(seuilMin);
                
                // Analyser le niveau d'alerte
                Alerte alerte = analyserArticle(article);
                
                // Ajouter seulement si alerte nécessaire
                if (alerte != null && alerte.getNiveau() != NiveauAlerte.NORMAL) {
                    alertes.add(alerte);
                }
            }
        }
        
        return alertes;
    }
    
    /**
     * Analyse un article et détermine le niveau d'alerte
     */
    public static Alerte analyserArticle(Article article) throws SQLException {
        Alerte alerte = new Alerte(
            article.getId(),
            article.getReference(),
            article.getNom(),
            article.getQuantite(),
            article.getSeuilMin()
        );
        
        // Calculer la prédiction pour avoir les jours avant rupture
        PredictionVentes.ResultatPrediction prediction = PredictionVentes.calculerPrediction(article);
        alerte.setJoursAvantRupture(prediction.getJoursAvantRupture());
        alerte.setQuantiteRecommandee(prediction.getQuantiteRecommandee());
        
        int quantite = article.getQuantite();
        int seuilMin = article.getSeuilMin();
        int joursRestants = prediction.getJoursAvantRupture();
        
        // Déterminer le niveau d'alerte
        if (quantite == 0) {
            alerte.setNiveau(NiveauAlerte.CRITIQUE);
            alerte.setMessage("RUPTURE DE STOCK - Réapprovisionnement immédiat requis");
        } else if (quantite <= seuilMin / 2 || joursRestants <= 3) {
            alerte.setNiveau(NiveauAlerte.CRITIQUE);
            alerte.setMessage(String.format("Stock critique (%d unités) - Rupture dans %d jours", 
                quantite, joursRestants));
        } else if (quantite <= seuilMin || joursRestants <= 7) {
            alerte.setNiveau(NiveauAlerte.URGENT);
            alerte.setMessage(String.format("Stock faible (%d unités) - Rupture dans %d jours", 
                quantite, joursRestants));
        } else if (quantite <= seuilMin * 1.5 || joursRestants <= 14) {
            alerte.setNiveau(NiveauAlerte.ATTENTION);
            alerte.setMessage(String.format("Stock à surveiller (%d unités) - Rupture dans %d jours", 
                quantite, joursRestants));
        } else {
            alerte.setNiveau(NiveauAlerte.NORMAL);
            alerte.setMessage("Stock normal");
        }
        
        return alerte;
    }
    
    /**
     * Compte le nombre d'alertes par niveau
     */
    public static AlerteStats getStatistiques() throws SQLException {
        List<Alerte> alertes = genererAlertes();
        
        int critique = 0;
        int urgent = 0;
        int attention = 0;
        
        for (Alerte alerte : alertes) {
            switch (alerte.getNiveau()) {
                case CRITIQUE -> critique++;
                case URGENT -> urgent++;
                case ATTENTION -> attention++;
            }
        }
        
        return new AlerteStats(critique, urgent, attention, alertes.size());
    }
    
    /**
     * Statistiques des alertes
     */
    public static class AlerteStats {
        private final int critique;
        private final int urgent;
        private final int attention;
        private final int total;
        
        public AlerteStats(int critique, int urgent, int attention, int total) {
            this.critique = critique;
            this.urgent = urgent;
            this.attention = attention;
            this.total = total;
        }
        
        public int getCritique() { return critique; }
        public int getUrgent() { return urgent; }
        public int getAttention() { return attention; }
        public int getTotal() { return total; }
    }
}
