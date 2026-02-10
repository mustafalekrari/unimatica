package com.unimatic.unimastock.util;

import java.io.*;
import java.util.Properties;

/**
 * Gestionnaire de configuration pour UnimaStock
 * Permet de configurer l'emplacement de la base de données
 */
public class ConfigurationManager {
    
    private static ConfigurationManager instance;
    private Properties config;
    private static final String CONFIG_FILE = "unimastock.properties";
    
    // Types de configuration
    public enum ModeStockage {
        LOCAL, RESEAU, SERVEUR
    }
    
    private ConfigurationManager() {
        config = new Properties();
        charger();
    }
    
    public static ConfigurationManager getInstance() {
        if (instance == null) {
            instance = new ConfigurationManager();
        }
        return instance;
    }
    
    /**
     * Vérifie si c'est le premier démarrage (pas de configuration)
     */
    public boolean isPremierDemarrage() {
        return !new File(CONFIG_FILE).exists() || 
               config.getProperty("mode.stockage") == null;
    }
    
    /**
     * Configure le mode local
     */
    public void setModeLocal() {
        config.setProperty("mode.stockage", "LOCAL");
        config.setProperty("db.path", "database/stock.db");
        config.setProperty("db.type", "sqlite");
    }
    
    /**
     * Configure le mode réseau partagé
     */
    public void setModeReseau(String cheminReseau) {
        config.setProperty("mode.stockage", "RESEAU");
        
        // Normaliser le chemin
        String chemin = cheminReseau.replace("\\", "/");
        if (!chemin.endsWith("/")) {
            chemin += "/";
        }
        
        config.setProperty("db.path", chemin + "UnimaStock/stock.db");
        config.setProperty("db.type", "sqlite");
        config.setProperty("reseau.chemin", cheminReseau);
    }
    
    /**
     * Configure le mode serveur de base de données
     */
    public void setModeServeur(String host, String port, String database, 
                              String username, String password) {
        config.setProperty("mode.stockage", "SERVEUR");
        config.setProperty("db.type", "mysql");
        config.setProperty("db.host", host);
        config.setProperty("db.port", port);
        config.setProperty("db.name", database);
        config.setProperty("db.username", username);
        config.setProperty("db.password", password);
        
        // Construire l'URL JDBC
        String url = String.format("jdbc:mysql://%s:%s/%s", host, port, database);
        config.setProperty("db.url", url);
    }
    
    /**
     * Récupère le mode de stockage actuel
     */
    public ModeStockage getModeStockage() {
        String mode = config.getProperty("mode.stockage", "LOCAL");
        return ModeStockage.valueOf(mode);
    }
    
    /**
     * Récupère le chemin de la base de données
     */
    public String getCheminBaseDonnees() {
        return config.getProperty("db.path", "database/stock.db");
    }
    
    /**
     * Récupère l'URL de connexion pour la base
     */
    public String getUrlConnexion() {
        String type = config.getProperty("db.type", "sqlite");
        
        if ("sqlite".equals(type)) {
            String path = getCheminBaseDonnees();
            return "jdbc:sqlite:" + path;
        } else if ("mysql".equals(type)) {
            return config.getProperty("db.url");
        }
        
        return "jdbc:sqlite:database/stock.db"; // Fallback
    }
    
    /**
     * Récupère les informations de connexion serveur
     */
    public String getServeurUsername() {
        return config.getProperty("db.username", "");
    }
    
    public String getServeurPassword() {
        return config.getProperty("db.password", "");
    }
    
    /**
     * Sauvegarde la configuration
     */
    public void sauvegarder() throws IOException {
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            config.store(fos, "Configuration UnimaStock - Généré automatiquement");
        }
        
        // Créer le dossier de base si nécessaire
        if (getModeStockage() == ModeStockage.RESEAU) {
            creerDossierReseau();
        }
    }
    
    /**
     * Charge la configuration existante
     */
    private void charger() {
        File configFile = new File(CONFIG_FILE);
        if (configFile.exists()) {
            try (FileInputStream fis = new FileInputStream(configFile)) {
                config.load(fis);
            } catch (IOException e) {
                System.err.println("Erreur lors du chargement de la configuration: " + e.getMessage());
            }
        }
    }
    
    /**
     * Crée le dossier réseau si nécessaire
     */
    private void creerDossierReseau() {
        if (getModeStockage() == ModeStockage.RESEAU) {
            String chemin = config.getProperty("reseau.chemin");
            File dossierUnimaStock = new File(chemin, "UnimaStock");
            
            if (!dossierUnimaStock.exists()) {
                boolean created = dossierUnimaStock.mkdirs();
                if (created) {
                    System.out.println("✓ Dossier UnimaStock créé: " + dossierUnimaStock.getAbsolutePath());
                } else {
                    System.err.println("✗ Impossible de créer le dossier: " + dossierUnimaStock.getAbsolutePath());
                }
            }
        }
    }
    
    /**
     * Affiche la configuration actuelle (pour debug)
     */
    public void afficherConfiguration() {
        System.out.println("=== CONFIGURATION UNIMASTOCK ===");
        System.out.println("Mode: " + getModeStockage());
        System.out.println("Chemin DB: " + getCheminBaseDonnees());
        System.out.println("URL Connexion: " + getUrlConnexion());
        
        if (getModeStockage() == ModeStockage.RESEAU) {
            System.out.println("Chemin réseau: " + config.getProperty("reseau.chemin"));
        }
        
        System.out.println("================================");
    }
}