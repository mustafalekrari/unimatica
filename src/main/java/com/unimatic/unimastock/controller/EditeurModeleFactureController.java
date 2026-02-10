package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.dao.ModeleFactureDAO;
import com.unimatic.unimastock.model.ModeleFacture;
import com.unimatic.unimastock.util.DialogUtil;
import com.unimatic.unimastock.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

/**
 * Contrôleur simplifié pour l'éditeur de modèles de factures
 */
public class EditeurModeleFactureController implements Initializable {
    
    // Onglets
    @FXML private TabPane tabPane;
    @FXML private Tab tabListe;
    @FXML private Tab tabEditeur;
    
    // Liste des modèles
    @FXML private TableView<ModeleFacture> tableModeles;
    @FXML private TableColumn<ModeleFacture, String> colNom;
    @FXML private TableColumn<ModeleFacture, String> colDescription;
    @FXML private TableColumn<ModeleFacture, Boolean> colActif;
    @FXML private TableColumn<ModeleFacture, String> colDateCreation;
    
    // Boutons de gestion
    @FXML private Button btnNouveauModele;
    @FXML private Button btnModifierModele;
    @FXML private Button btnSupprimerModele;
    @FXML private Button btnActiverModele;
    @FXML private Button btnDupliquerModele;
    
    // Éditeur - Informations générales
    @FXML private TextField txtNomModele;
    @FXML private TextArea txtDescriptionModele;
    @FXML private CheckBox chkActif;
    
    // Éditeur - Informations entreprise
    @FXML private TextField txtNomEntreprise;
    @FXML private TextArea txtAdresseEntreprise;
    @FXML private TextField txtTelephoneEntreprise;
    @FXML private TextField txtEmailEntreprise;
    @FXML private TextField txtLogoPath;
    @FXML private Button btnChoisirLogo;
    
    // Éditeur - Informations légales
    @FXML private TextField txtNumeroRC;
    @FXML private TextField txtNumeroIF;
    @FXML private TextField txtNumeroCNSS;
    @FXML private TextField txtNumeroPatente;
    @FXML private TextField txtNumeroTVA;
    
    // Éditeur - Options d'affichage
    @FXML private CheckBox chkAfficherLogo;
    @FXML private CheckBox chkAfficherQRCode;
    @FXML private CheckBox chkAfficherConditions;
    
    // Éditeur - Textes personnalisés
    @FXML private TextArea txtTextePiedPage;
    @FXML private TextArea txtConditionsVente;
    
    // Éditeur - Mise en forme
    @FXML private ColorPicker colorPrincipale;
    @FXML private ColorPicker colorSecondaire;
    @FXML private ComboBox<String> cmbPolice;
    @FXML private Spinner<Integer> spinTaillePolice;
    
    // Boutons d'action
    @FXML private Button btnSauvegarder;
    @FXML private Button btnAnnuler;
    @FXML private Button btnPrevisualiser;
    @FXML private Button btnAjouterChamp;
    
    private ModeleFactureDAO modeleDAO;
    private ModeleFacture modeleEnCours;
    private ObservableList<ModeleFacture> listeModeles;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("🎨 Initialisation de l'éditeur de modèles de factures...");
        
        // Vérifier les permissions admin
        if (!SessionManager.getInstance().isAdmin()) {
            DialogUtil.showError("Accès refusé", "Cette fonctionnalité est réservée aux administrateurs");
            return;
        }
        
