package com.unimatic.unimastock.model;

/**
 * Modèle Utilisateur
 */
public class Utilisateur {
    private int id;
    private String username;
    private String password;
    private String nomComplet;
    private Role role;
    private boolean actif;
    
    public enum Role {
        ADMIN, USER
    }
    
    public Utilisateur() {}
    
    public Utilisateur(int id, String username, String nomComplet, Role role) {
        this.id = id;
        this.username = username;
        this.nomComplet = nomComplet;
        this.role = role;
        this.actif = true;
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }
    
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
    
    @Override
    public String toString() {
        return nomComplet + " (" + username + ")";
    }
}
