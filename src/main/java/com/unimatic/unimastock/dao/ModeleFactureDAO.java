package com.unimatic.unimastock.dao;

import com.unimatic.unimastock.model.ModeleFacture;
import com.unimatic.unimastock.util.DatabaseConnection;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des modèles de factures
 */
public class ModeleFactureDAO {
    
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    private Gson gson = new Gson();
    
    public void create(ModeleFacture modele) throws SQLException {
        String sql = """
            INSERT INTO modele_facture (
                nom, description, actif, nom_entreprise, adresse_entreprise, 
                telephone_entreprise, email_entreprise, logo_path, numero_rc, 
                numero_if, numero_cnss, numero_patente, numero_tva, 
                champs_personnalises, afficher_logo, afficher_qrcode, 
                afficher_conditions, texte_pied_page, conditions_vente, 
                couleur_principale, couleur_secondaire, police_texte, taille_police
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, modele.getNom());
            stmt.setString(2, modele.getDescription());
            stmt.setBoolean(3, modele.isActif());
            stmt.setString(4, modele.getNomEntreprise());
            stmt.setString(5, modele.getAdresseEntreprise());
            stmt.setString(6, modele.getTelephoneEntreprise());
            stmt.setString(7, modele.getEmailEntreprise());
            stmt.setString(8, modele.getLogoPath());
            stmt.setString(9, modele.getNumeroRC());
            stmt.setString(10, modele.getNumeroIF());
            stmt.setString(11, modele.getNumeroCNSS());
            stmt.setString(12, modele.getNumeroPatente());
            stmt.setString(13, modele.getNumeroTVA());
            stmt.setString(14, gson.toJson(modele.getChampsPersonnalises()));
            stmt.setBoolean(15, modele.isAfficherLogo());
            stmt.setBoolean(16, modele.isAfficherQRCode());
            stmt.setBoolean(17, modele.isAfficherConditions());
            stmt.setString(18, modele.getTextePiedPage());
            stmt.setString(19, modele.getConditionsVente());
            stmt.setString(20, modele.getCouleurPrincipale());
            stmt.setString(21, modele.getCouleurSecondaire());
            stmt.setString(22, modele.getPoliceTexte());
            stmt.setInt(23, modele.getTaillePolice());
            
            stmt.executeUpdate();
            
            // Récupérer l'ID généré
            try (Statement stmtId = getConnection().createStatement();
                 ResultSet rs = stmtId.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    modele.setId(rs.getInt(1));
                }
            }
        }
    }
    
    public void update(ModeleFacture modele) throws SQLException {
        String sql = """
            UPDATE modele_facture SET 
                nom = ?, description = ?, actif = ?, nom_entreprise = ?, 
                adresse_entreprise = ?, telephone_entreprise = ?, email_entreprise = ?, 
                logo_path = ?, numero_rc = ?, numero_if = ?, numero_cnss = ?, 
                numero_patente = ?, numero_tva = ?, champs_personnalises = ?, 
                afficher_logo = ?, afficher_qrcode = ?, afficher_conditions = ?, 
                texte_pied_page = ?, conditions_vente = ?, couleur_principale = ?, 
                couleur_secondaire = ?, police_texte = ?, taille_police = ?,
                date_modification = CURRENT_TIMESTAMP
            WHERE id = ?
        """;
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, modele.getNom());
            stmt.setString(2, modele.getDescription());
            stmt.setBoolean(3, modele.isActif());
            stmt.setString(4, modele.getNomEntreprise());
            stmt.setString(5, modele.getAdresseEntreprise());
            stmt.setString(6, modele.getTelephoneEntreprise());
            stmt.setString(7, modele.getEmailEntreprise());
            stmt.setString(8, modele.getLogoPath());
            stmt.setString(9, modele.getNumeroRC());
            stmt.setString(10, modele.getNumeroIF());
            stmt.setString(11, modele.getNumeroCNSS());
            stmt.setString(12, modele.getNumeroPatente());
            stmt.setString(13, modele.getNumeroTVA());
            stmt.setString(14, gson.toJson(modele.getChampsPersonnalises()));
            stmt.setBoolean(15, modele.isAfficherLogo());
            stmt.setBoolean(16, modele.isAfficherQRCode());
            stmt.setBoolean(17, modele.isAfficherConditions());
            stmt.setString(18, modele.getTextePiedPage());
            stmt.setString(19, modele.getConditionsVente());
            stmt.setString(20, modele.getCouleurPrincipale());
            stmt.setString(21, modele.getCouleurSecondaire());
            stmt.setString(22, modele.getPoliceTexte());
            stmt.setInt(23, modele.getTaillePolice());
            stmt.setInt(24, modele.getId());
            
            stmt.executeUpdate();
        }
    }
    
    public List<ModeleFacture> findAll() throws SQLException {
        List<ModeleFacture> modeles = new ArrayList<>();
        String sql = "SELECT * FROM modele_facture ORDER BY date_creation DESC";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                modeles.add(mapResultSetToModele(rs));
            }
        }
        return modeles;
    }
    
    public ModeleFacture findById(int id) throws SQLException {
        String sql = "SELECT * FROM modele_facture WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToModele(rs);
                }
            }
        }
        return null;
    }
    
    public ModeleFacture findActif() throws SQLException {
        String sql = "SELECT * FROM modele_facture WHERE actif = 1 LIMIT 1";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return mapResultSetToModele(rs);
            }
        }
        return null;
    }
    
    public void setActif(int id) throws SQLException {
        Connection conn = getConnection();
        boolean autoCommitOriginal = conn.getAutoCommit();
        
        try {
            conn.setAutoCommit(false);
            
            // Désactiver tous les modèles
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("UPDATE modele_facture SET actif = 0");
            }
            
            // Activer le modèle sélectionné
            try (PreparedStatement stmt = conn.prepareStatement("UPDATE modele_facture SET actif = 1 WHERE id = ?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }
            
            conn.commit();
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            throw e;
        } finally {
            try {
                conn.setAutoCommit(autoCommitOriginal);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM modele_facture WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
    
    private ModeleFacture mapResultSetToModele(ResultSet rs) throws SQLException {
        ModeleFacture modele = new ModeleFacture();
        
        modele.setId(rs.getInt("id"));
        modele.setNom(rs.getString("nom"));
        modele.setDescription(rs.getString("description"));
        modele.setActif(rs.getBoolean("actif"));
        modele.setNomEntreprise(rs.getString("nom_entreprise"));
        modele.setAdresseEntreprise(rs.getString("adresse_entreprise"));
        modele.setTelephoneEntreprise(rs.getString("telephone_entreprise"));
        modele.setEmailEntreprise(rs.getString("email_entreprise"));
        modele.setLogoPath(rs.getString("logo_path"));
        modele.setNumeroRC(rs.getString("numero_rc"));
        modele.setNumeroIF(rs.getString("numero_if"));
        modele.setNumeroCNSS(rs.getString("numero_cnss"));
        modele.setNumeroPatente(rs.getString("numero_patente"));
        modele.setNumeroTVA(rs.getString("numero_tva"));
        modele.setAfficherLogo(rs.getBoolean("afficher_logo"));
        modele.setAfficherQRCode(rs.getBoolean("afficher_qrcode"));
        modele.setAfficherConditions(rs.getBoolean("afficher_conditions"));
        modele.setTextePiedPage(rs.getString("texte_pied_page"));
        modele.setConditionsVente(rs.getString("conditions_vente"));
        modele.setCouleurPrincipale(rs.getString("couleur_principale"));
        modele.setCouleurSecondaire(rs.getString("couleur_secondaire"));
        modele.setPoliceTexte(rs.getString("police_texte"));
        modele.setTaillePolice(rs.getInt("taille_police"));
        
        // Désérialiser les champs personnalisés
        String champsJson = rs.getString("champs_personnalises");
        if (champsJson != null && !champsJson.isEmpty()) {
            List<ModeleFacture.ChampFacture> champs = gson.fromJson(champsJson, 
                new TypeToken<List<ModeleFacture.ChampFacture>>(){}.getType());
            modele.setChampsPersonnalises(champs);
        }
        
        // Dates
        String dateCreationStr = rs.getString("date_creation");
        if (dateCreationStr != null) {
            try {
                modele.setDateCreation(LocalDateTime.parse(dateCreationStr.replace(" ", "T")));
            } catch (Exception e) {
                // Ignorer si le format n'est pas valide
            }
        }
        
        String dateModificationStr = rs.getString("date_modification");
        if (dateModificationStr != null) {
            try {
                modele.setDateModification(LocalDateTime.parse(dateModificationStr.replace(" ", "T")));
            } catch (Exception e) {
                // Ignorer si le format n'est pas valide
            }
        }
        
        return modele;
    }
}