package com.unimatic.unimastock.util;

import com.unimatic.unimastock.model.Article;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Système de recommandations automatiques de réapprovisionnement
 */
public class RecommandationReapprovisionnement {
    
    public enum Priorite {
        IMMEDIATE("🔴 IMMÉDIATE", 1),
        HAUTE("🟠 HAUTE", 2),
        MOYENNE("🟡 MOYENNE", 3),
        BASSE("🟢 BASSE", 4);
        
        private final String libelle;
        private final int ordre;
        
        Priorite(String libelle, int ordre) {
            this.libelle = libelle;
            this.ordre = ordre;
        }
        
        public String getLibelle() { return libelle; }
        public int getOrdre() { return ordre; }
    }
    
    /**
     * Recommandation de réapprovisionnement pour un article
     */
    public static class Recommandation {
        private int idArticle;
        private String reference;
        private String nom;
        private String categorie;
        private String fournisseur;
        private int quantiteActuelle;
        private int seuilMin;
        private int quantiteRecommandee;
        private double coutEstime;
        private Priorite priorite;
        private String justification;
        private int joursAvantRupture;
        private double moyenneVentesJour;
        
        public Recommandation(int idArticle, String reference, String nom) {
            this.idArticle = idArticle;
            this.reference = reference;
            this.nom = nom;
        }
        
        // Getters et Setters
        public int getIdArticle() { return idArticle; }
        public String getReference() { return reference; }
        public String getNom() { return nom; }
        public String getCategorie() { return categorie; }
        public void setCategorie(String categorie) { this.categorie = categorie; }
        public String getFournisseur() { return fournisseur; }
        public void setFournisseur(String fournisseur) { this.fournisseur = fournisseur; }
        public int getQuantiteActuelle() { return quantiteActuelle; }
        public void setQuantiteActuelle(int quantiteActuelle) { this.quantiteActuelle = quantiteActuelle; }
        public int getSeuilMin() { return seuilMin; }
        public void setSeuilMin(int seuilMin) { this.seuilMin = seuilMin; }
        public int getQuantiteRecommandee() { return quantiteRecommandee; }
        public void setQuantiteRecommandee(int quantiteRecommandee) { this.quantiteRecommandee = quantiteRecommandee; }
        public double getCoutEstime() { return coutEstime; }
        public void setCoutEstime(double coutEstime) { this.coutEstime = coutEstime; }
        public Priorite getPriorite() { return priorite; }
        public void setPriorite(Priorite priorite) { this.priorite = priorite; }
        public String getJustification() { return justification; }
        public void setJustification(String justification) { this.justification = justification; }
        public int getJoursAvantRupture() { return joursAvantRupture; }
        public void setJoursAvantRupture(int joursAvantRupture) { this.joursAvantRupture = joursAvantRupture; }
        public double getMoyenneVentesJour() { return moyenneVentesJour; }
        public void setMoyenneVentesJour(double moyenneVentesJour) { this.moyenneVentesJour = moyenneVentesJour; }
    }
    
