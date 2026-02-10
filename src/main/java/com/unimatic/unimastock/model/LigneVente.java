package com.unimatic.unimastock.model;

/**
 * Modèle LigneVente - Représente une ligne dans une vente
 */
public class LigneVente {
    
    private int id;
    private int idVente;
    private int idArticle;
    private Article article;
    private int quantite;
    private double prix;
    private double tva; // TVA en pourcentage (ex: 20 pour 20%)
    
    public LigneVente() {
        this.tva = 20.0; // TVA par défaut 20%
    }
    
    public LigneVente(Article article, int quantite) {
        this.article = article;
        this.idArticle = article.getId();
        this.quantite = quantite;
        this.prix = article.getPrixVente();
        this.tva = 20.0; // TVA par défaut 20%
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getIdVente() { return idVente; }
    public void setIdVente(int idVente) { this.idVente = idVente; }
    
    public int getIdArticle() { return idArticle; }
    public void setIdArticle(int idArticle) { this.idArticle = idArticle; }
    
    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }
    
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    
    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }
    
    public double getTva() { return tva; }
    public void setTva(double tva) { this.tva = tva; }
    
    public double getSousTotal() {
        return quantite * prix;
    }
    
    public double getSousTotalTTC() {
        return quantite * prix * (1 + tva / 100);
    }
    
    public double getMontantTVA() {
        return quantite * prix * (tva / 100);
    }
}
