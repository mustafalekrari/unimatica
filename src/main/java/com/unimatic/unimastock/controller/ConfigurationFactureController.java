package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.util.DialogUtil;
import com.unimatic.unimastock.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.ResourceBundle;

/**
 * Contrôleur pour la configuration des informations de facture
 */
public class ConfigurationFactureController implements Initializable {
    
    @FXML private TextField txtNomEntreprise;
    @FXML private TextField txtDescription;
    @FXML private TextField txtAdresse;
    @FXML private TextField txtResponsable;
    @FXML private TextField txtTelephone;
    @FXML private TextField txtFax;
    @FXML private TextField txtEmail;
    @FXML private TextField txtICE;
    @FXML private TextField txtRC;
    @FXML private VBox vboxChampsPersonnalises;
    
    private static final String CONFIG_FILE = "facture.properties";
    private List<ChampPersonnalise> champsPersonnalises = new ArrayList<>();
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Vérifier les permissions admin
        if (!SessionManager.getInstance().isAdmin()) {
            DialogUtil.showError("Accès refusé", "Cette fonctionnalité est réservée aux administrateurs");
            return;
        }
        
        chargerConfiguration();
        afficherChampsPersonnalises();
    }
    
    private void chargerConfiguration() {
        Properties props = new Properties();
        try (FileInputStream input = new FileInputStream(CONFIG_FILE)) {
            props.load(input);
            
            txtNomEntreprise.setText(props.getProperty("company.name", "UNIMATICA"));
            txtDescription.setText(props.getProperty("company.description", "Pièces de Machines Pneumatiques"));
            txtAdresse.setText(props.getProperty("company.address", "123 Boulevard Mohammed V, Casablanca 20000, Maroc"));
            txtResponsable.setText(props.getProperty("company.responsable", "M. Ahmed BENNANI"));
            txtTelephone.setText(props.getProperty("company.phone", "+212 5 22 XX XX XX"));
            txtFax.setText(props.getProperty("company.fax", "+212 5 22 XX XX XX"));
            txtEmail.setText(props.getProperty("company.email", "contact@unimatica.ma"));
            txtICE.setText(props.getProperty("company.ice", "000000000000000"));
            txtRC.setText(props.getProperty("company.rc", "12345"));
            
            // Charger les champs personnalisés
            chargerChampsPersonnalises(props);
            
        } catch (IOException e) {
            // Fichier n'existe pas encore, utiliser les valeurs par défaut
            txtNomEntreprise.setText("UNIMATICA");
            txtDescription.setText("Pièces de Machines Pneumatiques");
            txtAdresse.setText("123 Boulevard Mohammed V, Casablanca 20000, Maroc");
            txtResponsable.setText("M. Ahmed BENNANI");
            txtTelephone.setText("+212 5 22 XX XX XX");
            txtFax.setText("+212 5 22 XX XX XX");
            txtEmail.setText("contact@unimatica.ma");
            txtICE.setText("000000000000000");
            txtRC.setText("12345");
        }
    }
    
    private void chargerChampsPersonnalises(Properties props) {
        champsPersonnalises.clear();
        int i = 1;
        while (props.containsKey("custom.field." + i + ".label")) {
            String label = props.getProperty("custom.field." + i + ".label");
            String value = props.getProperty("custom.field." + i + ".value", "");
            champsPersonnalises.add(new ChampPersonnalise(label, value));
            i++;
        }
    }
    
    private void afficherChampsPersonnalises() {
        vboxChampsPersonnalises.getChildren().clear();
        
        for (int i = 0; i < champsPersonnalises.size(); i++) {
            ChampPersonnalise champ = champsPersonnalises.get(i);
            HBox hbox = creerLigneChampPersonnalise(champ, i);
            vboxChampsPersonnalises.getChildren().add(hbox);
        }
    }
    
    private HBox creerLigneChampPersonnalise(ChampPersonnalise champ, int index) {
        HBox hbox = new HBox(10);
        hbox.setPadding(new Insets(5));
        hbox.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 5;");
        
        TextField txtLabel = new TextField(champ.getLabel());
        txtLabel.setPromptText("Libellé (ex: SIRET)");
        txtLabel.setPrefWidth(150);
        txtLabel.textProperty().addListener((obs, oldVal, newVal) -> champ.setLabel(newVal));
        
        TextField txtValue = new TextField(champ.getValue());
        txtValue.setPromptText("Valeur (ex: 123 456 789 00012)");
        txtValue.setPrefWidth(200);
        txtValue.textProperty().addListener((obs, oldVal, newVal) -> champ.setValue(newVal));
        
        Button btnSupprimer = new Button("🗑️");
        btnSupprimer.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
        btnSupprimer.setOnAction(e -> {
            champsPersonnalises.remove(index);
            afficherChampsPersonnalises();
        });
        
        hbox.getChildren().addAll(
            new Label("Libellé:"), txtLabel,
            new Label("Valeur:"), txtValue,
            btnSupprimer
        );
        
        return hbox;
    }
    
    @FXML
    private void ajouterChampPersonnalise() {
        champsPersonnalises.add(new ChampPersonnalise("Nouveau champ", ""));
        afficherChampsPersonnalises();
    }
    
    @FXML
    private void sauvegarder() {
        try {
            Properties props = new Properties();
            props.setProperty("company.name", txtNomEntreprise.getText().trim());
            props.setProperty("company.description", txtDescription.getText().trim());
            props.setProperty("company.address", txtAdresse.getText().trim());
            props.setProperty("company.responsable", txtResponsable.getText().trim());
            props.setProperty("company.phone", txtTelephone.getText().trim());
            props.setProperty("company.fax", txtFax.getText().trim());
            props.setProperty("company.email", txtEmail.getText().trim());
            props.setProperty("company.ice", txtICE.getText().trim());
            props.setProperty("company.rc", txtRC.getText().trim());
            
            // Sauvegarder les champs personnalisés
            for (int i = 0; i < champsPersonnalises.size(); i++) {
                ChampPersonnalise champ = champsPersonnalises.get(i);
                if (!champ.getLabel().trim().isEmpty()) {
                    props.setProperty("custom.field." + (i + 1) + ".label", champ.getLabel().trim());
                    props.setProperty("custom.field." + (i + 1) + ".value", champ.getValue().trim());
                }
            }
            
            try (FileOutputStream output = new FileOutputStream(CONFIG_FILE)) {
                props.store(output, "Configuration des informations de facture - UNIMATICA");
            }
            
            DialogUtil.showSuccess("Succès", "Configuration sauvegardée avec succès !");
            
        } catch (IOException e) {
            DialogUtil.showError("Erreur", "Impossible de sauvegarder la configuration: " + e.getMessage());
        }
    }
    
    @FXML
    private void reinitialiser() {
        txtNomEntreprise.setText("UNIMATICA");
        txtDescription.setText("Pièces de Machines Pneumatiques");
        txtAdresse.setText("123 Boulevard Mohammed V, Casablanca 20000, Maroc");
        txtResponsable.setText("M. Ahmed BENNANI");
        txtTelephone.setText("+212 5 22 XX XX XX");
        txtFax.setText("+212 5 22 XX XX XX");
        txtEmail.setText("contact@unimatica.ma");
        txtICE.setText("000000000000000");
        txtRC.setText("12345");
        
        champsPersonnalises.clear();
        afficherChampsPersonnalises();
    }
    
    /**
     * Classe pour représenter un champ personnalisé
     */
    private static class ChampPersonnalise {
        private String label;
        private String value;
        
        public ChampPersonnalise(String label, String value) {
            this.label = label;
            this.value = value;
        }
        
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        
        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
    }
}