package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.model.Article;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

/**
 * Dialog pour ajouter/modifier un article
 */
public class ArticleDialog extends Dialog<Article> {
    
    private TextField txtReference;
    private TextField txtNom;
    private TextField txtCategorie;
    private TextField txtQuantite;
    private TextField txtPrix;
    private TextField txtPrixAchat;
    private TextField txtFournisseur;
    private TextField txtSeuilMin;
    
    private Article article;
    
    public ArticleDialog(Article article) {
        this.article = article;
        
        setTitle(article == null ? "Ajouter un article" : "Modifier l'article");
        setHeaderText(article == null ? "Saisir les informations de l'article" : "Modifier les informations");
        
        // Boutons
        ButtonType btnValider = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);
        
        // Formulaire
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        txtReference = new TextField();
        txtNom = new TextField();
        txtCategorie = new TextField();
        txtQuantite = new TextField("0");
        txtPrixAchat = new TextField("0.0");
        txtFournisseur = new TextField();
        txtPrix = new TextField("0.0");
        txtSeuilMin = new TextField("5");
        
        grid.add(new Label("Référence:"), 0, 0);
        grid.add(txtReference, 1, 0);
        grid.add(new Label("Nom:"), 0, 1);
        grid.add(txtNom, 1, 1);
        grid.add(new Label("Catégorie:"), 0, 2);
        grid.add(txtCategorie, 1, 2);
        grid.add(new Label("Quantité:"), 0, 3);
        grid.add(txtQuantite, 1, 3);
        grid.add(new Label("Fournisseur:"), 0, 4);
        grid.add(txtFournisseur, 1, 4);
        grid.add(new Label("Prix d'achat (DH):"), 0, 5);
        grid.add(txtPrixAchat, 1, 5);
        grid.add(new Label("Prix de vente (DH):"), 0, 6);
        grid.add(txtPrix, 1, 6);
        grid.add(new Label("Seuil minimum:"), 0, 7);
        grid.add(txtSeuilMin, 1, 7);
        
        getDialogPane().setContent(grid);
        
        // Pré-remplir si modification
        if (article != null) {
            txtReference.setText(article.getReference());
            txtNom.setText(article.getNom());
            txtCategorie.setText(article.getCategorie());
            txtQuantite.setText(String.valueOf(article.getQuantite()));
            txtFournisseur.setText(article.getFournisseur() != null ? article.getFournisseur() : "");
            txtPrixAchat.setText(String.valueOf(article.getPrixAchat()));
            txtPrix.setText(String.valueOf(article.getPrixVente()));
            txtSeuilMin.setText(String.valueOf(article.getSeuilMin()));
        }
        
        // Convertir le résultat
        setResultConverter(dialogButton -> {
            if (dialogButton == btnValider) {
                try {
                    Article result = article != null ? article : new Article();
                    result.setReference(txtReference.getText().trim());
                    result.setNom(txtNom.getText().trim());
                    result.setCategorie(txtCategorie.getText().trim());
                    result.setQuantite(Integer.parseInt(txtQuantite.getText().trim()));
                    result.setFournisseur(txtFournisseur.getText().trim());
                    result.setPrixAchat(Double.parseDouble(txtPrixAchat.getText().trim()));
                    result.setPrixVente(Double.parseDouble(txtPrix.getText().trim()));
                    result.setSeuilMin(Integer.parseInt(txtSeuilMin.getText().trim()));
                    return result;
                } catch (NumberFormatException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setContentText("Erreur de saisie: vérifiez les valeurs numériques");
                    alert.showAndWait();
                    return null;
                }
            }
            return null;
        });
    }
}
