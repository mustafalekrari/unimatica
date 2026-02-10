package com.unimatic.unimastock.model;

import java.time.LocalDateTime;

/**
 * Modèle Achat - Représente un achat d'article auprès d'un fournisseur
 */
public class Achat {
    
    private int id;
    private int idArticle;
    private String referenceArticle;
    private String nomArticle;
    private String fournisseur;
    private int quantite;
    private double prixAchat;
    private double total;
    private LocalDateTime dateAchat;
    private String utilisateur;
    
    public Achat() {}
    
    public Achat(int idArticle, String fournisseur, int quantite, double prixAchat, String utilisateur) {
        this.idArticle = idArticle;
        this.fournisseur = fournisseur;
        this.quantite = quantite;
        this.prixAchat = prixAchat;
        this.total = quantite * prixAchat;
        this.utilisateur = utilisateur;
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getIdArticle() { return idArticle; }
    public void setIdArticle(int idArticle) { this.idArticle = idArticle; }
    
    public String getReferenceArticle() { return referenceArticle; }
    public void setReferenceArticle(String referenceArticle) { this.referenceArticle = referenceArticle; }
    
    public String getNomArticle() { return nomArticle; }
    public void setNomArticle(String nomArticle) { this.nomArticle = nomArticle; }
    
    public String getFournisseur() { return fournisseur; }
    public void setFournisseur(String fournisseur) { this.fournisseur = fournisseur; }
    
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    
    public double getPrixAchat() { return prixAchat; }
    public void setPrixAchat(double prixAchat) { this.prixAchat = prixAchat; }
    
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    
    public LocalDateTime getDateAchat() { return dateAchat; }
    public void setDateAchat(LocalDateTime dateAchat) { this.dateAchat = dateAchat; }
    
    public String getUtilisateur() { return utilisateur; }
    public void setUtilisateur(String utilisateur) { this.utilisateur = utilisateur; }
    
    public void calculerTotal() {
        this.total = this.quantite * this.prixAchat;
    }
}
