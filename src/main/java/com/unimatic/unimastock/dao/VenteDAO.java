package com.unimatic.unimastock.dao;

import com.unimatic.unimastock.model.Article;
import com.unimatic.unimastock.model.LigneVente;
import com.unimatic.unimastock.model.Vente;
import com.unimatic.unimastock.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des ventes
 */
public class VenteDAO {
    
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    public void create(Vente vente) throws SQLException {
        Connection conn = getConnection();
        boolean autoCommitOriginal = conn.getAutoCommit();
        
        try {
            // Désactiver l'auto-commit pour la transaction
            conn.setAutoCommit(false);
            
            // Insérer la vente
            String sqlVente = "INSERT INTO vente (nom_client, telephone, adresse, total) VALUES (?, ?, ?, ?)";
            int venteId = 0;
            
            try (PreparedStatement stmt = conn.prepareStatement(sqlVente)) {
                stmt.setString(1, vente.getNomClient());
                stmt.setString(2, vente.getTelephone());
                stmt.setString(3, vente.getAdresse());
                stmt.setDouble(4, vente.getTotal());
                
                stmt.executeUpdate();
                
                // Récupérer l'ID généré avec SQLite
                try (Statement stmtId = conn.createStatement();
                     ResultSet rs = stmtId.executeQuery("SELECT last_insert_rowid()")) {
                    if (rs.next()) {
                        venteId = rs.getInt(1);
                        vente.setId(venteId);
                    }
                }
            }
            
            // Insérer les lignes de vente avec TVA
            String sqlLigne = "INSERT INTO ligne_vente (id_vente, id_article, quantite, prix, tva) VALUES (?, ?, ?, ?, ?)";
            
            try (PreparedStatement stmt = conn.prepareStatement(sqlLigne)) {
                for (LigneVente ligne : vente.getLignes()) {
                    stmt.setInt(1, venteId);
                    stmt.setInt(2, ligne.getIdArticle());
                    stmt.setInt(3, ligne.getQuantite());
                    stmt.setDouble(4, ligne.getPrix());
                    stmt.setDouble(5, ligne.getTva());
                    stmt.executeUpdate();
                }
            }
            
            // Mettre à jour les quantités en stock
            String sqlUpdateStock = "UPDATE article SET quantite = quantite - ? WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sqlUpdateStock)) {
                for (LigneVente ligne : vente.getLignes()) {
                    stmt.setInt(1, ligne.getQuantite());
                    stmt.setInt(2, ligne.getIdArticle());
                    stmt.executeUpdate();
                }
            }
            
            // Valider la transaction
            conn.commit();
            System.out.println("✓ Vente enregistrée avec succès - ID: " + venteId);
            
        } catch (SQLException e) {
            // Annuler la transaction en cas d'erreur
            try {
                conn.rollback();
                System.err.println("✗ Erreur lors de la vente, transaction annulée");
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            throw e;
        } finally {
            // Restaurer l'auto-commit
            try {
                conn.setAutoCommit(autoCommitOriginal);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    public List<Vente> findAll() throws SQLException {
        List<Vente> ventes = new ArrayList<>();
        String sql = "SELECT * FROM vente ORDER BY date_vente DESC";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                ventes.add(mapResultSetToVente(rs));
            }
        }
        return ventes;
    }
    
    public Vente findById(int id) throws SQLException {
        String sql = "SELECT * FROM vente WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Vente vente = mapResultSetToVente(rs);
                    
                    // Charger les lignes de vente
                    vente.setLignes(findLignesByVenteId(id));
                    
                    return vente;
                }
            }
        }
        return null;
    }
    
    public List<Vente> search(String keyword) throws SQLException {
        List<Vente> ventes = new ArrayList<>();
        String sql = "SELECT * FROM vente WHERE nom_client LIKE ? OR telephone LIKE ? ORDER BY date_vente DESC";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ventes.add(mapResultSetToVente(rs));
                }
            }
        }
        return ventes;
    }
    
    private List<LigneVente> findLignesByVenteId(int venteId) throws SQLException {
        List<LigneVente> lignes = new ArrayList<>();
        String sql = "SELECT lv.*, a.reference, a.nom FROM ligne_vente lv " +
                     "JOIN article a ON lv.id_article = a.id WHERE lv.id_vente = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, venteId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LigneVente ligne = new LigneVente();
                    ligne.setId(rs.getInt("id"));
                    ligne.setIdVente(rs.getInt("id_vente"));
                    ligne.setIdArticle(rs.getInt("id_article"));
                    ligne.setQuantite(rs.getInt("quantite"));
                    ligne.setPrix(rs.getDouble("prix"));
                    
                    // Charger la TVA depuis la base de données, avec valeur par défaut
                    try {
                        ligne.setTva(rs.getDouble("tva"));
                    } catch (SQLException e) {
                        // Colonne TVA n'existe pas encore, utiliser valeur par défaut
                        ligne.setTva(20.0);
                    }
                    
                    // Créer un article simplifié
                    Article article = new Article();
                    article.setId(rs.getInt("id_article"));
                    article.setReference(rs.getString("reference"));
                    article.setNom(rs.getString("nom"));
                    ligne.setArticle(article);
                    
                    lignes.add(ligne);
                }
            }
        }
        return lignes;
    }
    
    public double getTotalVentes() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) as total FROM vente";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble("total");
            }
        }
        return 0.0;
    }
    
    public double getTotalVentesMois(YearMonth yearMonth) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) as total FROM vente " +
                     "WHERE strftime('%Y-%m', date_vente) = ?";
        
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
    
    public double getTotalVentesAnnee(int annee) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) as total FROM vente " +
                     "WHERE strftime('%Y', date_vente) = ?";
        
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
    
    public int getCountVentes() throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM vente";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("count");
            }
        }
        return 0;
    }
    
    private Vente mapResultSetToVente(ResultSet rs) throws SQLException {
        Vente vente = new Vente();
        vente.setId(rs.getInt("id"));
        vente.setNomClient(rs.getString("nom_client"));
        vente.setTelephone(rs.getString("telephone"));
        vente.setAdresse(rs.getString("adresse"));
        vente.setTotal(rs.getDouble("total"));
        
        String dateStr = rs.getString("date_vente");
        if (dateStr != null && !dateStr.isEmpty()) {
            try {
                vente.setDateVente(LocalDateTime.parse(dateStr.replace(" ", "T")));
            } catch (Exception e) {
                vente.setDateVente(LocalDateTime.now());
            }
        }
        
        return vente;
    }
}