    /**
     * Génère les recommandations pour tous les articles nécessitant un réapprovisionnement
     */
    public static List<Recommandation> genererRecommandations() throws SQLException {
        List<Recommandation> recommandations = new ArrayList<>();
        
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sql = "SELECT * FROM article ORDER BY quantite ASC, reference";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Article article = new Article();
                article.setId(rs.getInt("id"));
                article.setReference(rs.getString("reference"));
                article.setNom(rs.getString("nom"));
                article.setCategorie(rs.getString("categorie"));
                article.setQuantite(rs.getInt("quantite"));
                article.setSeuilMin(rs.getInt("seuil_min"));
                article.setPrixAchat(rs.getDouble("prix_achat"));
                article.setPrixVente(rs.getDouble("prix_vente"));
                article.setFournisseur(rs.getString("fournisseur"));
                
                // Analyser si réapprovisionnement nécessaire
                Recommandation reco = analyserReapprovisionnement(article);
                
                // Ajouter seulement si recommandation nécessaire
                if (reco != null && reco.getQuantiteRecommandee() > 0) {
                    recommandations.add(reco);
                }
            }
        }
        
        // Trier par priorité
        recommandations.sort((r1, r2) -> 
            Integer.compare(r1.getPriorite().getOrdre(), r2.getPriorite().getOrdre()));
        
        return recommandations;
    }
    
    /**
     * Analyse un article et génère une recommandation si nécessaire
     */
    public static Recommandation analyserReapprovisionnement(Article article) throws SQLException {
        // Calculer la prédiction
        PredictionVentes.ResultatPrediction prediction = PredictionVentes.calculerPrediction(article);
        
        int quantiteActuelle = article.getQuantite();
        int seuilMin = article.getSeuilMin();
        int joursRestants = prediction.getJoursAvantRupture();
        double moyenneJour = prediction.getMoyenneVentesJour();
        
        // Déterminer si réapprovisionnement nécessaire
        boolean besoinReappro = quantiteActuelle <= seuilMin || joursRestants <= 14;
        
        if (!besoinReappro) {
            return null; // Pas de recommandation nécessaire
        }
        
        Recommandation reco = new Recommandation(
            article.getId(),
            article.getReference(),
            article.getNom()
        );
        
        reco.setCategorie(article.getCategorie());
        reco.setFournisseur(article.getFournisseur() != null && !article.getFournisseur().isEmpty() 
            ? article.getFournisseur() : "Non spécifié");
        reco.setQuantiteActuelle(quantiteActuelle);
        reco.setSeuilMin(seuilMin);
        reco.setJoursAvantRupture(joursRestants);
        reco.setMoyenneVentesJour(moyenneJour);
        
        // Calculer la quantité recommandée
        int qteRecommandee = calculerQuantiteOptimale(article, prediction);
        reco.setQuantiteRecommandee(qteRecommandee);
        
        // Calculer le coût estimé - utiliser le dernier prix d'achat réel si prix_achat = 0
        double prixAchat = article.getPrixAchat();
        if (prixAchat <= 0) {
            prixAchat = getDernierPrixAchat(article.getId());
        }
        // Si toujours 0, utiliser le prix de vente comme estimation (avec marge 30%)
        if (prixAchat <= 0) {
            prixAchat = article.getPrixVente() * 0.7;
        }
        double coutEstime = qteRecommandee * prixAchat;
        reco.setCoutEstime(coutEstime);
        
        // Déterminer la priorité
        Priorite priorite = determinerPriorite(quantiteActuelle, seuilMin, joursRestants);
        reco.setPriorite(priorite);
        
        // Générer la justification
        String justification = genererJustification(article, prediction, qteRecommandee);
        reco.setJustification(justification);
        
        return reco;
    }
    
    /**
     * Récupère le dernier prix d'achat réel depuis l'historique des achats
     */
    private static double getDernierPrixAchat(int idArticle) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sql = "SELECT prix_achat FROM achat WHERE id_article = ? ORDER BY date_achat DESC LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idArticle);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("prix_achat");
            }
        }
        return 0.0;
    }

    /**
     * Calcule la quantité optimale à commander
     */
    private static int calculerQuantiteOptimale(Article article, PredictionVentes.ResultatPrediction prediction) {
        int quantiteActuelle = article.getQuantite();
        int seuilMin = article.getSeuilMin();
        
        // Stratégie: Commander pour 30 jours + marge de sécurité 20%
        int qteOptimale = (int) Math.ceil(prediction.getMoyenneVentesMois() * 1.2);
        
        // Ajuster selon la tendance
        if ("HAUSSE".equals(prediction.getTendance())) {
            qteOptimale = (int) (qteOptimale * 1.3); // +30% si tendance à la hausse
        } else if ("BAISSE".equals(prediction.getTendance())) {
            qteOptimale = (int) (qteOptimale * 0.8); // -20% si tendance à la baisse
        }
        
        // Minimum: atteindre le seuil min + marge
        int qteMinimum = Math.max(seuilMin * 2, 10);
        qteOptimale = Math.max(qteOptimale, qteMinimum);
        
        // Quantité à commander = quantité optimale - stock actuel
        int qteACommander = qteOptimale - quantiteActuelle;
        
        return Math.max(qteACommander, 0);
    }
    
    /**
     * Détermine la priorité de réapprovisionnement
     */
    private static Priorite determinerPriorite(int quantiteActuelle, int seuilMin, int joursRestants) {
        if (quantiteActuelle == 0 || joursRestants <= 3) {
            return Priorite.IMMEDIATE;
        } else if (quantiteActuelle <= seuilMin / 2 || joursRestants <= 7) {
            return Priorite.HAUTE;
        } else if (quantiteActuelle <= seuilMin || joursRestants <= 14) {
            return Priorite.MOYENNE;
        } else {
            return Priorite.BASSE;
        }
    }
    
    /**
     * Génère une justification détaillée
     */
    private static String genererJustification(Article article, PredictionVentes.ResultatPrediction prediction, int qteRecommandee) {
        StringBuilder justif = new StringBuilder();
        
        int quantite = article.getQuantite();
        int joursRestants = prediction.getJoursAvantRupture();
        
        if (quantite == 0) {
            justif.append("⚠️ RUPTURE DE STOCK - Réapprovisionnement immédiat requis. ");
        } else if (joursRestants <= 7) {
            justif.append(String.format("Stock critique: rupture prévue dans %d jours. ", joursRestants));
        } else {
            justif.append(String.format("Stock faible: rupture prévue dans %d jours. ", joursRestants));
        }
        
        justif.append(String.format("Ventes moyennes: %.1f/jour, %.1f/mois. ", 
            prediction.getMoyenneVentesJour(), prediction.getMoyenneVentesMois()));
        
        if ("HAUSSE".equals(prediction.getTendance())) {
            justif.append("📈 Tendance à la hausse (+30% recommandé). ");
        } else if ("BAISSE".equals(prediction.getTendance())) {
            justif.append("📉 Tendance à la baisse (-20% recommandé). ");
        }
        
        justif.append(String.format("Commander %d unités pour couvrir 30 jours + marge de sécurité.", qteRecommandee));
        
        return justif.toString();
    }
    
    /**
     * Calcule le coût total des recommandations
     */
    public static double calculerCoutTotal(List<Recommandation> recommandations) {
        return recommandations.stream()
            .mapToDouble(Recommandation::getCoutEstime)
            .sum();
    }
    
    /**
     * Filtre les recommandations par priorité
     */
    public static List<Recommandation> filtrerParPriorite(List<Recommandation> recommandations, Priorite priorite) {
        return recommandations.stream()
            .filter(r -> r.getPriorite() == priorite)
            .toList();
    }
}
