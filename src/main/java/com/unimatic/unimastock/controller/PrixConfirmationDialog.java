package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.model.Article;
import com.unimatic.unimastock.util.CurrencyUtil;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/**
 * Dialog pour confirmer/modifier le prix unitaire et la TVA lors d'une vente
 */
public class PrixConfirmationDialog extends Dialog<PrixConfirmationResult> {
    
    private TextField txtPrix;
    private TextField txtTVA;
    private Text txtPrixTTC;
    private Article article;
    
    public PrixConfirmationDialog(Article article, int quantite) {
        this.article = article;
        
        setTitle("Confirmation du prix et TVA");
        setHeaderText("Article: " + article.getNom());
        
        // Boutons
        ButtonType btnValider = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);
        
        // Contenu
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        
        // Informations article
        Text txtInfo = new Text(
            "Référence: " + article.getReference() + "\n" +
            "Quantité: " + quantite + "\n" +
            "Prix normal: " + CurrencyUtil.format(article.getPrixVente())
        );
        txtInfo.setStyle("-fx-font-size: 14px;");
        
        // Formulaire prix et TVA
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        
        Label lblPrix = new Label("Prix unitaire HT (DH):");
        lblPrix.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        txtPrix = new TextField(String.valueOf(article.getPrixVente()));
        txtPrix.setStyle("-fx-font-size: 16px; -fx-pref-width: 200px;");
        
        Label lblTVA = new Label("TVA (%):");
        lblTVA.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        txtTVA = new TextField("20");
        txtTVA.setStyle("-fx-font-size: 16px; -fx-pref-width: 200px;");
        
        Label lblPrixTTCLabel = new Label("Prix TTC:");
        lblPrixTTCLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        txtPrixTTC = new Text(calculerPrixTTC(article.getPrixVente(), 20));
        txtPrixTTC.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: #2196F3;");
        
        grid.add(lblPrix, 0, 0);
        grid.add(txtPrix, 1, 0);
        grid.add(lblTVA, 0, 1);
        grid.add(txtTVA, 1, 1);
        grid.add(lblPrixTTCLabel, 0, 2);
        grid.add(txtPrixTTC, 1, 2);
        
        // Listeners pour recalculer le prix TTC
        txtPrix.textProperty().addListener((obs, oldVal, newVal) -> updatePrixTTC());
        txtTVA.textProperty().addListener((obs, oldVal, newVal) -> updatePrixTTC());
        
        // Note
        Text txtNote = new Text("💡 Modifiez le prix HT ou la TVA si nécessaire\n" +
                               "   TVA par défaut : 20%");
        txtNote.setStyle("-fx-font-size: 12px; -fx-fill: #666;");
        
        content.getChildren().addAll(txtInfo, grid, txtNote);
        getDialogPane().setContent(content);
        
        // Focus sur le champ prix
        txtPrix.selectAll();
        txtPrix.requestFocus();
        
        // Convertir le résultat
        setResultConverter(dialogButton -> {
            if (dialogButton == btnValider) {
                try {
                    double prix = Double.parseDouble(txtPrix.getText().trim());
                    double tva = Double.parseDouble(txtTVA.getText().trim());
                    
                    if (prix <= 0) {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setContentText("Le prix doit être supérieur à 0");
                        alert.showAndWait();
                        return null;
                    }
                    
                    if (tva < 0 || tva > 100) {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setContentText("La TVA doit être entre 0 et 100%");
                        alert.showAndWait();
                        return null;
                    }
                    
                    return new PrixConfirmationResult(prix, tva);
                } catch (NumberFormatException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setContentText("Valeurs invalides");
                    alert.showAndWait();
                    return null;
                }
            }
            return null;
        });
    }
    
    private void updatePrixTTC() {
        try {
            double prix = Double.parseDouble(txtPrix.getText().trim());
            double tva = Double.parseDouble(txtTVA.getText().trim());
            txtPrixTTC.setText(calculerPrixTTC(prix, tva));
        } catch (NumberFormatException e) {
            txtPrixTTC.setText("--");
        }
    }
    
    private String calculerPrixTTC(double prixHT, double tva) {
        double prixTTC = prixHT * (1 + tva / 100);
        return CurrencyUtil.format(prixTTC);
    }
}
