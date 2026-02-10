package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.dao.LogActiviteDAO;
import com.unimatic.unimastock.model.LogActivite;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Contrôleur pour l'historique des logs (Admin uniquement)
 */
public class LogsController {
    
    @FXML private TextField txtUtilisateur;
    @FXML private ComboBox<String> cmbModule;
    @FXML private TextField txtAction;
    @FXML private Label lblTotalLogs;
    
    @FXML private TableView<LogActivite> tableLogs;
    @FXML private TableColumn<LogActivite, String> colDate;
    @FXML private TableColumn<LogActivite, String> colUtilisateur;
    @FXML private TableColumn<LogActivite, String> colModule;
    @FXML private TableColumn<LogActivite, String> colAction;
    @FXML private TableColumn<LogActivite, String> colDetails;
    
    private LogActiviteDAO logDAO = new LogActiviteDAO();
    private ObservableList<LogActivite> logs = FXCollections.observableArrayList();
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    
    @FXML
    public void initialize() {
        // Configuration des colonnes
        colDate.setCellValueFactory(cellData -> {
            if (cellData.getValue().getDateAction() != null) {
                return new javafx.beans.property.SimpleStringProperty(
                    cellData.getValue().getDateAction().format(DATE_FORMATTER)
                );
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });
        
        colUtilisateur.setCellValueFactory(new PropertyValueFactory<>("utilisateur"));
        colModule.setCellValueFactory(new PropertyValueFactory<>("module"));
        colAction.setCellValueFactory(new PropertyValueFactory<>("action"));
        colDetails.setCellValueFactory(new PropertyValueFactory<>("details"));
        
        // Modules disponibles
        cmbModule.setItems(FXCollections.observableArrayList(
            "TOUS", "SYSTEME", "ARTICLES", "VENTES", "STOCK"
        ));
        cmbModule.setValue("TOUS");
        
        // Charger les données
        chargerLogs();
    }
    
    @FXML
    private void actualiser() {
        chargerLogs();
    }
    
    @FXML
    private void rechercher() {
        String utilisateur = txtUtilisateur.getText().trim();
        String module = cmbModule.getValue();
        String action = txtAction.getText().trim();
        
        if (module.equals("TOUS")) {
            module = null;
        }
        
        List<LogActivite> resultats = logDAO.search(
            utilisateur.isEmpty() ? null : utilisateur,
            module,
            action.isEmpty() ? null : action
        );
        
        logs.setAll(resultats);
        tableLogs.setItems(logs);
        lblTotalLogs.setText(String.valueOf(logs.size()));
    }
    
    @FXML
    private void reinitialiser() {
        txtUtilisateur.clear();
        txtAction.clear();
        cmbModule.setValue("TOUS");
        chargerLogs();
    }
    
    private void chargerLogs() {
        List<LogActivite> allLogs = logDAO.findAll();
        logs.setAll(allLogs);
        tableLogs.setItems(logs);
        lblTotalLogs.setText(String.valueOf(logs.size()));
    }
}
