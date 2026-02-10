package com.unimatic.unimastock.model;

import java.time.LocalDateTime;

/**
 * Modèle Log d'activité
 */
public class LogActivite {
    private int id;
    private LocalDateTime dateAction;
    private String utilisateur;
    private String action;
    private String module;
    private String details;
    private Integer referenceId;
    
    public LogActivite() {}
    
    public LogActivite(String utilisateur, String action, String module, String details) {
        this.utilisateur = utilisateur;
        this.action = action;
        this.module = module;
        this.details = details;
        this.dateAction = LocalDateTime.now();
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public LocalDateTime getDateAction() { return dateAction; }
    public void setDateAction(LocalDateTime dateAction) { this.dateAction = dateAction; }
    
    public String getUtilisateur() { return utilisateur; }
    public void setUtilisateur(String utilisateur) { this.utilisateur = utilisateur; }
    
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    
    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    
    public Integer getReferenceId() { return referenceId; }
    public void setReferenceId(Integer referenceId) { this.referenceId = referenceId; }
}
