package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.dao.VenteDAO;
import com.unimatic.unimastock.model.LigneVente;
import com.unimatic.unimastock.model.Vente;
import com.unimatic.unimastock.util.CurrencyUtil;
import com.unimatic.unimastock.util.DialogUtil;
import com.unimatic.unimastock.util.PDFGenerator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.geometry.Pos;

import java.awt.Desktop;
import java.io.File;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

/**
 * Contrôleur pour l'historique des ventes
 */
public class HistoriqueController {
    
    @FXML private TextField txtRecherche;
    @FXML private Label lblTotalVentes;
    @FXML private Label lblMontantTotal;
    
    @FXML private TableView<Vente> tableVentes;
    @FXML private TableColumn<Vente, Integer> colId;
    @FXML private TableColumn<Vente, String> colDate;
    @FXML private TableColumn<Vente, String> colClient;
    @FXML private TableColumn<Vente, String> colTelephone;
    @FXML private TableColumn<Vente, Double> colTotal;
    @FXML private TableColumn<Vente, Void> colActions;
    
    private VenteDAO venteDAO;
    private ObservableList<Vente> ventes;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    @FXML
    public void initialize() {
        venteDAO = new VenteDAO();
        ventes = FXCollections.observableArrayList();
        
        // Configuration table ventes
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDate.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getDateVente().format(DATE_FORMATTER)));
        colClient.setCellValueFactory(new PropertyValueFactory<>("nomClient"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        
        // Double-clic pour afficher les détails
        tableVentes.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Vente selected = tableVentes.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    afficherDetailsDialog(selected);
                }
            }
        });
        
        // Colonne actions avec boutons
        colActions.setCellFactory(param -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Vente vente = getTableView().getItems().get(getIndex());
                    
                    // Bouton Voir (Bleu) - Icône œil
                    Button btnVoir = new Button("👁");
                    btnVoir.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; " +
                                   "-fx-font-size: 16px; -fx-padding: 5px 12px; -fx-cursor: hand; " +
                                   "-fx-background-radius: 5px;");
                    btnVoir.setTooltip(new Tooltip("Voir les détails de la vente"));
                    btnVoir.setOnAction(event -> afficherDetailsDialog(vente));
                    
                    // Bouton PDF (Vert) - Icône document
                    Button btnPDF = new Button("📄");
                    btnPDF.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; " +
                                  "-fx-font-size: 16px; -fx-padding: 5px 12px; -fx-cursor: hand; " +
                                  "-fx-background-radius: 5px;");
                    btnPDF.setTooltip(new Tooltip("Ouvrir le PDF de la facture"));
                    btnPDF.setOnAction(event -> ouvrirPDF(vente));
                    
                    // Bouton Imprimer (Orange) - Icône imprimante
                    Button btnImprimer = new Button("🖨");
                    btnImprimer.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; " +
                                       "-fx-font-size: 16px; -fx-padding: 5px 12px; -fx-cursor: hand; " +
                                       "-fx-background-radius: 5px;");
                    btnImprimer.setTooltip(new Tooltip("Imprimer la facture directement"));
                    btnImprimer.setOnAction(event -> imprimerFacture(vente));
                    
                    // Effet hover pour tous les boutons
                    btnVoir.setOnMouseEntered(e -> btnVoir.setStyle(btnVoir.getStyle() + "-fx-opacity: 0.8;"));
                    btnVoir.setOnMouseExited(e -> btnVoir.setStyle(btnVoir.getStyle().replace("-fx-opacity: 0.8;", "")));
                    
                    btnPDF.setOnMouseEntered(e -> btnPDF.setStyle(btnPDF.getStyle() + "-fx-opacity: 0.8;"));
                    btnPDF.setOnMouseExited(e -> btnPDF.setStyle(btnPDF.getStyle().replace("-fx-opacity: 0.8;", "")));
                    
                    btnImprimer.setOnMouseEntered(e -> btnImprimer.setStyle(btnImprimer.getStyle() + "-fx-opacity: 0.8;"));
                    btnImprimer.setOnMouseExited(e -> btnImprimer.setStyle(btnImprimer.getStyle().replace("-fx-opacity: 0.8;", "")));
                    
                    javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(5, btnVoir, btnPDF, btnImprimer);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });
        
        chargerVentes();
    }
    
    private void chargerVentes() {
        try {
            ventes.clear();
            ventes.addAll(venteDAO.findAll());
            tableVentes.setItems(ventes);
            
            // Calculer statistiques
            int total = ventes.size();
            double montant = ventes.stream().mapToDouble(Vente::getTotal).sum();
            
            lblTotalVentes.setText(String.valueOf(total));
            lblMontantTotal.setText(CurrencyUtil.format(montant));
            
        } catch (SQLException e) {
            DialogUtil.showError("Erreur", "Impossible de charger l'historique: " + e.getMessage());
        }
    }
    
    @FXML
    private void actualiser() {
        chargerVentes();
    }
    
    @FXML
    private void rechercher() {
        String keyword = txtRecherche.getText().trim();
        if (keyword.isEmpty()) {
            chargerVentes();
            return;
        }
        
        try {
            ventes.clear();
            ventes.addAll(venteDAO.search(keyword));
            tableVentes.setItems(ventes);
        } catch (SQLException e) {
            DialogUtil.showError("Erreur", "Erreur lors de la recherche: " + e.getMessage());
        }
    }
    
    private void afficherDetailsDialog(Vente vente) {
        try {
            // Charger les détails complets
            Vente venteComplete = venteDAO.findById(vente.getId());
            
            if (venteComplete != null) {
                VenteDetailsDialog dialog = new VenteDetailsDialog(venteComplete);
                dialog.showAndWait();
            }
        } catch (SQLException e) {
            DialogUtil.showError("Erreur", "Impossible de charger les détails: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void ouvrirPDF(Vente vente) {
        try {
            // Utiliser le nouveau chemin relatif
            String pdfPath = "factures/facture_" + vente.getId() + ".pdf";
            File pdfFile = new File(pdfPath);
            
            if (pdfFile.exists()) {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(pdfFile);
                    DialogUtil.showSuccess("PDF ouvert", "Facture N°" + vente.getId() + " ouverte");
                } else {
                    DialogUtil.showInfo("PDF", "Fichier: " + pdfPath);
                }
            } else {
                DialogUtil.showWarning("Fichier introuvable", 
                    "La facture n'existe pas.\nChemin: " + pdfPath + "\n\nVeuillez effectuer une nouvelle vente pour générer une facture.");
            }
        } catch (Exception e) {
            DialogUtil.showError("Erreur", "Impossible d'ouvrir le PDF: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void imprimerFacture(Vente vente) {
        // Exécuter l'impression dans un thread séparé pour ne pas bloquer l'interface
        new Thread(() -> {
            try {
                // Charger les détails complets de la vente
                Vente venteComplete = venteDAO.findById(vente.getId());
                
                if (venteComplete != null) {
                    // Imprimer directement
                    PDFGenerator.imprimerFacture(venteComplete);
                    
                    // Afficher le message de succès dans le thread JavaFX
                    javafx.application.Platform.runLater(() -> {
                        DialogUtil.showSuccess("Impression", "Facture N°" + vente.getId() + " envoyée à l'imprimante");
                    });
                } else {
                    javafx.application.Platform.runLater(() -> {
                        DialogUtil.showError("Erreur", "Impossible de charger les détails de la vente");
                    });
                }
            } catch (Exception e) {
                // Afficher l'erreur dans le thread JavaFX
                javafx.application.Platform.runLater(() -> {
                    DialogUtil.showError("Erreur d'impression", 
                        "Impossible d'imprimer la facture: " + e.getMessage() + 
                        "\n\nAssurez-vous qu'une imprimante est configurée.");
                });
                e.printStackTrace();
            }
        }).start();
    }
}
