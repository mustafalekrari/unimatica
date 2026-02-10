package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.dao.LogActiviteDAO;
import com.unimatic.unimastock.dao.UtilisateurDAO;
import com.unimatic.unimastock.model.Utilisateur;
import com.unimatic.unimastock.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Contrôleur pour l'écran de connexion
 */
public class LoginController {
    
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;
    
    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private LogActiviteDAO logDAO = new LogActiviteDAO();
    
    @FXML
    public void initialize() {
        // Focus sur le champ username
        txtUsername.requestFocus();
    }
    
    @FXML
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();
        
        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }
        
        // Authentification
        Utilisateur user = utilisateurDAO.authenticate(username, password);
        
        if (user != null) {
            // Connexion réussie
            SessionManager.getInstance().login(user);
            
            // Log de connexion
            logDAO.log(user.getUsername(), "CONNEXION", "SYSTEME", 
                      "Connexion réussie - " + user.getNomComplet());
            
            // Ouvrir l'application principale
            openMainApp();
        } else {
            showError("Nom d'utilisateur ou mot de passe incorrect");
            txtPassword.clear();
            txtPassword.requestFocus();
        }
    }
    
    private void showError(String message) {
        lblError.setText("❌ " + message);
        lblError.setVisible(true);
    }
    
    private void openMainApp() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main-view.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) txtUsername.getScene().getWindow();
            Scene scene = new Scene(root, 1400, 800);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            
            stage.setScene(scene);
            stage.setTitle("UnimaStock - UNIMATICA - " + SessionManager.getInstance().getNomComplet());
            stage.setResizable(true);
            stage.setMaximized(true);
            stage.setFullScreenExitHint(""); // Pas de message de sortie plein écran
            
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur lors de l'ouverture de l'application");
        }
    }
}
