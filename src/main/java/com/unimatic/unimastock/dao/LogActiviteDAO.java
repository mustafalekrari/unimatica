package com.unimatic.unimastock.dao;

import com.unimatic.unimastock.model.LogActivite;
import com.unimatic.unimastock.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des logs d'activité
 */
public class LogActiviteDAO {
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * Enregistrer un log d'activité
     */
    public void log(String utilisateur, String action, String module, String details) {
        String sql = "INSERT INTO log_activite (utilisateur, action, module, details) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, utilisateur);
            stmt.setString(2, action);
            stmt.setString(3, module);
            stmt.setString(4, details);
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Récupérer tous les logs
     */
    public List<LogActivite> findAll() {
        List<LogActivite> logs = new ArrayList<>();
        String sql = "SELECT * FROM log_activite ORDER BY date_action DESC LIMIT 1000";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                logs.add(mapResultSetToLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }
    
    /**
     * Rechercher des logs
     */
    public List<LogActivite> search(String utilisateur, String module, String action) {
        List<LogActivite> logs = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM log_activite WHERE 1=1");
        
        if (utilisateur != null && !utilisateur.isEmpty()) {
            sql.append(" AND utilisateur LIKE ?");
        }
        if (module != null && !module.isEmpty()) {
            sql.append(" AND module = ?");
        }
        if (action != null && !action.isEmpty()) {
            sql.append(" AND action LIKE ?");
        }
        sql.append(" ORDER BY date_action DESC LIMIT 500");
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            int paramIndex = 1;
            if (utilisateur != null && !utilisateur.isEmpty()) {
                stmt.setString(paramIndex++, "%" + utilisateur + "%");
            }
            if (module != null && !module.isEmpty()) {
                stmt.setString(paramIndex++, module);
            }
            if (action != null && !action.isEmpty()) {
                stmt.setString(paramIndex++, "%" + action + "%");
            }
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                logs.add(mapResultSetToLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }
    
    /**
     * Mapper ResultSet vers LogActivite
     */
    private LogActivite mapResultSetToLog(ResultSet rs) throws SQLException {
        LogActivite log = new LogActivite();
        log.setId(rs.getInt("id"));
        
        String dateStr = rs.getString("date_action");
        if (dateStr != null) {
            log.setDateAction(LocalDateTime.parse(dateStr, FORMATTER));
        }
        
        log.setUtilisateur(rs.getString("utilisateur"));
        log.setAction(rs.getString("action"));
        log.setModule(rs.getString("module"));
        log.setDetails(rs.getString("details"));
        
        int refId = rs.getInt("reference_id");
        if (!rs.wasNull()) {
            log.setReferenceId(refId);
        }
        
        return log;
    }
}
