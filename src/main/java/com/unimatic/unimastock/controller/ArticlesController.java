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
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Contrôleur pour la gestion des articles
 */
public class ArticlesController {
    
    @FXML private TableView<Article> tableArticles;
    @FXML private TableColumn<Article, String> colReference;
    @FXML private TableColumn<Article, String> colNom;
    @FXML private TableColumn<Article, String> colCategorie;
    @FXML private TableColumn<Article, Integer> colQuantite;
    @FXML private TableColumn<Article, Double> colPrix;
    @FXML private TableColumn<Article, Integer> colSeuilMin;
    @FXML private TableColumn<Article, String> colStatut;
    @FXML private TextField txtRecherche;
    @FXML private Label lblTotalArticles;
    
    private ArticleDAO articleDAO;
    private AchatDAO achatDAO;
    private LogActiviteDAO logDAO;
    private ObservableList<Article> articles;
    
    @FXML
    public void initialize() {
        articleDAO = new ArticleDAO();
        achatDAO = new AchatDAO();
        logDAO = new LogActiviteDAO();
        articles = FXCollections.observableArrayList();
        
        // Configuration des colonnes
        colReference.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prixVente"));
        colSeuilMin.setCellValueFactory(new PropertyValueFactory<>("seuilMin"));
        
        // Colonne statut avec couleur
        colStatut.setCellFactory(column -> new TableCell<Article, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                    setStyle("");
                } else {
                    Article article = getTableRow().getItem();
                    if (article.isStockBas()) {
                        setText("⚠️ Stock bas");
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    } else {
                        setText("✓ OK");
                        setStyle("-fx-text-fill: green;");
                    }
                }
            }
        });
        
        chargerArticles();
    }
    
    private void chargerArticles() {
        try {
            articles.clear();
            articles.addAll(articleDAO.findAll());
            tableArticles.setItems(articles);
            
            // Mettre à jour le total
            if (lblTotalArticles != null) {
                lblTotalArticles.setText(articles.size() + " articles");
            }
        } catch (SQLException e) {
            DialogUtil.showError("Erreur de chargement", "Impossible de charger les articles: " + e.getMessage());
        }
    }
    
    @FXML
    private void ajouterArticle() {
        ArticleDialog dialog = new ArticleDialog(null);
        Optional<Article> result = dialog.showAndWait();
        
        result.ifPresent(article -> {
            try {
                // Créer l'article
                articleDAO.create(article);
                
                // Créer automatiquement un enregistrement d'achat si quantité > 0
                if (article.getQuantite() > 0 && article.getPrixAchat() > 0) {
                    Achat achat = new Achat(
                        article.getId(),
                        article.getFournisseur() != null && !article.getFournisseur().isEmpty() 
                            ? article.getFournisseur() 
                            : "Non spécifié",
                        article.getQuantite(),
                        article.getPrixAchat(),
                        SessionManager.getInstance().getUsername()
                    );
                    achat.calculerTotal();
                    achatDAO.create(achat);
                }
                
                chargerArticles();
                
                // Log de l'action
                logDAO.log(SessionManager.getInstance().getUsername(), 
                          "AJOUT", "ARTICLES", 
                          "Article ajouté: " + article.getReference() + " - " + article.getNom());
                
                DialogUtil.showSuccess("Succès", "Article ajouté avec succès");
            } catch (SQLException e) {
                DialogUtil.showError("Erreur", "Impossible d'ajouter l'article: " + e.getMessage());
            }
        });
    }
    
    @FXML
    private void modifierArticle() {
        Article selected = tableArticles.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogUtil.showWarning("Aucune sélection", "Veuillez sélectionner un article à modifier");
            return;
        }
        
        ArticleDialog dialog = new ArticleDialog(selected);
        Optional<Article> result = dialog.showAndWait();
        
        result.ifPresent(article -> {
            try {
                articleDAO.update(article);
                chargerArticles();
                
                // Log de l'action
                logDAO.log(SessionManager.getInstance().getUsername(), 
                          "MODIFICATION", "ARTICLES", 
                          "Article modifié: " + article.getReference() + " - " + article.getNom());
                
                DialogUtil.showSuccess("Succès", "Article modifié avec succès");
            } catch (SQLException e) {
                DialogUtil.showError("Erreur", "Impossible de modifier l'article: " + e.getMessage());
            }
        });
    }
    
    @FXML
    private void supprimerArticle() {
        Article selected = tableArticles.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogUtil.showWarning("Aucune sélection", "Veuillez sélectionner un article à supprimer");
            return;
        }
        
        boolean confirmed = DialogUtil.showConfirmation(
            "Confirmation",
            "Êtes-vous sûr de vouloir supprimer : " + selected.getNom() + " ?"
        );
        
        if (confirmed) {
            try {
                articleDAO.delete(selected.getId());
                
                // Log de l'action
                logDAO.log(SessionManager.getInstance().getUsername(), 
                          "SUPPRESSION", "ARTICLES", 
                          "Article supprimé: " + selected.getReference() + " - " + selected.getNom());
                
                chargerArticles();
                DialogUtil.showSuccess("Succès", "Article supprimé avec succès");
            } catch (SQLException e) {
                DialogUtil.showError("Erreur", "Impossible de supprimer l'article: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void rechercher() {
        String keyword = txtRecherche.getText().trim();
        if (keyword.isEmpty()) {
            chargerArticles();
            return;
        }
        
        try {
            articles.clear();
            articles.addAll(articleDAO.search(keyword));
            tableArticles.setItems(articles);
        } catch (SQLException e) {
            DialogUtil.showError("Erreur", "Erreur lors de la recherche: " + e.getMessage());
        }
    }
    
    @FXML
    private void actualiser() {
        chargerArticles();
    }
}
