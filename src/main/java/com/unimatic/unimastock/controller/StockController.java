package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.dao.ArticleDAO;
import com.unimatic.unimastock.model.Article;
import com.unimatic.unimastock.util.DialogUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Contrôleur pour l'état du stock - Version simplifiée
 */
public class StockController implements Initializable {
    
    @FXML private Label lblTotalArticles;
    @FXML private Label lblStockBas;
    @FXML private Label lblQuantiteTotale;
    @FXML private TableView<Article> tableStockBas;
    @FXML private TableColumn<Article, String> colReference;
    @FXML private TableColumn<Article, String> colNom;
    @FXML private TableColumn<Article, String> colCategorie;
    @FXML private TableColumn<Article, Integer> colQuantite;
    @FXML private TableColumn<Article, Integer> colSeuilMin;
    @FXML private TableColumn<Article, String> colStatut;
    
    private ArticleDAO articleDAO;
    private ObservableList<Article> articlesStockBas;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        articleDAO = new ArticleDAO();
        articlesStockBas = FXCollections.observableArrayList();
        
        setupTableColumns();
        actualiser();
    }
    
    private void setupTableColumns() {
        colReference.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colSeuilMin.setCellValueFactory(new PropertyValueFactory<>("seuilMin"));
        
        // Colonne statut avec formatage conditionnel
        colStatut.setCellFactory(col -> new TableCell<Article, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                    setStyle("");
                } else {
                    Article article = getTableRow().getItem();
                    if (article.getQuantite() <= 0) {
                        setText("🔴 Rupture");
                        setStyle("-fx-text-fill: #d32f2f; -fx-font-weight: bold;");
                    } else if (article.isStockBas()) {
                        setText("🟡 Stock Bas");
                        setStyle("-fx-text-fill: #f57c00; -fx-font-weight: bold;");
                    } else {
                        setText("🟢 OK");
                        setStyle("-fx-text-fill: #388e3c; -fx-font-weight: bold;");
                    }
                }
            }
        });
        
        // Formatage conditionnel pour la quantité
        colQuantite.setCellFactory(col -> new TableCell<Article, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    Article article = getTableRow() != null ? getTableRow().getItem() : null;
                    if (article != null) {
                        if (item <= 0) {
                            setStyle("-fx-text-fill: #d32f2f; -fx-font-weight: bold;");
                        } else if (article.isStockBas()) {
                            setStyle("-fx-text-fill: #f57c00; -fx-font-weight: bold;");
                        } else {
                            setStyle("-fx-text-fill: #388e3c;");
                        }
                    }
                }
            }
        });
    }
    
    @FXML
    private void actualiser() {
        try {
            // Charger tous les articles
            List<Article> tousArticles = articleDAO.findAll();
            
            // Calculer les statistiques de stock uniquement
            int totalArticles = tousArticles.size();
            long nbStockBas = tousArticles.stream().filter(Article::isStockBas).count();
            int quantiteTotale = tousArticles.stream().mapToInt(Article::getQuantite).sum();
            
            // Mettre à jour les labels
            lblTotalArticles.setText(String.valueOf(totalArticles));
            lblStockBas.setText(String.valueOf(nbStockBas));
            lblQuantiteTotale.setText(String.valueOf(quantiteTotale));
            
            // Appliquer des styles selon les valeurs
            if (nbStockBas > 0) {
                lblStockBas.setStyle("-fx-text-fill: #f57c00; -fx-font-weight: bold;");
            } else {
                lblStockBas.setStyle("-fx-text-fill: #388e3c; -fx-font-weight: bold;");
            }
            
            // Charger les articles en stock bas dans le tableau
            articlesStockBas.clear();
            articlesStockBas.addAll(articleDAO.findStockBas());
            tableStockBas.setItems(articlesStockBas);
            
            System.out.println("✓ État du stock actualisé - " + totalArticles + " articles, " + nbStockBas + " en stock bas");
            
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de l'actualisation du stock: " + e.getMessage());
            DialogUtil.showError("Erreur", "Impossible de charger les données du stock: " + e.getMessage());
        }
    }
}