        try {
            modeleDAO = new ModeleFactureDAO();
            listeModeles = FXCollections.observableArrayList();
            
            setupTableColumns();
            setupEventHandlers();
            setupFormControls();
            chargerModeles();
            
            // Sélectionner l'onglet liste par défaut
            tabPane.getSelectionModel().select(tabListe);
            
            System.out.println("✅ Éditeur de modèles initialisé avec succès");
            
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'initialisation: " + e.getMessage());
            e.printStackTrace();
            DialogUtil.showError("Erreur d'initialisation", "Impossible d'initialiser l'éditeur: " + e.getMessage());
        }
    }
    
    private void setupTableColumns() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colActif.setCellValueFactory(new PropertyValueFactory<>("actif"));
        colDateCreation.setCellValueFactory(new PropertyValueFactory<>("dateCreation"));
        
        // Formatter la colonne actif
        colActif.setCellFactory(col -> new TableCell<ModeleFacture, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item ? "✅ Actif" : "⚪ Inactif");
                    setStyle(item ? "-fx-text-fill: #4caf50;" : "-fx-text-fill: #757575;");
                }
            }
        });
        
        tableModeles.setItems(listeModeles);
    }
    
    private void setupEventHandlers() {
        // Boutons de gestion
        if (btnNouveauModele != null) btnNouveauModele.setOnAction(e -> nouveauModele());
        if (btnModifierModele != null) btnModifierModele.setOnAction(e -> modifierModele());
        if (btnSupprimerModele != null) btnSupprimerModele.setOnAction(e -> supprimerModele());
        if (btnActiverModele != null) btnActiverModele.setOnAction(e -> activerModele());
        if (btnDupliquerModele != null) btnDupliquerModele.setOnAction(e -> dupliquerModele());
        
        // Boutons d'édition
        if (btnChoisirLogo != null) btnChoisirLogo.setOnAction(e -> choisirLogo());
        if (btnAjouterChamp != null) btnAjouterChamp.setOnAction(e -> ajouterChampPersonnalise());
        if (btnSauvegarder != null) btnSauvegarder.setOnAction(e -> sauvegarderModele());
        if (btnAnnuler != null) btnAnnuler.setOnAction(e -> annulerEdition());
        if (btnPrevisualiser != null) btnPrevisualiser.setOnAction(e -> previsualiserModele());
        
        // Sélection dans le tableau
        if (tableModeles != null) {
            tableModeles.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                boolean hasSelection = newVal != null;
                if (btnModifierModele != null) btnModifierModele.setDisable(!hasSelection);
                if (btnSupprimerModele != null) btnSupprimerModele.setDisable(!hasSelection || (newVal != null && newVal.isActif()));
                if (btnActiverModele != null) btnActiverModele.setDisable(!hasSelection || (newVal != null && newVal.isActif()));
                if (btnDupliquerModele != null) btnDupliquerModele.setDisable(!hasSelection);
            });
        }
    }
    
    private void setupFormControls() {
        // Polices disponibles
        if (cmbPolice != null) {
            ObservableList<String> polices = FXCollections.observableArrayList(
                "Arial", "Times New Roman", "Calibri", "Verdana", "Tahoma", "Georgia"
            );
            cmbPolice.setItems(polices);
            cmbPolice.setValue("Arial");
        }
        
        // Spinner pour la taille de police
        if (spinTaillePolice != null) {
            spinTaillePolice.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(8, 24, 12));
        }
        
        // Couleurs par défaut
        if (colorPrincipale != null) colorPrincipale.setValue(javafx.scene.paint.Color.web("#2196F3"));
        if (colorSecondaire != null) colorSecondaire.setValue(javafx.scene.paint.Color.WHITE);
    }
    
    private void chargerModeles() {
        try {
            System.out.println("🔄 Chargement des modèles...");
            listeModeles.clear();
            listeModeles.addAll(modeleDAO.findAll());
            System.out.println("✅ " + listeModeles.size() + " modèles chargés");
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors du chargement des modèles: " + e.getMessage());
            DialogUtil.showError("Erreur", "Impossible de charger les modèles: " + e.getMessage());
        }
    }
    
    @FXML
    private void nouveauModele() {
        System.out.println("➕ Création d'un nouveau modèle");
        modeleEnCours = new ModeleFacture();
        modeleEnCours.setNom("Nouveau Modèle");
        modeleEnCours.setDescription("Description du modèle");
        
        // Valeurs par défaut
        modeleEnCours.setNomEntreprise("UNIMATICA");
        modeleEnCours.setAdresseEntreprise("Casablanca, Maroc");
        modeleEnCours.setTelephoneEntreprise("+212 XXX XXX XXX");
        modeleEnCours.setEmailEntreprise("contact@unimatica.ma");
        
        chargerModeleEnFormulaire();
        if (tabPane != null) tabPane.getSelectionModel().select(tabEditeur);
    }
    
    @FXML
    private void modifierModele() {
        ModeleFacture selected = tableModeles.getSelectionModel().getSelectedItem();
        if (selected != null) {
            System.out.println("✏️ Modification du modèle: " + selected.getNom());
            modeleEnCours = selected;
            chargerModeleEnFormulaire();
            if (tabPane != null) tabPane.getSelectionModel().select(tabEditeur);
        }
    }
    
    @FXML
    private void supprimerModele() {
        ModeleFacture selected = tableModeles.getSelectionModel().getSelectedItem();
        if (selected != null && !selected.isActif()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation");
            alert.setHeaderText("Supprimer le modèle");
            alert.setContentText("Êtes-vous sûr de vouloir supprimer ce modèle ?");
            
            if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                try {
                    modeleDAO.delete(selected.getId());
                    chargerModeles();
                    DialogUtil.showSuccess("Succès", "Modèle supprimé avec succès");
                } catch (SQLException e) {
                    DialogUtil.showError("Erreur", "Impossible de supprimer le modèle: " + e.getMessage());
                }
            }
        }
    }
    
    @FXML
    private void activerModele() {
        ModeleFacture selected = tableModeles.getSelectionModel().getSelectedItem();
        if (selected != null && !selected.isActif()) {
            try {
                modeleDAO.setActif(selected.getId());
                chargerModeles();
                DialogUtil.showSuccess("Succès", "Modèle activé avec succès");
            } catch (SQLException e) {
                DialogUtil.showError("Erreur", "Impossible d'activer le modèle: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void dupliquerModele() {
        ModeleFacture selected = tableModeles.getSelectionModel().getSelectedItem();
        if (selected != null) {
            modeleEnCours = new ModeleFacture();
            // Copier les propriétés essentielles
            modeleEnCours.setNom(selected.getNom() + " (Copie)");
            modeleEnCours.setDescription(selected.getDescription());
            modeleEnCours.setNomEntreprise(selected.getNomEntreprise());
            modeleEnCours.setAdresseEntreprise(selected.getAdresseEntreprise());
            modeleEnCours.setTelephoneEntreprise(selected.getTelephoneEntreprise());
            modeleEnCours.setEmailEntreprise(selected.getEmailEntreprise());
            modeleEnCours.setActif(false);
            
            chargerModeleEnFormulaire();
            if (tabPane != null) tabPane.getSelectionModel().select(tabEditeur);
        }
    }
    
    private void chargerModeleEnFormulaire() {
        if (modeleEnCours == null) return;
        
        System.out.println("📝 Chargement du modèle en formulaire: " + modeleEnCours.getNom());
        
        // Informations générales
        if (txtNomModele != null) txtNomModele.setText(modeleEnCours.getNom());
        if (txtDescriptionModele != null) txtDescriptionModele.setText(modeleEnCours.getDescription());
        if (chkActif != null) chkActif.setSelected(modeleEnCours.isActif());
        
        // Informations entreprise
        if (txtNomEntreprise != null) txtNomEntreprise.setText(modeleEnCours.getNomEntreprise());
        if (txtAdresseEntreprise != null) txtAdresseEntreprise.setText(modeleEnCours.getAdresseEntreprise());
        if (txtTelephoneEntreprise != null) txtTelephoneEntreprise.setText(modeleEnCours.getTelephoneEntreprise());
        if (txtEmailEntreprise != null) txtEmailEntreprise.setText(modeleEnCours.getEmailEntreprise());
        if (txtLogoPath != null) txtLogoPath.setText(modeleEnCours.getLogoPath());
        
        // Informations légales
        if (txtNumeroRC != null) txtNumeroRC.setText(modeleEnCours.getNumeroRC());
        if (txtNumeroIF != null) txtNumeroIF.setText(modeleEnCours.getNumeroIF());
        if (txtNumeroCNSS != null) txtNumeroCNSS.setText(modeleEnCours.getNumeroCNSS());
        if (txtNumeroPatente != null) txtNumeroPatente.setText(modeleEnCours.getNumeroPatente());
        if (txtNumeroTVA != null) txtNumeroTVA.setText(modeleEnCours.getNumeroTVA());
        
        // Options d'affichage
        if (chkAfficherLogo != null) chkAfficherLogo.setSelected(modeleEnCours.isAfficherLogo());
        if (chkAfficherQRCode != null) chkAfficherQRCode.setSelected(modeleEnCours.isAfficherQRCode());
        if (chkAfficherConditions != null) chkAfficherConditions.setSelected(modeleEnCours.isAfficherConditions());
        
        // Textes personnalisés
        if (txtTextePiedPage != null) txtTextePiedPage.setText(modeleEnCours.getTextePiedPage());
        if (txtConditionsVente != null) txtConditionsVente.setText(modeleEnCours.getConditionsVente());
        
        // Mise en forme
        if (colorPrincipale != null && modeleEnCours.getCouleurPrincipale() != null) {
            try {
                colorPrincipale.setValue(javafx.scene.paint.Color.web(modeleEnCours.getCouleurPrincipale()));
            } catch (Exception e) {
                colorPrincipale.setValue(javafx.scene.paint.Color.web("#2196F3"));
            }
        }
        if (colorSecondaire != null && modeleEnCours.getCouleurSecondaire() != null) {
            try {
                colorSecondaire.setValue(javafx.scene.paint.Color.web(modeleEnCours.getCouleurSecondaire()));
            } catch (Exception e) {
                colorSecondaire.setValue(javafx.scene.paint.Color.WHITE);
            }
        }
        if (cmbPolice != null) cmbPolice.setValue(modeleEnCours.getPoliceTexte() != null ? modeleEnCours.getPoliceTexte() : "Arial");
        if (spinTaillePolice != null) spinTaillePolice.getValueFactory().setValue(modeleEnCours.getTaillePolice() > 0 ? modeleEnCours.getTaillePolice() : 12);
    }
    
    @FXML
    private void choisirLogo() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir le logo");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"),
            new FileChooser.ExtensionFilter("Tous les fichiers", "*.*")
        );
        
        File selectedFile = fileChooser.showOpenDialog(btnChoisirLogo.getScene().getWindow());
        if (selectedFile != null && txtLogoPath != null) {
            txtLogoPath.setText(selectedFile.getAbsolutePath());
        }
    }
    
    @FXML
    private void ajouterChampPersonnalise() {
        DialogUtil.showInfo("Champs personnalisés", "Fonctionnalité des champs personnalisés à venir dans une prochaine version");
    }
    
    @FXML
    private void sauvegarderModele() {
        try {
            System.out.println("💾 Sauvegarde du modèle...");
            
            if (modeleEnCours == null) {
                DialogUtil.showError("Erreur", "Aucun modèle à sauvegarder");
                return;
            }
            
            // Récupérer les valeurs du formulaire
            sauvegarderFormulaireVersModele();
            
            if (modeleEnCours.getId() == 0) {
                // Nouveau modèle
                modeleDAO.create(modeleEnCours);
                System.out.println("✅ Nouveau modèle créé avec ID: " + modeleEnCours.getId());
                DialogUtil.showSuccess("Succès", "Modèle créé avec succès");
            } else {
                // Modification
                modeleDAO.update(modeleEnCours);
                System.out.println("✅ Modèle mis à jour: " + modeleEnCours.getId());
                DialogUtil.showSuccess("Succès", "Modèle mis à jour avec succès");
            }
            
            chargerModeles();
            if (tabPane != null) tabPane.getSelectionModel().select(tabListe);
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la sauvegarde: " + e.getMessage());
            e.printStackTrace();
            DialogUtil.showError("Erreur", "Impossible de sauvegarder le modèle: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Erreur inattendue: " + e.getMessage());
            e.printStackTrace();
            DialogUtil.showError("Erreur", "Erreur inattendue: " + e.getMessage());
        }
    }
    
    private void sauvegarderFormulaireVersModele() {
        if (txtNomModele != null) modeleEnCours.setNom(txtNomModele.getText());
        if (txtDescriptionModele != null) modeleEnCours.setDescription(txtDescriptionModele.getText());
        if (chkActif != null) modeleEnCours.setActif(chkActif.isSelected());
        
        if (txtNomEntreprise != null) modeleEnCours.setNomEntreprise(txtNomEntreprise.getText());
        if (txtAdresseEntreprise != null) modeleEnCours.setAdresseEntreprise(txtAdresseEntreprise.getText());
        if (txtTelephoneEntreprise != null) modeleEnCours.setTelephoneEntreprise(txtTelephoneEntreprise.getText());
        if (txtEmailEntreprise != null) modeleEnCours.setEmailEntreprise(txtEmailEntreprise.getText());
        if (txtLogoPath != null) modeleEnCours.setLogoPath(txtLogoPath.getText());
        
        if (txtNumeroRC != null) modeleEnCours.setNumeroRC(txtNumeroRC.getText());
        if (txtNumeroIF != null) modeleEnCours.setNumeroIF(txtNumeroIF.getText());
        if (txtNumeroCNSS != null) modeleEnCours.setNumeroCNSS(txtNumeroCNSS.getText());
        if (txtNumeroPatente != null) modeleEnCours.setNumeroPatente(txtNumeroPatente.getText());
        if (txtNumeroTVA != null) modeleEnCours.setNumeroTVA(txtNumeroTVA.getText());
        
        if (chkAfficherLogo != null) modeleEnCours.setAfficherLogo(chkAfficherLogo.isSelected());
        if (chkAfficherQRCode != null) modeleEnCours.setAfficherQRCode(chkAfficherQRCode.isSelected());
        if (chkAfficherConditions != null) modeleEnCours.setAfficherConditions(chkAfficherConditions.isSelected());
        
        if (txtTextePiedPage != null) modeleEnCours.setTextePiedPage(txtTextePiedPage.getText());
        if (txtConditionsVente != null) modeleEnCours.setConditionsVente(txtConditionsVente.getText());
        
        if (colorPrincipale != null) {
            String couleur = colorPrincipale.getValue().toString().replace("0x", "#");
            modeleEnCours.setCouleurPrincipale(couleur);
        }
        if (colorSecondaire != null) {
            String couleur = colorSecondaire.getValue().toString().replace("0x", "#");
            modeleEnCours.setCouleurSecondaire(couleur);
        }
        if (cmbPolice != null) modeleEnCours.setPoliceTexte(cmbPolice.getValue());
        if (spinTaillePolice != null) modeleEnCours.setTaillePolice(spinTaillePolice.getValue());
    }
    
    @FXML
    private void annulerEdition() {
        if (tabPane != null) tabPane.getSelectionModel().select(tabListe);
    }
    
    @FXML
    private void previsualiserModele() {
        DialogUtil.showInfo("Prévisualisation", "Fonctionnalité de prévisualisation disponible dans une prochaine version");
    }
}