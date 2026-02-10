package com.unimatic.unimastock.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle de configuration pour les factures
 */
public class ModeleFacture {
    
    private int id;
    private String nom;
    private String description;
    private boolean actif;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
    
    // En-tête de la facture
    private String nomEntreprise;
    private String adresseEntreprise;
    private String telephoneEntreprise;
    private String emailEntreprise;
    private String logoPath;
    
    // Informations légales
    private String numeroRC;
    private String numeroIF;
    private String numeroCNSS;
    private String numeroPatente;
    private String numeroTVA;
    
    // Configuration des champs
    private List<ChampFacture> champsPersonnalises;
    private boolean afficherLogo;
    private boolean afficherQRCode;
    private boolean afficherConditions;
    private String textePiedPage;
    private String conditionsVente;
    
    // Mise en forme
    private String couleurPrincipale;
    private String couleurSecondaire;
    private String policeTexte;
    private int taillePolice;
    
    public ModeleFacture() {
        this.champsPersonnalises = new ArrayList<>();
        this.actif = false;
        this.afficherLogo = true;
        this.afficherQRCode = false;
        this.afficherConditions = true;
        this.couleurPrincipale = "#2196F3";
        this.couleurSecondaire = "#FFF";
        this.policeTexte = "Arial";
        this.taillePolice = 12;
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    
    public LocalDateTime getDateModification() { return dateModification; }
    public void setDateModification(LocalDateTime dateModification) { this.dateModification = dateModification; }
    
    public String getNomEntreprise() { return nomEntreprise; }
    public void setNomEntreprise(String nomEntreprise) { this.nomEntreprise = nomEntreprise; }
    
    public String getAdresseEntreprise() { return adresseEntreprise; }
    public void setAdresseEntreprise(String adresseEntreprise) { this.adresseEntreprise = adresseEntreprise; }
    
    public String getTelephoneEntreprise() { return telephoneEntreprise; }
    public void setTelephoneEntreprise(String telephoneEntreprise) { this.telephoneEntreprise = telephoneEntreprise; }
    
    public String getEmailEntreprise() { return emailEntreprise; }
    public void setEmailEntreprise(String emailEntreprise) { this.emailEntreprise = emailEntreprise; }
    
    public String getLogoPath() { return logoPath; }
    public void setLogoPath(String logoPath) { this.logoPath = logoPath; }
    
    public String getNumeroRC() { return numeroRC; }
    public void setNumeroRC(String numeroRC) { this.numeroRC = numeroRC; }
    
    public String getNumeroIF() { return numeroIF; }
    public void setNumeroIF(String numeroIF) { this.numeroIF = numeroIF; }
    
    public String getNumeroCNSS() { return numeroCNSS; }
    public void setNumeroCNSS(String numeroCNSS) { this.numeroCNSS = numeroCNSS; }
    
    public String getNumeroPatente() { return numeroPatente; }
    public void setNumeroPatente(String numeroPatente) { this.numeroPatente = numeroPatente; }
    
    public String getNumeroTVA() { return numeroTVA; }
    public void setNumeroTVA(String numeroTVA) { this.numeroTVA = numeroTVA; }
    
    public List<ChampFacture> getChampsPersonnalises() { return champsPersonnalises; }
    public void setChampsPersonnalises(List<ChampFacture> champsPersonnalises) { this.champsPersonnalises = champsPersonnalises; }
    
    public boolean isAfficherLogo() { return afficherLogo; }
    public void setAfficherLogo(boolean afficherLogo) { this.afficherLogo = afficherLogo; }
    
    public boolean isAfficherQRCode() { return afficherQRCode; }
    public void setAfficherQRCode(boolean afficherQRCode) { this.afficherQRCode = afficherQRCode; }
    
    public boolean isAfficherConditions() { return afficherConditions; }
    public void setAfficherConditions(boolean afficherConditions) { this.afficherConditions = afficherConditions; }
    
    public String getTextePiedPage() { return textePiedPage; }
    public void setTextePiedPage(String textePiedPage) { this.textePiedPage = textePiedPage; }
    
    public String getConditionsVente() { return conditionsVente; }
    public void setConditionsVente(String conditionsVente) { this.conditionsVente = conditionsVente; }
    
    public String getCouleurPrincipale() { return couleurPrincipale; }
    public void setCouleurPrincipale(String couleurPrincipale) { this.couleurPrincipale = couleurPrincipale; }
    
    public String getCouleurSecondaire() { return couleurSecondaire; }
    public void setCouleurSecondaire(String couleurSecondaire) { this.couleurSecondaire = couleurSecondaire; }
    
    public String getPoliceTexte() { return policeTexte; }
    public void setPoliceTexte(String policeTexte) { this.policeTexte = policeTexte; }
    
    public int getTaillePolice() { return taillePolice; }
    public void setTaillePolice(int taillePolice) { this.taillePolice = taillePolice; }
    
    /**
     * Classe interne pour les champs personnalisés
     */
    public static class ChampFacture {
        private String nom;
        private String libelle;
        private String type; // TEXT, NUMBER, DATE, BOOLEAN
        private String valeurDefaut;
        private boolean obligatoire;
        private int ordre;
        
        public ChampFacture() {}
        
        public ChampFacture(String nom, String libelle, String type) {
            this.nom = nom;
            this.libelle = libelle;
            this.type = type;
            this.obligatoire = false;
        }
        
        // Getters et Setters
        public String getNom() { return nom; }
        public void setNom(String nom) { this.nom = nom; }
        
        public String getLibelle() { return libelle; }
        public void setLibelle(String libelle) { this.libelle = libelle; }
        
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        public String getValeurDefaut() { return valeurDefaut; }
        public void setValeurDefaut(String valeurDefaut) { this.valeurDefaut = valeurDefaut; }
        
        public boolean isObligatoire() { return obligatoire; }
        public void setObligatoire(boolean obligatoire) { this.obligatoire = obligatoire; }
        
        public int getOrdre() { return ordre; }
        public void setOrdre(int ordre) { this.ordre = ordre; }
    }
}