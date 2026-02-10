package com.unimatic.unimastock.dao;

import com.unimatic.unimastock.model.Article;
import com.unimatic.unimastock.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des articles
 */
public class ArticleDAO {
    
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    public void create(Article article) throws SQLException {
        String sql = "INSERT INTO article (reference, nom, categorie, quantite, prix_vente, prix_achat, fournisseur, seuil_min) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, article.getReference());
            stmt.setString(2, article.getNom());
            stmt.setString(3, article.getCategorie());
            stmt.setInt(4, article.getQuantite());
            stmt.setDouble(5, article.getPrixVente());
            stmt.setDouble(6, article.getPrixAchat());
            stmt.setString(7, article.getFournisseur());
            stmt.setInt(8, article.getSeuilMin());
            
            stmt.executeUpdate();
            
            // Récupérer l'ID généré avec SQLite
            try (Statement stmtId = getConnection().createStatement();
                 ResultSet rs = stmtId.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    article.setId(rs.getInt(1));
                }
            }
        }
    }
    
    public Article findById(int id) throws SQLException {
        String sql = "SELECT * FROM article WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToArticle(rs);
                }
            }
        }
        return null;
    }
    
    public List<Article> findAll() throws SQLException {
        List<Article> articles = new ArrayList<>();
        String sql = "SELECT * FROM article ORDER BY reference";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                articles.add(mapResultSetToArticle(rs));
            }
        }
        return articles;
    }
    
    public List<Article> search(String keyword) throws SQLException {
        List<Article> articles = new ArrayList<>();
        String sql = "SELECT * FROM article WHERE reference LIKE ? OR nom LIKE ? OR categorie LIKE ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    articles.add(mapResultSetToArticle(rs));
                }
            }
        }
        return articles;
    }
    
    public void update(Article article) throws SQLException {
        String sql = "UPDATE article SET reference = ?, nom = ?, categorie = ?, " +
                     "quantite = ?, prix_vente = ?, prix_achat = ?, fournisseur = ?, seuil_min = ? WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, article.getReference());
            stmt.setString(2, article.getNom());
            stmt.setString(3, article.getCategorie());
            stmt.setInt(4, article.getQuantite());
            stmt.setDouble(5, article.getPrixVente());
            stmt.setDouble(6, article.getPrixAchat());
            stmt.setString(7, article.getFournisseur());
            stmt.setInt(8, article.getSeuilMin());
            stmt.setInt(9, article.getId());
            
            stmt.executeUpdate();
        }
    }
    
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM article WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
    
    public void updateQuantite(int id, int nouvelleQuantite) throws SQLException {
        String sql = "UPDATE article SET quantite = ? WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, nouvelleQuantite);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        }
    }
    
    public List<Article> findStockBas() throws SQLException {
        List<Article> articles = new ArrayList<>();
        String sql = "SELECT * FROM article WHERE quantite <= seuil_min";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                articles.add(mapResultSetToArticle(rs));
            }
        }
        return articles;
    }
    
    private Article mapResultSetToArticle(ResultSet rs) throws SQLException {
        Article article = new Article();
        article.setId(rs.getInt("id"));
        article.setReference(rs.getString("reference"));
        article.setNom(rs.getString("nom"));
        article.setCategorie(rs.getString("categorie"));
        article.setQuantite(rs.getInt("quantite"));
        article.setPrixVente(rs.getDouble("prix_vente"));
        
        // Nouveaux champs
        try {
            article.setPrixAchat(rs.getDouble("prix_achat"));
            article.setFournisseur(rs.getString("fournisseur"));
        } catch (SQLException e) {
            // Colonnes pas encore ajoutées
            article.setPrixAchat(0.0);
            article.setFournisseur("");
        }
        
        article.setSeuilMin(rs.getInt("seuil_min"));
        
        // SQLite stocke les dates en TEXT, on les parse
        String created = rs.getString("date_creation");
        if (created != null && !created.isEmpty()) {
            try {
                article.setDateCreation(LocalDateTime.parse(created.replace(" ", "T")));
            } catch (Exception e) {
                // Ignorer si le format n'est pas valide
            }
        }
        
        String modified = rs.getString("date_modification");
        if (modified != null && !modified.isEmpty()) {
            try {
                article.setDateModification(LocalDateTime.parse(modified.replace(" ", "T")));
            } catch (Exception e) {
                // Ignorer si le format n'est pas valide
            }
        }
        
        return article;
    }
}
