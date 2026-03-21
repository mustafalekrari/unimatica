package com.unimatic.unimastock.util;

import com.unimatic.unimastock.dao.VenteDAO;
import com.unimatic.unimastock.model.Article;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe pour la prédiction des ventes basée sur l'historique
 */
public class PredictionVentes {
    
    /**
     * Résultat de prédiction pour un article
     */
    public static class ResultatPrediction {
        private int idArticle;
        private String reference;
        private String nom;
        private double moyenneVentesJour;
        private double moyenneVentesSemaine;
        private double moyenneVentesMois;
        private int quantiteActuelle;
        private int joursAvantRupture;
        private int quantiteRecommandee;
        private String tendance; // "HAUSSE", "BAISSE", "STABLE"
        
        public ResultatPrediction(int idArticle, String reference, String nom) {
            this.idArticle = idArticle;
            this.reference = reference;
            this.nom = nom;
        }
        
        // Getters et Setters
        public int getIdArticle() { return idArticle; }
        public String getReference() { return reference; }
        public String getNom() { return nom; }
        public double getMoyenneVentesJour() { return moyenneVentesJour; }
        public void setMoyenneVentesJour(double moyenneVentesJour) { this.moyenneVentesJour = moyenneVentesJour; }
        public double getMoyenneVentesSemaine() { return moyenneVentesSemaine; }
        public void setMoyenneVentesSemaine(double moyenneVentesSemaine) { this.moyenneVentesSemaine = moyenneVentesSemaine; }
        public double getMoyenneVentesMois() { return moyenneVentesMois; }
        public void setMoyenneVentesMois(double moyenneVentesMois) { this.moyenneVentesMois = moyenneVentesMois; }
        public int getQuantiteActuelle() { return quantiteActuelle; }
        public void setQuantiteActuelle(int quantiteActuelle) { this.quantiteActuelle = quantiteActuelle; }
        public int getJoursAvantRupture() { return joursAvantRupture; }
        public void setJoursAvantRupture(int joursAvantRupture) { this.joursAvantRupture = joursAvantRupture; }
        public int getQuantiteRecommandee() { return quantiteRecommandee; }
        public void setQuantiteRecommandee(int quantiteRecommandee) { this.quantiteRecommandee = quantiteRecommandee; }
        public String getTendance() { return tendance; }
        public void setTendance(String tendance) { this.tendance = tendance; }
    }
    
    /**
     * Calcule les prédictions pour un article spécifique
     */
    public static ResultatPrediction calculerPrediction(Article article) throws SQLException {
        ResultatPrediction resultat = new ResultatPrediction(
            article.getId(), 
            article.getReference(), 
            article.getNom()
        );
        resultat.setQuantiteActuelle(article.getQuantite());
        
        Connection conn = DatabaseConnection.getInstance().getConnection();
        
        // Calculer les moyennes de ventes sur différentes périodes
        String sql = """
            SELECT 
                COALESCE(SUM(lv.quantite), 0) as total_vendu,
                COUNT(DISTINCT v.id) as nb_ventes,
                MIN(v.date_vente) as premiere_vente,
                MAX(v.date_vente) as derniere_vente
            FROM ligne_vente lv
            JOIN vente v ON lv.id_vente = v.id
            WHERE lv.id_article = ?
        """;
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, article.getId());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int totalVendu = rs.getInt("total_vendu");
                    String premiereVente = rs.getString("premiere_vente");
                    String derniereVente = rs.getString("derniere_vente");
                    
                    if (totalVendu > 0 && premiereVente != null) {
                        // Calculer le nombre de jours d'historique
                        LocalDate dateDebut = LocalDate.parse(premiereVente.substring(0, 10));
                        LocalDate dateFin = derniereVente != null ? 
                            LocalDate.parse(derniereVente.substring(0, 10)) : LocalDate.now();
                        long joursHistorique = ChronoUnit.DAYS.between(dateDebut, dateFin) + 1;
                        
                        if (joursHistorique > 0) {
                            // Moyenne par jour
                            double moyJour = (double) totalVendu / joursHistorique;
                            resultat.setMoyenneVentesJour(moyJour);
                            resultat.setMoyenneVentesSemaine(moyJour * 7);
                            resultat.setMoyenneVentesMois(moyJour * 30);
                            
                            // Calculer les jours avant rupture
                            if (moyJour > 0) {
                                int joursRestants = (int) (article.getQuantite() / moyJour);
                                resultat.setJoursAvantRupture(joursRestants);
                            } else {
                                resultat.setJoursAvantRupture(999); // Pas de ventes récentes
                            }
                            
                            // Calculer la tendance (30 derniers jours vs 30 jours précédents)
                            String tendance = calculerTendance(article.getId(), conn);
                            resultat.setTendance(tendance);
                            
                            // Recommandation: stock pour 30 jours + marge de sécurité 20%
                            int qteRecommandee = (int) Math.ceil(resultat.getMoyenneVentesMois() * 1.2);
                            resultat.setQuantiteRecommandee(Math.max(qteRecommandee, article.getSeuilMin()));
                        }
                    }
                }
            }
        }
        
        return resultat;
    }
    
    /**
     * Calcule la tendance des ventes (30 derniers jours vs 30 jours précédents)
     */
    private static String calculerTendance(int idArticle, Connection conn) throws SQLException {
        String sql = """
            SELECT 
                SUM(CASE WHEN date(v.date_vente) >= date('now', '-30 days') THEN lv.quantite ELSE 0 END) as recent,
                SUM(CASE WHEN date(v.date_vente) >= date('now', '-60 days') 
                         AND date(v.date_vente) < date('now', '-30 days') THEN lv.quantite ELSE 0 END) as precedent
            FROM ligne_vente lv
            JOIN vente v ON lv.id_vente = v.id
            WHERE lv.id_article = ?
        """;
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idArticle);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int recent = rs.getInt("recent");
                    int precedent = rs.getInt("precedent");
                    
                    if (precedent == 0) {
                        return recent > 0 ? "HAUSSE" : "STABLE";
                    }
                    
                    double variation = ((double) (recent - precedent) / precedent) * 100;
                    
                    if (variation > 10) return "HAUSSE";
                    if (variation < -10) return "BAISSE";
                    return "STABLE";
                }
            }
        }
        
        return "STABLE";
    }
    
    /**
     * Calcule les prédictions pour tous les articles
     */
    public static List<ResultatPrediction> calculerToutesPredictions() throws SQLException {
        List<ResultatPrediction> predictions = new ArrayList<>();
        
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sql = "SELECT * FROM article ORDER BY reference";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Article article = new Article();
                article.setId(rs.getInt("id"));
                article.setReference(rs.getString("reference"));
                article.setNom(rs.getString("nom"));
                article.setQuantite(rs.getInt("quantite"));
                article.setSeuilMin(rs.getInt("seuil_min"));
                
                ResultatPrediction prediction = calculerPrediction(article);
                predictions.add(prediction);
            }
        }
        
        return predictions;
    }
}
