package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.dao.ArticleDAO;
import com.unimatic.unimastock.dao.LogActiviteDAO;
import com.unimatic.unimastock.dao.VenteDAO;
import com.unimatic.unimastock.model.Article;
import com.unimatic.unimastock.model.LigneVente;
import com.unimatic.unimastock.model.Vente;
import com.unimatic.unimastock.util.CurrencyUtil;
import com.unimatic.unimastock.util.DialogUtil;
import com.unimatic.unimastock.util.PDFGenerator;
import com.unimatic.unimastock.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

/**
 * Contrôleur pour le module de vente
 */
public class VenteController {
    
    @FXML private TableView<Article> tableArticlesDisponibles;
    @FXML private TableColumn<Article, String> colRefDispo;
    @FXML private TableColumn<Article, String> colNomDispo;
    @FXML private TableColumn<Article, Integer> colStockDispo;
    @FXML private TextField txtRechercheArticle;
    @FXML private TextField txtQuantite;
    
    @FXML private TableView<LigneVente> tablePanier;
    @FXML private TableColumn<LigneVente, String> colRefPanier;
    @FXML private TableColumn<LigneVente, String> colNomPanier;
    @FXML private TableColumn<LigneVente, Integer> colQtePanier;
    @FXML private TableColumn<LigneVente, Double> colPrixPanier;
    @FXML private TableColumn<LigneVente, Double> colTVAPanier;
    @FXML private TableColumn<LigneVente, Double> colTotalPanier;
    @FXML private Label lblTotal;
    
    @FXML private TextField txtNomClient;
    @FXML private TextField txtTelephone;
    @FXML private TextArea txtAdresse;
    
    private ArticleDAO articleDAO;
    private VenteDAO venteDAO;
    private LogActiviteDAO logDAO;
    private ObservableList<Article> articlesDisponibles;
    private ObservableList<LigneVente> panier;
    
