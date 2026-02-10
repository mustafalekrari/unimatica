package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.dao.AchatDAO;
import com.unimatic.unimastock.dao.ArticleDAO;
import com.unimatic.unimastock.dao.LogActiviteDAO;
import com.unimatic.unimastock.model.Achat;
import com.unimatic.unimastock.model.Article;
import com.unimatic.unimastock.util.DialogUtil;
import com.unimatic.unimastock.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Contrôleur pour la gestion des achats
 */
public class AchatController implements Initializable {
    
    @FXML private ComboBox<Article> cmbArticle;
    @FXML private TextField txtFournisseur;
    @FXML private TextField txtQuantite;
    @FXML private TextField txtPrixAchat;
    @FXML private Label lblTotal;
    @FXML private Button btnAjouter;
    @FXML private Button btnCalculer;
    
    @FXML private TableView<Achat> tableAchats;
    @FXML private TableColumn<Achat, String> colReference;
    @FXML private TableColumn<Achat, String> colNom;
    @FXML private TableColumn<Achat, String> colFournisseur;
    @FXML private TableColumn<Achat, Integer> colQuantite;
    @FXML private TableColumn<Achat, Double> colPrixAchat;
    @FXML private TableColumn<Achat, Double> colTotal;
    @FXML private TableColumn<Achat, String> colDate;
    
    private AchatDAO achatDAO;
    private ArticleDAO articleDAO;
    private LogActiviteDAO logDAO;
    private DecimalFormat formatMontant;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        achatDAO = new AchatDAO();
        articleDAO = new ArticleDAO();
        logDAO = new LogActiviteDAO();
        formatMontant = new DecimalFormat("#,##0.00");
        
