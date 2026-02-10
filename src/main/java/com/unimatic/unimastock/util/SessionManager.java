package com.unimatic.unimastock.util;

import com.unimatic.unimastock.model.Utilisateur;

/**
 * Gestionnaire de session utilisateur (Singleton)
 */
public class SessionManager {
    private static SessionManager instance;
    private Utilisateur utilisateurConnecte;
    
    private SessionManager() {}
    
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    public void login(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;
    }
    
    public void logout() {
        this.utilisateurConnecte = null;
    }
    
    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }
    
    public boolean isConnecte() {
        return utilisateurConnecte != null;
    }
    
    public boolean isAdmin() {
        return isConnecte() && utilisateurConnecte.isAdmin();
    }
    
    public String getUsername() {
        return isConnecte() ? utilisateurConnecte.getUsername() : "Anonyme";
    }
    
    public String getNomComplet() {
        return isConnecte() ? utilisateurConnecte.getNomComplet() : "Non connecté";
    }
}