    @FXML
    public void initialize() {
        articleDAO = new ArticleDAO();
        logDAO = new LogActiviteDAO();
        venteDAO = new VenteDAO();
        articlesDisponibles = FXCollections.observableArrayList();
        panier = FXCollections.observableArrayList();
        
        // Configuration table articles disponibles
        colRefDispo.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colNomDispo.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colStockDispo.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        
        // Configuration table panier
        colRefPanier.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getArticle().getReference()));
        colNomPanier.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getArticle().getNom()));
        colQtePanier.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colPrixPanier.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colTVAPanier.setCellValueFactory(new PropertyValueFactory<>("tva"));
        colTotalPanier.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getSousTotalTTC()).asObject());
        
        chargerArticles();
        
        // Listener pour la recherche
        txtRechercheArticle.textProperty().addListener((obs, oldVal, newVal) -> rechercherArticles());
    }
    
    private void chargerArticles() {
        try {
            articlesDisponibles.clear();
            articlesDisponibles.addAll(articleDAO.findAll());
            tableArticlesDisponibles.setItems(articlesDisponibles);
        } catch (SQLException e) {
            showError("Erreur", "Impossible de charger les articles: " + e.getMessage());
        }
    }
    
    private void rechercherArticles() {
        String keyword = txtRechercheArticle.getText().trim();
        if (keyword.isEmpty()) {
            chargerArticles();
            return;
        }
        
        try {
            articlesDisponibles.clear();
            articlesDisponibles.addAll(articleDAO.search(keyword));
            tableArticlesDisponibles.setItems(articlesDisponibles);
        } catch (SQLException e) {
            showError("Erreur", "Erreur lors de la recherche: " + e.getMessage());
        }
    }
    
    @FXML
    private void ajouterAuPanier() {
        Article selected = tableArticlesDisponibles.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Aucune sélection", "Veuillez sélectionner un article");
            return;
        }
        
        try {
            int quantite = Integer.parseInt(txtQuantite.getText().trim());
            
            if (quantite <= 0) {
                showWarning("Quantité invalide", "La quantité doit être supérieure à 0");
                return;
            }
            
            if (quantite > selected.getQuantite()) {
                showWarning("Stock insuffisant", 
                    "Stock disponible: " + selected.getQuantite());
                return;
            }
            
            // Dialog de confirmation du prix et TVA
            PrixConfirmationDialog dialog = new PrixConfirmationDialog(selected, quantite);
            PrixConfirmationResult result = dialog.showAndWait().orElse(null);
            
            if (result == null) {
                return; // Annulé
            }
            
            // Vérifier si l'article est déjà dans le panier
            boolean trouve = false;
            for (LigneVente ligne : panier) {
                if (ligne.getArticle().getId() == selected.getId()) {
                    ligne.setQuantite(ligne.getQuantite() + quantite);
                    ligne.setPrix(result.getPrix()); // Mettre à jour le prix HT
                    ligne.setTva(result.getTva()); // Mettre à jour la TVA
                    trouve = true;
                    break;
                }
            }
            
            if (!trouve) {
                LigneVente ligne = new LigneVente(selected, quantite);
                ligne.setPrix(result.getPrix()); // Utiliser le prix HT confirmé
                ligne.setTva(result.getTva()); // Utiliser la TVA confirmée
                panier.add(ligne);
            }
            
            tablePanier.setItems(panier);
            calculerTotal();
            txtQuantite.setText("1");
            
        } catch (NumberFormatException e) {
            showWarning("Erreur", "Quantité invalide");
        }
    }
    
    @FXML
    private void retirerDuPanier() {
        LigneVente selected = tablePanier.getSelectionModel().getSelectedItem();
        if (selected != null) {
            panier.remove(selected);
            calculerTotal();
        }
    }
    
    @FXML
    private void viderPanier() {
        panier.clear();
        calculerTotal();
    }
    
    private void calculerTotal() {
        double totalHT = panier.stream()
                .mapToDouble(LigneVente::getSousTotal)
                .sum();
        double totalTTC = panier.stream()
                .mapToDouble(LigneVente::getSousTotalTTC)
                .sum();
        lblTotal.setText(CurrencyUtil.format(totalTTC) + " TTC");
    }
    
    @FXML
    private void validerVente() {
        // Validation
        if (panier.isEmpty()) {
            showWarning("Panier vide", "Ajoutez des articles au panier");
            return;
        }
        
        String nomClient = txtNomClient.getText().trim();
        String telephone = txtTelephone.getText().trim();
        
        if (nomClient.isEmpty() || telephone.isEmpty()) {
            showWarning("Informations manquantes", 
                "Le nom et le téléphone du client sont obligatoires");
            return;
        }
        
        try {
            // Créer la vente
            Vente vente = new Vente(nomClient, telephone, txtAdresse.getText().trim());
            vente.setLignes(panier);
            vente.calculerTotal();
            
            // Enregistrer dans la BD
            venteDAO.create(vente);
            
            // Log de l'action
            logDAO.log(SessionManager.getInstance().getUsername(), 
                      "VENTE", "VENTES", 
                      "Vente créée - Client: " + nomClient + " - Total: " + CurrencyUtil.format(vente.getTotal()));
            
            // Générer la facture PDF
            PDFGenerator.genererFacture(vente);
            
            showInfo("Succès", "Vente enregistrée avec succès!\nFacture générée.");
            
            // Réinitialiser
            viderPanier();
            txtNomClient.clear();
            txtTelephone.clear();
            txtAdresse.clear();
            chargerArticles();
            
        } catch (Exception e) {
            showError("Erreur", "Erreur lors de la vente: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void showInfo(String title, String message) {
        DialogUtil.showSuccess(title, message);
    }
    
    private void showWarning(String title, String message) {
        DialogUtil.showWarning(title, message);
    }
    
    private void showError(String title, String message) {
        DialogUtil.showError(title, message);
    }
}
