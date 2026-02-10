package com.unimatic.unimastock.model;

import java.time.LocalDateTime;

/**
 * Modèle Article - Représente un article en stock
 */
public class Article {
    
    private int id;
    private String reference;
    private String nom;
    private String categorie;
    private int quantite;
    private double prixVente;
    private double prixAchat;
    private String fournisseur;
    private int seuilMin;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
    
    public Article() {}
    
    public Article(String reference, String nom, String categorie, 
                   int quantite, double prixVente, int seuilMin) {
        this.reference = reference;
        this.nom = nom;
        this.categorie = categorie;
        this.quantite = quantite;
        this.prixVente = prixVente;
        this.seuilMin = seuilMin;
        this.prixAchat = 0.0;
        this.fournisseur = "";
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    
    public double getPrixVente() { return prixVente; }
    public void setPrixVente(double prixVente) { this.prixVente = prixVente; }
    
    public double getPrixAchat() { return prixAchat; }
    public void setPrixAchat(double prixAchat) { this.prixAchat = prixAchat; }
    
    public String getFournisseur() { return fournisseur; }
    public void setFournisseur(String fournisseur) { this.fournisseur = fournisseur; }
    
    public int getSeuilMin() { return seuilMin; }
    public void setSeuilMin(int seuilMin) { this.seuilMin = seuilMin; }
    
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    
    public LocalDateTime getDateModification() { return dateModification; }
    public void setDateModification(LocalDateTime dateModification) { this.dateModification = dateModification; }
    
    public boolean isStockBas() {
        return quantite <= seuilMin;
    }
    
    @Override
    public String toString() {
        return reference + " - " + nom;
    }
}
