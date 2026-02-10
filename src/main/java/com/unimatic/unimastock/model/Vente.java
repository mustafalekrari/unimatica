package com.unimatic.unimastock.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle Vente - Représente une vente
 */
public class Vente {
    
    private int id;
    private String nomClient;
    private String telephone;
    private String adresse;
    private LocalDateTime dateVente;
    private double total;
    private List<LigneVente> lignes;
    
    public Vente() {
        this.lignes = new ArrayList<>();
        this.dateVente = LocalDateTime.now();
    }
    
    public Vente(String nomClient, String telephone, String adresse) {
        this();
        this.nomClient = nomClient;
        this.telephone = telephone;
        this.adresse = adresse;
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }
    
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    
    public LocalDateTime getDateVente() { return dateVente; }
    public void setDateVente(LocalDateTime dateVente) { this.dateVente = dateVente; }
    
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    
    public List<LigneVente> getLignes() { return lignes; }
    public void setLignes(List<LigneVente> lignes) { this.lignes = lignes; }
    
    public void addLigne(LigneVente ligne) {
        this.lignes.add(ligne);
        calculerTotal();
    }
    
    public void calculerTotal() {
        this.total = lignes.stream()
                .mapToDouble(l -> l.getQuantite() * l.getPrix())
                .sum();
    }
}
