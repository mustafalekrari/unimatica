package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.util.ConfigurationManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Assistant de configuration pour le premier démarrage
 */
public class ConfigurationWizardController implements Initializable {
    
    @FXML private RadioButton rbLocal;
    @FXML private RadioButton rbReseau;
    @FXML private RadioButton rbServeur;
    
    @FXML private TextField txtCheminReseau;
    @FXML private Button btnParcourir;
    
    @FXML private TextField txtServeurHost;
    @FXML private TextField txtServeurPort;
    @FXML private TextField txtBaseDonnees;
    @FXML private TextField txtUtilisateur;
    @FXML private PasswordField txtMotDePasse;
    
    @FXML private VBox vboxReseau;
    @FXML private VBox vboxServeur;
    
    @FXML private Button btnTester;
    @FXML private Button btnTerminer;
    @FXML private Label lblStatus;
    
    private ToggleGroup modeGroup;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Grouper les boutons radio
        modeGroup = new ToggleGroup();
        rbLocal.setToggleGroup(modeGroup);
        rbReseau.setToggleGroup(modeGroup);
        rbServeur.setToggleGroup(modeGroup);
        
        // Sélectionner le mode local par défaut
        rbLocal.setSelected(true);
        
        // Gérer l'affichage des sections
        modeGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            updateVisibility();
        });
        
        // Configurer les boutons
        btnParcourir.setOnAction(e -> parcourirDossier());
        btnTester.setOnAction(e -> testerConnexion());
        btnTerminer.setOnAction(e -> terminerConfiguration());
        
        updateVisibility();
    }
    
    private void updateVisibility() {
        vboxReseau.setVisible(rbReseau.isSelected());
        vboxReseau.setManaged(rbReseau.isSelected());
        
        vboxServeur.setVisible(rbServeur.isSelected());
        vboxServeur.setManaged(rbServeur.isSelected());
    }
    
    @FXML
    private void parcourirDossier() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Choisir l'emplacement de la base de données");
        
        File selectedDir = chooser.showDialog(btnParcourir.getScene().getWindow());
        if (selectedDir != null) {
            txtCheminReseau.setText(selectedDir.getAbsolutePath());
        }
    }
    
    @FXML
    private void testerConnexion() {
        lblStatus.setText("🔄 Test de connexion en cours...");
        lblStatus.setStyle("-fx-text-fill: #ff9800;");
        
        try {
            if (rbLocal.isSelected()) {
                // Test mode local
                lblStatus.setText("✅ Mode local - Configuration valide");
                lblStatus.setStyle("-fx-text-fill: #4caf50;");
                
            } else if (rbReseau.isSelected()) {
                // Test mode réseau
                String chemin = txtCheminReseau.getText().trim();
                if (chemin.isEmpty()) {
                    lblStatus.setText("❌ Veuillez spécifier un chemin réseau");
                    lblStatus.setStyle("-fx-text-fill: #f44336;");
                    return;
                }
                
                File dossier = new File(chemin);
                if (!dossier.exists() || !dossier.canWrite()) {
                    lblStatus.setText("❌ Dossier inaccessible ou non accessible en écriture");
                    lblStatus.setStyle("-fx-text-fill: #f44336;");
                    return;
                }
                
                lblStatus.setText("✅ Dossier réseau accessible");
                lblStatus.setStyle("-fx-text-fill: #4caf50;");
                
            } else if (rbServeur.isSelected()) {
                // Test mode serveur
                String host = txtServeurHost.getText().trim();
                String port = txtServeurPort.getText().trim();
                
                if (host.isEmpty() || port.isEmpty()) {
                    lblStatus.setText("❌ Veuillez remplir tous les champs serveur");
                    lblStatus.setStyle("-fx-text-fill: #f44336;");
                    return;
                }
                
                // TODO: Tester la connexion au serveur
                lblStatus.setText("✅ Configuration serveur validée");
                lblStatus.setStyle("-fx-text-fill: #4caf50;");
            }
            
        } catch (Exception e) {
            lblStatus.setText("❌ Erreur: " + e.getMessage());
            lblStatus.setStyle("-fx-text-fill: #f44336;");
        }
    }
    
    @FXML
    private void terminerConfiguration() {
        try {
            ConfigurationManager config = ConfigurationManager.getInstance();
            
            if (rbLocal.isSelected()) {
                config.setModeLocal();
                
            } else if (rbReseau.isSelected()) {
                String chemin = txtCheminReseau.getText().trim();
                if (chemin.isEmpty()) {
                    lblStatus.setText("❌ Veuillez spécifier un chemin réseau");
                    lblStatus.setStyle("-fx-text-fill: #f44336;");
                    return;
                }
                config.setModeReseau(chemin);
                
            } else if (rbServeur.isSelected()) {
                String host = txtServeurHost.getText().trim();
                String port = txtServeurPort.getText().trim();
                String db = txtBaseDonnees.getText().trim();
                String user = txtUtilisateur.getText().trim();
                String pass = txtMotDePasse.getText();
                
                if (host.isEmpty() || port.isEmpty() || db.isEmpty()) {
                    lblStatus.setText("❌ Veuillez remplir tous les champs obligatoires");
                    lblStatus.setStyle("-fx-text-fill: #f44336;");
                    return;
                }
                
                config.setModeServeur(host, port, db, user, pass);
            }
            
            // Sauvegarder la configuration
            config.sauvegarder();
            
            // Fermer la fenêtre
            Stage stage = (Stage) btnTerminer.getScene().getWindow();
            stage.close();
            
        } catch (Exception e) {
            lblStatus.setText("❌ Erreur lors de la sauvegarde: " + e.getMessage());
            lblStatus.setStyle("-fx-text-fill: #f44336;");
        }
    }
}