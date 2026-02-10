package com.unimatic.unimastock.util;

import com.unimatic.unimastock.dao.AchatDAO;
import com.unimatic.unimastock.dao.VenteDAO;

import java.sql.SQLException;
import java.time.YearMonth;

/**
 * Classe utilitaire pour calculer les statistiques financières
 */
public class StatistiquesFinancieres {
    
    private final AchatDAO achatDAO;
    private final VenteDAO venteDAO;
    
    public StatistiquesFinancieres() {
        this.achatDAO = new AchatDAO();
        this.venteDAO = new VenteDAO();
    }
    
    /**
     * Calcule le montant total des achats
     * @return Le montant total des achats
     * @throws SQLException En cas d'erreur de base de données
     */
    public double getTotalAchats() throws SQLException {
        return achatDAO.getTotalAchats();
    }
    
    /**
     * Calcule le montant total des ventes
     * @return Le montant total des ventes
     * @throws SQLException En cas d'erreur de base de données
     */
    public double getTotalVentes() throws SQLException {
        return venteDAO.getTotalVentes();
    }
    
    /**
     * Calcule les gains (différence entre ventes et achats)
     * @return Les gains réalisés
     * @throws SQLException En cas d'erreur de base de données
     */
    public double getGains() throws SQLException {
        return getTotalVentes() - getTotalAchats();
    }
    
    /**
     * Calcule le taux de marge en pourcentage
     * @return Le taux de marge (gains / ventes * 100)
     * @throws SQLException En cas d'erreur de base de données
     */
    public double getTauxMarge() throws SQLException {
        double totalVentes = getTotalVentes();
        if (totalVentes == 0) {
            return 0.0;
        }
        return (getGains() / totalVentes) * 100;
    }
    
    /**
     * Récupère toutes les statistiques financières
     * @return Un objet contenant toutes les statistiques
     * @throws SQLException En cas d'erreur de base de données
     */
    public StatistiquesResult getStatistiques() throws SQLException {
        double totalAchats = getTotalAchats();
        double totalVentes = getTotalVentes();
        double gains = totalVentes - totalAchats;
        double tauxMarge = totalVentes > 0 ? (gains / totalVentes) * 100 : 0.0;
        
        return new StatistiquesResult(totalAchats, totalVentes, gains, tauxMarge);
    }
    
    /**
     * Récupère les statistiques pour un mois spécifique
     * @param yearMonth Le mois et l'année
     * @return Un objet contenant les statistiques du mois
     * @throws SQLException En cas d'erreur de base de données
     */
    public StatistiquesResult getStatistiquesMensuelle(YearMonth yearMonth) throws SQLException {
        double totalAchats = achatDAO.getTotalAchatsMois(yearMonth);
        double totalVentes = venteDAO.getTotalVentesMois(yearMonth);
        double gains = totalVentes - totalAchats;
        double tauxMarge = totalVentes > 0 ? (gains / totalVentes) * 100 : 0.0;
        
        return new StatistiquesResult(totalAchats, totalVentes, gains, tauxMarge);
    }
    
    /**
     * Récupère les statistiques pour une année spécifique
     * @param annee L'année
     * @return Un objet contenant les statistiques de l'année
     * @throws SQLException En cas d'erreur de base de données
     */
    public StatistiquesResult getStatistiquesAnnuelle(int annee) throws SQLException {
        double totalAchats = achatDAO.getTotalAchatsAnnee(annee);
        double totalVentes = venteDAO.getTotalVentesAnnee(annee);
        double gains = totalVentes - totalAchats;
        double tauxMarge = totalVentes > 0 ? (gains / totalVentes) * 100 : 0.0;
        
        return new StatistiquesResult(totalAchats, totalVentes, gains, tauxMarge);
    }
    
    /**
     * Classe pour encapsuler les résultats des statistiques
     */
    public static class StatistiquesResult {
        private final double totalAchats;
        private final double totalVentes;
        private final double gains;
        private final double tauxMarge;
        
        public StatistiquesResult(double totalAchats, double totalVentes, double gains, double tauxMarge) {
            this.totalAchats = totalAchats;
            this.totalVentes = totalVentes;
            this.gains = gains;
            this.tauxMarge = tauxMarge;
        }
        
        public double getTotalAchats() { return totalAchats; }
        public double getTotalVentes() { return totalVentes; }
        public double getGains() { return gains; }
        public double getTauxMarge() { return tauxMarge; }
        
        @Override
        public String toString() {
            return String.format(
                "Statistiques Financières:\n" +
                "- Total Achats: %.2f MAD\n" +
                "- Total Ventes: %.2f MAD\n" +
                "- Gains: %.2f MAD\n" +
                "- Taux de marge: %.2f%%",
                totalAchats, totalVentes, gains, tauxMarge
            );
        }
    }
}