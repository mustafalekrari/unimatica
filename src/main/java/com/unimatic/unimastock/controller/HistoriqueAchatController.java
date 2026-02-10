package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.dao.AchatDAO;
import com.unimatic.unimastock.model.Achat;
import com.unimatic.unimastock.util.CurrencyUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

/**
 * Contrôleur pour l'historique des achats
 */
public class HistoriqueAchatController {
    
    @FXML private TableView<Achat> tableAchats;
    @FXML private TableColumn<Achat, String> colDate;
    @FXML private TableColumn<Achat, String> colReference;
    @FXML private TableColumn<Achat, String> colNom;
    @FXML private TableColumn<Achat, String> colFournisseur;
    @FXML private TableColumn<Achat, Integer> colQuantite;
    @FXML private TableColumn<Achat, Double> colPrixAchat;
    @FXML private TableColumn<Achat, Double> colTotal;
    @FXML private TableColumn<Achat, String> colUtilisateur;
    
    @FXML private TextField txtRecherche;
    @FXML private Text lblTotalAchats;
    @FXML private Text lblNombreAchats;
    
    private AchatDAO achatDAO;
    private ObservableList<Achat> achats;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    @FXML
    public void initialize() {
        achatDAO = new AchatDAO();
        achats = FXCollections.observableArrayList();
        
        // Configuration des colonnes
        colDate.setCellValueFactory(cellData -> {
            if (cellData.getValue().getDateAchat() != null) {
                return new javafx.beans.property.SimpleStringProperty(
                    cellData.getValue().getDateAchat().format(dateFormatter)
                );
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });
        
        colReference.setCellValueFactory(new PropertyValueFactory<>("referenceArticle"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomArticle"));
        colFournisseur.setCellValueFactory(new PropertyValueFactory<>("fournisseur"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colPrixAchat.setCellValueFactory(new PropertyValueFactory<>("prixAchat"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colUtilisateur.setCellValueFactory(new PropertyValueFactory<>("utilisateur"));
        
        // Formatage des colonnes de prix
        colPrixAchat.setCellFactory(col -> new javafx.scene.control.TableCell<>() {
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
        
        colTotal.setCellFactory(col -> new javafx.scene.control.TableCell<>() {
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
        
        // Listener pour la recherche
        txtRecherche.textProperty().addListener((obs, oldVal, newVal) -> rechercher());
        
        chargerAchats();
        chargerStatistiques();
    }
    
    private void chargerAchats() {
        try {
            achats.clear();
            achats.addAll(achatDAO.findAll());
            tableAchats.setItems(achats);
            System.out.println("✓ Historique d'achat chargé: " + achats.size() + " achats trouvés");
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors du chargement des achats: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void rechercher() {
        String keyword = txtRecherche.getText().trim();
        if (keyword.isEmpty()) {
            chargerAchats();
            return;
        }
        
        try {
            achats.clear();
            achats.addAll(achatDAO.search(keyword));
            tableAchats.setItems(achats);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void chargerStatistiques() {
        try {
            double total = achatDAO.getTotalAchats();
            int nombre = achatDAO.getCountAchats();
            
            lblTotalAchats.setText(CurrencyUtil.format(total));
            lblNombreAchats.setText(String.valueOf(nombre));
            System.out.println("✓ Statistiques d'achat chargées: " + nombre + " achats, total: " + total + " DH");
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors du chargement des statistiques: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void actualiser() {
        chargerAchats();
        chargerStatistiques();
        txtRecherche.clear();
    }
}
