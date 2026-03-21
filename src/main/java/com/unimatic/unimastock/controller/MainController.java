package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.dao.LogActiviteDAO;
import com.unimatic.unimastock.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.Parent;

import java.io.IOException;

/**
 * Contrôleur principal de l'application
 */
public class MainController {
    
    @FXML
    private StackPane contentArea;
    
    @FXML
    private Label statusLabel;
    
    @FXML
    private Label alertLabel;
    
    @FXML
    private Label lblUtilisateur;
    
    @FXML
    private Button btnLogs;
    
    @FXML
    private Button btnHistoriqueAchat;
    
    @FXML
    private Button btnEditeurFactures;
    
    @FXML
    private Button btnConfigFacture;
    
    private LogActiviteDAO logDAO = new LogActiviteDAO();
    
    @FXML
    public void initialize() {
        // Afficher l'utilisateur connecté
        SessionManager session = SessionManager.getInstance();
        if (lblUtilisateur != null) {
            lblUtilisateur.setText("👤 " + session.getNomComplet() + 
                                  " (" + (session.isAdmin() ? "Admin" : "Utilisateur") + ")");
        }
        
        // Masquer les boutons Admin si pas admin
        if (btnLogs != null) {
            btnLogs.setVisible(session.isAdmin());
            btnLogs.setManaged(session.isAdmin());
        }
        
        if (btnEditeurFactures != null) {
            btnEditeurFactures.setVisible(session.isAdmin());
            btnEditeurFactures.setManaged(session.isAdmin());
        }
        
        if (btnConfigFacture != null) {
            btnConfigFacture.setVisible(session.isAdmin());
            btnConfigFacture.setManaged(session.isAdmin());
        }
        
        showArticles();
        checkStockAlerts();
    }
    
    @FXML
    private void showArticles() {
        loadView("/fxml/articles-view.fxml");
        statusLabel.setText("Gestion des articles");
    }
    
    @FXML
    private void showVente() {
        loadView("/fxml/vente-view.fxml");
        statusLabel.setText("Nouvelle vente");
    }
    
    @FXML
    private void showHistorique() {
        loadView("/fxml/historique-view.fxml");
        statusLabel.setText("Historique des ventes");
    }
    
    @FXML
    private void showHistoriqueAchat() {
        loadView("/fxml/historique-achat-view.fxml");
        statusLabel.setText("Historique des achats");
    }
    
    @FXML
    private void showStock() {
        loadView("/fxml/stock-view.fxml");
        statusLabel.setText("État du stock");
    }
    
    @FXML
    private void showLogs() {
        if (SessionManager.getInstance().isAdmin()) {
            loadView("/fxml/logs-view.fxml");
            statusLabel.setText("Historique des activités");
        }
    }
    
    @FXML
    private void showStatistiques() {
        loadView("/fxml/statistiques-view.fxml");
        statusLabel.setText("Statistiques financières");
    }
    
    @FXML
    private void showGestionIntelligente() {
        loadView("/fxml/gestion-intelligente-view.fxml");
        statusLabel.setText("Gestion intelligente du stock");
    }
    
    @FXML
    private void showEditeurFactures() {
        if (SessionManager.getInstance().isAdmin()) {
            loadView("/fxml/editeur-modele-facture.fxml");
            statusLabel.setText("Éditeur de modèles de factures");
        }
    }
    
    @FXML
    private void showConfigFacture() {
        if (SessionManager.getInstance().isAdmin()) {
            loadView("/fxml/configuration-facture.fxml");
            statusLabel.setText("Configuration des factures");
        }
    }
    
    @FXML
    private void handleLogout() {
        logDAO.log(SessionManager.getInstance().getUsername(), 
                  "DECONNEXION", "SYSTEME", "Déconnexion");
        
        SessionManager.getInstance().logout();
        
        // Retour à l'écran de login
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login-view.fxml"));
            Parent root = loader.load();
            contentArea.getScene().setRoot(root);
            contentArea.getScene().getWindow().setWidth(500);
            contentArea.getScene().getWindow().setHeight(650);
            contentArea.getScene().getWindow().centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Erreur de chargement de la vue");
        }
    }
    
    private void checkStockAlerts() {
        // TODO: Vérifier les alertes de stock bas
        alertLabel.setText("");
    }
}
