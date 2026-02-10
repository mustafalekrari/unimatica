package com.unimatic.unimastock.dao;

import com.unimatic.unimastock.model.Achat;
import com.unimatic.unimastock.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des achats
 */
public class AchatDAO {
    
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    public void create(Achat achat) throws SQLException {
        String sql = "INSERT INTO achat (id_article, fournisseur, quantite, prix_achat, total, utilisateur) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, achat.getIdArticle());
            stmt.setString(2, achat.getFournisseur());
            stmt.setInt(3, achat.getQuantite());
            stmt.setDouble(4, achat.getPrixAchat());
            stmt.setDouble(5, achat.getTotal());
            stmt.setString(6, achat.getUtilisateur());
            
            stmt.executeUpdate();
            
            // Récupérer l'ID généré
            try (Statement stmtId = getConnection().createStatement();
                 ResultSet rs = stmtId.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    achat.setId(rs.getInt(1));
                }
            }
        }
    }
    
    public List<Achat> findAll() throws SQLException {
        List<Achat> achats = new ArrayList<>();
        String sql = """
            SELECT a.*, art.reference, art.nom 
            FROM achat a
            JOIN article art ON a.id_article = art.id
            ORDER BY a.date_achat DESC
        """;
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                achats.add(mapResultSetToAchat(rs));
            }
        }
        return achats;
    }
    
    public List<Achat> findByArticle(int idArticle) throws SQLException {
        List<Achat> achats = new ArrayList<>();
        String sql = """
            SELECT a.*, art.reference, art.nom 
            FROM achat a
            JOIN article art ON a.id_article = art.id
            WHERE a.id_article = ?
            ORDER BY a.date_achat DESC
        """;
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, idArticle);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    achats.add(mapResultSetToAchat(rs));
                }
            }
        }
        return achats;
    }
    
    public List<Achat> search(String keyword) throws SQLException {
        List<Achat> achats = new ArrayList<>();
        String sql = """
            SELECT a.*, art.reference, art.nom 
            FROM achat a
            JOIN article art ON a.id_article = art.id
            WHERE art.reference LIKE ? OR art.nom LIKE ? OR a.fournisseur LIKE ?
            ORDER BY a.date_achat DESC
        """;
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    achats.add(mapResultSetToAchat(rs));
                }
            }
        }
        return achats;
    }
    
    public double getTotalAchats() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) as total FROM achat";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble("total");
            }
        }
        return 0.0;
    }
    
    public double getTotalAchatsMois(YearMonth yearMonth) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) as total FROM achat " +
                     "WHERE strftime('%Y-%m', date_achat) = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, yearMonth.toString());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }
        return 0.0;
    }
    
    public double getTotalAchatsAnnee(int annee) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) as total FROM achat " +
                     "WHERE strftime('%Y', date_achat) = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, String.valueOf(annee));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }
        return 0.0;
    }
    
    public int getCountAchats() throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM achat";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("count");
            }
        }
        return 0;
    }
    
    private Achat mapResultSetToAchat(ResultSet rs) throws SQLException {
        Achat achat = new Achat();
        achat.setId(rs.getInt("id"));
        achat.setIdArticle(rs.getInt("id_article"));
        achat.setReferenceArticle(rs.getString("reference"));
        achat.setNomArticle(rs.getString("nom"));
        achat.setFournisseur(rs.getString("fournisseur"));
        achat.setQuantite(rs.getInt("quantite"));
        achat.setPrixAchat(rs.getDouble("prix_achat"));
        achat.setTotal(rs.getDouble("total"));
        achat.setUtilisateur(rs.getString("utilisateur"));
        
        String dateStr = rs.getString("date_achat");
        if (dateStr != null && !dateStr.isEmpty()) {
            try {
                achat.setDateAchat(LocalDateTime.parse(dateStr.replace(" ", "T")));
            } catch (Exception e) {
                // Ignorer si le format n'est pas valide
            }
        }
        
        return achat;
    }
}
