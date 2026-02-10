package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.model.LigneVente;
import com.unimatic.unimastock.model.Vente;
import com.unimatic.unimastock.util.CurrencyUtil;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.time.format.DateTimeFormatter;

/**
 * Dialog pour afficher les détails d'une vente
 */
public class VenteDetailsDialog extends Dialog<Void> {
    
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    public VenteDetailsDialog(Vente vente) {
        setTitle("Détails de la vente #" + vente.getId());
        setHeaderText("Facture N° " + vente.getId());
        
        // Bouton Fermer
        ButtonType btnFermer = new ButtonType("Fermer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().add(btnFermer);
        
        // Contenu
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setPrefWidth(700);
        
        // Informations client
        GridPane gridClient = new GridPane();
        gridClient.setHgap(15);
        gridClient.setVgap(10);
        gridClient.setStyle("-fx-background-color: #f5f5f5; -fx-padding: 15; -fx-background-radius: 5;");
        
        Text titleClient = new Text("👤 Informations Client");
        titleClient.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        addInfoRow(gridClient, 0, "Client:", vente.getNomClient());
        addInfoRow(gridClient, 1, "Téléphone:", vente.getTelephone());
        addInfoRow(gridClient, 2, "Adresse:", vente.getAdresse() != null ? vente.getAdresse() : "-");
        addInfoRow(gridClient, 3, "Date:", vente.getDateVente() != null ? 
            vente.getDateVente().format(dateFormatter) : "-");
        
        // Tableau des articles
        Text titleArticles = new Text("📦 Articles vendus");
        titleArticles.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        TableView<LigneVente> tableArticles = new TableView<>();
        tableArticles.setPrefHeight(250);
        
        TableColumn<LigneVente, String> colRef = new TableColumn<>("Référence");
        colRef.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getArticle().getReference()));
        colRef.setPrefWidth(100);
        
        TableColumn<LigneVente, String> colNom = new TableColumn<>("Article");
        colNom.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getArticle().getNom()));
        colNom.setPrefWidth(250);
        
        TableColumn<LigneVente, Integer> colQte = new TableColumn<>("Quantité");
        colQte.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colQte.setPrefWidth(80);
        
        TableColumn<LigneVente, Double> colPrix = new TableColumn<>("Prix Unit.");
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colPrix.setPrefWidth(100);
        colPrix.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double prix, boolean empty) {
                super.updateItem(prix, empty);
                if (empty || prix == null) {
                    setText(null);
                } else {
                    setText(CurrencyUtil.format(prix));
                }
            }
        });
        
        TableColumn<LigneVente, Double> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getSousTotal()).asObject());
        colTotal.setPrefWidth(120);
        colTotal.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double total, boolean empty) {
                super.updateItem(total, empty);
                if (empty || total == null) {
                    setText(null);
                } else {
                    setText(CurrencyUtil.format(total));
                    setStyle("-fx-font-weight: bold;");
                }
            }
        });
        
        tableArticles.getColumns().addAll(colRef, colNom, colQte, colPrix, colTotal);
        tableArticles.getItems().addAll(vente.getLignes());
        
        // Total
        GridPane gridTotal = new GridPane();
        gridTotal.setHgap(15);
        gridTotal.setVgap(5);
        gridTotal.setStyle("-fx-background-color: #e3f2fd; -fx-padding: 15; -fx-background-radius: 5;");
        
        Text lblTotal = new Text("Total:");
        lblTotal.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        Text txtTotal = new Text(CurrencyUtil.format(vente.getTotal()));
        txtTotal.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-fill: #2196F3;");
        
        gridTotal.add(lblTotal, 0, 0);
        gridTotal.add(txtTotal, 1, 0);
        
        // Assembler le contenu
        content.getChildren().addAll(
            titleClient,
            gridClient,
            titleArticles,
            tableArticles,
            gridTotal
        );
        
        getDialogPane().setContent(content);
    }
    
    private void addInfoRow(GridPane grid, int row, String label, String value) {
        Text lblText = new Text(label);
        lblText.setStyle("-fx-font-weight: bold;");
        
        Text valText = new Text(value);
        valText.setStyle("-fx-font-size: 14px;");
        
        grid.add(lblText, 0, row);
        grid.add(valText, 1, row);
    }
}
