package com.unimatic.unimastock.controller;

/**
 * Classe pour retourner le prix et la TVA du dialog de confirmation
 */
public class PrixConfirmationResult {
    private final double prix;
    private final double tva;
    
    public PrixConfirmationResult(double prix, double tva) {
        this.prix = prix;
        this.tva = tva;
    }
    
    public double getPrix() { return prix; }
    public double getTva() { return tva; }
    public double getPrixTTC() { return prix * (1 + tva / 100); }
}