        setupTableColumns();
        setupEventHandlers();
        chargerArticles();
        chargerAchats();
    }
    
    private void setupTableColumns() {
        colReference.setCellValueFactory(new PropertyValueFactory<>("referenceArticle"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomArticle"));
        colFournisseur.setCellValueFactory(new PropertyValueFactory<>("fournisseur"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colPrixAchat.setCellValueFactory(new PropertyValueFactory<>("prixAchat"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateAchat"));
        
        // Formatage des colonnes monétaires
        colPrixAchat.setCellFactory(col -> new TableCell<Achat, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatMontant.format(item) + " MAD");
                }
            }
        });
        
        colTotal.setCellFactory(col -> new TableCell<Achat, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatMontant.format(item) + " MAD");
                }
            }
        });
    }
    
    private void setupEventHandlers() {
        // Calcul automatique du total
        txtQuantite.textProperty().addListener((obs, oldVal, newVal) -> calculerTotal());
        txtPrixAchat.textProperty().addListener((obs, oldVal, newVal) -> calculerTotal());
        
        btnCalculer.setOnAction(e -> calculerTotal());
        btnAjouter.setOnAction(e -> ajouterAchat());
    }
    
    private void chargerArticles() {
        try {
            List<Article> articles = articleDAO.findAll();
            ObservableList<Article> articlesList = FXCollections.observableArrayList(articles);
            cmbArticle.setItems(articlesList);
            
            // Affichage personnalisé dans la ComboBox
            cmbArticle.setCellFactory(listView -> new ListCell<Article>() {
                @Override
                protected void updateItem(Article item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getReference() + " - " + item.getNom());
                    }
                }
            });
            
            cmbArticle.setButtonCell(new ListCell<Article>() {
                @Override
                protected void updateItem(Article item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getReference() + " - " + item.getNom());
                    }
                }
            });
            
        } catch (SQLException e) {
            DialogUtil.showError("Erreur", "Impossible de charger les articles: " + e.getMessage());
        }
    }
    
    private void chargerAchats() {
        try {
            List<Achat> achats = achatDAO.findAll();
            ObservableList<Achat> achatsList = FXCollections.observableArrayList(achats);
            tableAchats.setItems(achatsList);
        } catch (SQLException e) {
            DialogUtil.showError("Erreur", "Impossible de charger les achats: " + e.getMessage());
        }
    }
    
    @FXML
    private void calculerTotal() {
        try {
            String quantiteStr = txtQuantite.getText().trim();
            String prixStr = txtPrixAchat.getText().trim();
            
            if (!quantiteStr.isEmpty() && !prixStr.isEmpty()) {
                int quantite = Integer.parseInt(quantiteStr);
                double prix = Double.parseDouble(prixStr);
                double total = quantite * prix;
                
                lblTotal.setText(formatMontant.format(total) + " MAD");
                lblTotal.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
            } else {
                lblTotal.setText("0.00 MAD");
                lblTotal.setStyle("-fx-text-fill: #757575;");
            }
        } catch (NumberFormatException e) {
            lblTotal.setText("Erreur de calcul");
            lblTotal.setStyle("-fx-text-fill: #d32f2f;");
        }
    }
    
    @FXML
    private void ajouterAchat() {
        try {
            // Validation des champs
            if (!validerChamps()) {
                return;
            }
            
            // Créer l'achat
            Article article = cmbArticle.getValue();
            String fournisseur = txtFournisseur.getText().trim();
            int quantite = Integer.parseInt(txtQuantite.getText().trim());
            double prixAchat = Double.parseDouble(txtPrixAchat.getText().trim());
            String utilisateur = SessionManager.getInstance().getUsername();
            
            Achat achat = new Achat(article.getId(), fournisseur, quantite, prixAchat, utilisateur);
            
            // Enregistrer en base
            achatDAO.create(achat);
            
            // Mettre à jour le stock
            article.setQuantite(article.getQuantite() + quantite);
            articleDAO.update(article);
            
            // Log de l'activité
            logDAO.log(utilisateur, "ACHAT", "STOCK", 
                      String.format("Achat de %d %s chez %s", quantite, article.getNom(), fournisseur));
            
            // Actualiser l'affichage
            chargerAchats();
            viderChamps();
            
            DialogUtil.showSuccess("Succès", 
                String.format("Achat enregistré avec succès!\nStock mis à jour: +%d %s\n\nConsultez l'historique d'achat pour voir le détail.", 
                             quantite, article.getNom()));
            
        } catch (SQLException e) {
            DialogUtil.showError("Erreur", "Impossible d'enregistrer l'achat: " + e.getMessage());
        } catch (NumberFormatException e) {
            DialogUtil.showError("Erreur", "Veuillez saisir des valeurs numériques valides");
        }
    }
    
    private boolean validerChamps() {
        if (cmbArticle.getValue() == null) {
            DialogUtil.showWarning("Validation", "Veuillez sélectionner un article");
            return false;
        }
        
        if (txtFournisseur.getText().trim().isEmpty()) {
            DialogUtil.showWarning("Validation", "Veuillez saisir le nom du fournisseur");
            return false;
        }
        
        try {
            int quantite = Integer.parseInt(txtQuantite.getText().trim());
            if (quantite <= 0) {
                DialogUtil.showWarning("Validation", "La quantité doit être positive");
                return false;
            }
        } catch (NumberFormatException e) {
            DialogUtil.showWarning("Validation", "Veuillez saisir une quantité valide");
            return false;
        }
        
        try {
            double prix = Double.parseDouble(txtPrixAchat.getText().trim());
            if (prix <= 0) {
                DialogUtil.showWarning("Validation", "Le prix d'achat doit être positif");
                return false;
            }
        } catch (NumberFormatException e) {
            DialogUtil.showWarning("Validation", "Veuillez saisir un prix d'achat valide");
            return false;
        }
        
        return true;
    }
    
    private void viderChamps() {
        cmbArticle.setValue(null);
        txtFournisseur.clear();
        txtQuantite.clear();
        txtPrixAchat.clear();
        lblTotal.setText("0.00 MAD");
        lblTotal.setStyle("-fx-text-fill: #757575;");
    }
    
    @FXML
    private void actualiser() {
        chargerAchats();
    }
}