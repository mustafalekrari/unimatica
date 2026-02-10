package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.util.DialogUtil;
import com.unimatic.unimastock.util.StatistiquesFinancieres;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

import java.net.URL;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Contrôleur pour l'affichage des statistiques financières avec navigation mensuelle et annuelle
 */
public class StatistiquesController implements Initializable {
    
    @FXML private Label lblTotalAchats;
    @FXML private Label lblTotalVentes;
    @FXML private Label lblGains;
    @FXML private Label lblTauxMarge;
    @FXML private Button btnActualiser;
    @FXML private Button btnMoisPrecedent;
    @FXML private Button btnMoisSuivant;
    @FXML private Button btnBilanTotal;
    @FXML private Label lblPeriode;
    @FXML private ComboBox<String> cmbMois;
    @FXML private ComboBox<Integer> cmbAnnee;
    @FXML private ToggleButton btnModeMensuel;
    @FXML private ToggleButton btnModeAnnuel;
    @FXML private ToggleButton btnModeBilanTotal;
    
    private StatistiquesFinancieres statistiques;
    private DecimalFormat formatMontant;
    private DecimalFormat formatPourcentage;
    private YearMonth moisActuel;
    private int anneeActuelle;
    private ToggleGroup modeGroup;
    
    private enum Mode {
        MENSUEL, ANNUEL, BILAN_TOTAL
    }
    
    private Mode modeActuel;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        statistiques = new StatistiquesFinancieres();
        formatMontant = new DecimalFormat("#,##0.00");
        formatPourcentage = new DecimalFormat("#,##0.00");
        moisActuel = YearMonth.now();
        anneeActuelle = YearMonth.now().getYear();
        modeActuel = Mode.BILAN_TOTAL;
        
        // Initialiser le groupe de boutons toggle
        modeGroup = new ToggleGroup();
        btnModeMensuel.setToggleGroup(modeGroup);
        btnModeAnnuel.setToggleGroup(modeGroup);
        btnModeBilanTotal.setToggleGroup(modeGroup);
        btnModeBilanTotal.setSelected(true);
        
        // Initialiser les ComboBox
        initialiserComboBoxMois();
        initialiserComboBoxAnnee();
        
        // Configurer les boutons
        btnActualiser.setOnAction(e -> actualiserStatistiques());
        btnMoisPrecedent.setOnAction(e -> naviguerPrecedent());
        btnMoisSuivant.setOnAction(e -> naviguerSuivant());
        
        // Configurer les boutons de mode
        btnModeMensuel.setOnAction(e -> changerMode(Mode.MENSUEL));
        btnModeAnnuel.setOnAction(e -> changerMode(Mode.ANNUEL));
        btnModeBilanTotal.setOnAction(e -> changerMode(Mode.BILAN_TOTAL));
        
        // Configurer les ComboBox
        cmbMois.setOnAction(e -> changerMois());
        cmbAnnee.setOnAction(e -> changerAnnee());
        
        // Charger les statistiques au démarrage (bilan total)
        actualiserStatistiques();
        mettreAJourVisibiliteControles();
        
        System.out.println("📊 Module Statistiques Financières avec navigation mensuelle et annuelle chargé !");
    }
    
    private void initialiserComboBoxMois() {
        cmbMois.getItems().clear();
        String[] mois = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                        "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
        cmbMois.getItems().addAll(mois);
        cmbMois.setValue(mois[moisActuel.getMonthValue() - 1]);
    }
    
    private void initialiserComboBoxAnnee() {
        cmbAnnee.getItems().clear();
        int anneeActuelle = YearMonth.now().getYear();
        for (int i = anneeActuelle - 5; i <= anneeActuelle + 1; i++) {
            cmbAnnee.getItems().add(i);
        }
        cmbAnnee.setValue(this.anneeActuelle);
    }
    
    private void changerMode(Mode nouveauMode) {
        modeActuel = nouveauMode;
        mettreAJourVisibiliteControles();
        actualiserStatistiques();
    }
    
    private void mettreAJourVisibiliteControles() {
        boolean modeMensuel = (modeActuel == Mode.MENSUEL);
        boolean modeAnnuel = (modeActuel == Mode.ANNUEL);
        
        // Afficher/masquer les contrôles selon le mode
        cmbMois.setVisible(modeMensuel);
        cmbMois.setManaged(modeMensuel);
        
        // Les boutons de navigation et l'année sont visibles en mode mensuel et annuel
        btnMoisPrecedent.setVisible(modeMensuel || modeAnnuel);
        btnMoisPrecedent.setManaged(modeMensuel || modeAnnuel);
        btnMoisSuivant.setVisible(modeMensuel || modeAnnuel);
        btnMoisSuivant.setManaged(modeMensuel || modeAnnuel);
        cmbAnnee.setVisible(modeMensuel || modeAnnuel);
        cmbAnnee.setManaged(modeMensuel || modeAnnuel);
        
        // Mettre à jour les labels des boutons de navigation
        if (modeAnnuel) {
            btnMoisPrecedent.setText("◀ Année Précédente");
            btnMoisSuivant.setText("Année Suivante ▶");
        } else {
            btnMoisPrecedent.setText("◀ Mois Précédent");
            btnMoisSuivant.setText("Mois Suivant ▶");
        }
    }
    
    private void changerMois() {
        if (cmbMois.getValue() != null && cmbAnnee.getValue() != null) {
            int mois = cmbMois.getSelectionModel().getSelectedIndex() + 1;
            int annee = cmbAnnee.getValue();
            moisActuel = YearMonth.of(annee, mois);
            anneeActuelle = annee;
            actualiserStatistiques();
        }
    }
    
    private void changerAnnee() {
        if (cmbAnnee.getValue() != null) {
            anneeActuelle = cmbAnnee.getValue();
            if (modeActuel == Mode.MENSUEL && cmbMois.getValue() != null) {
                int mois = cmbMois.getSelectionModel().getSelectedIndex() + 1;
                moisActuel = YearMonth.of(anneeActuelle, mois);
            }
            actualiserStatistiques();
        }
    }
    
    private void naviguerPrecedent() {
        if (modeActuel == Mode.MENSUEL) {
            moisActuel = moisActuel.minusMonths(1);
            anneeActuelle = moisActuel.getYear();
            mettreAJourComboBox();
        } else if (modeActuel == Mode.ANNUEL) {
            anneeActuelle--;
            cmbAnnee.setValue(anneeActuelle);
        }
        actualiserStatistiques();
    }
    
    private void naviguerSuivant() {
        if (modeActuel == Mode.MENSUEL) {
            moisActuel = moisActuel.plusMonths(1);
            anneeActuelle = moisActuel.getYear();
            mettreAJourComboBox();
        } else if (modeActuel == Mode.ANNUEL) {
            anneeActuelle++;
            cmbAnnee.setValue(anneeActuelle);
        }
        actualiserStatistiques();
    }
    
    private void mettreAJourComboBox() {
        cmbMois.setValue(cmbMois.getItems().get(moisActuel.getMonthValue() - 1));
        cmbAnnee.setValue(moisActuel.getYear());
    }
    
    @FXML
    private void actualiserStatistiques() {
        try {
            StatistiquesFinancieres.StatistiquesResult result;
            
            switch (modeActuel) {
                case MENSUEL:
                    result = statistiques.getStatistiquesMensuelle(moisActuel);
                    String moisNom = moisActuel.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH);
                    String moisCapitalize = moisNom.substring(0, 1).toUpperCase() + moisNom.substring(1);
                    lblPeriode.setText("📅 " + moisCapitalize + " " + moisActuel.getYear());
                    lblPeriode.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #424242;");
                    break;
                    
                case ANNUEL:
                    result = statistiques.getStatistiquesAnnuelle(anneeActuelle);
                    lblPeriode.setText("📆 Année " + anneeActuelle);
                    lblPeriode.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1565C0;");
                    break;
                    
                case BILAN_TOTAL:
                default:
                    result = statistiques.getStatistiques();
                    lblPeriode.setText("📊 BILAN TOTAL");
                    lblPeriode.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1976D2;");
                    break;
            }
            
            // Mettre à jour les labels
            lblTotalAchats.setText(formatMontant.format(result.getTotalAchats()) + " MAD");
            lblTotalVentes.setText(formatMontant.format(result.getTotalVentes()) + " MAD");
            lblGains.setText(formatMontant.format(result.getGains()) + " MAD");
            lblTauxMarge.setText(formatPourcentage.format(result.getTauxMarge()) + " %");
            
            // Appliquer des styles selon les gains
            if (result.getGains() > 0) {
                lblGains.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
            } else if (result.getGains() < 0) {
                lblGains.setStyle("-fx-text-fill: #d32f2f; -fx-font-weight: bold;");
            } else {
                lblGains.setStyle("-fx-text-fill: #757575; -fx-font-weight: bold;");
            }
            
            System.out.println("✓ Statistiques actualisées pour: " + modeActuel);
            
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors du calcul des statistiques: " + e.getMessage());
            DialogUtil.showError("Erreur", 
                "Impossible de calculer les statistiques financières: " + e.getMessage());
        }
    }
    
    @FXML
    private void afficherDetails() {
        try {
            StatistiquesFinancieres.StatistiquesResult result;
            String periode;
            
            switch (modeActuel) {
                case MENSUEL:
                    result = statistiques.getStatistiquesMensuelle(moisActuel);
                    String moisNom = moisActuel.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH);
                    String moisCapitalize = moisNom.substring(0, 1).toUpperCase() + moisNom.substring(1);
                    periode = moisCapitalize + " " + moisActuel.getYear();
                    break;
                    
                case ANNUEL:
                    result = statistiques.getStatistiquesAnnuelle(anneeActuelle);
                    periode = "Année " + anneeActuelle;
                    break;
                    
                case BILAN_TOTAL:
                default:
                    result = statistiques.getStatistiques();
                    periode = "BILAN TOTAL";
                    break;
            }
            
            String details = String.format(
                "DÉTAILS DES STATISTIQUES FINANCIÈRES\n" +
                "Période: %s\n\n" +
                "💰 Total des Achats: %s MAD\n" +
                "💵 Total des Ventes: %s MAD\n" +
                "📈 Gains/Pertes: %s MAD\n" +
                "📊 Taux de Marge: %s%%\n\n" +
                "Note: Les gains représentent la différence entre\n" +
                "le total des ventes et le total des achats.",
                periode,
                formatMontant.format(result.getTotalAchats()),
                formatMontant.format(result.getTotalVentes()),
                formatMontant.format(result.getGains()),
                formatPourcentage.format(result.getTauxMarge())
            );
            
            DialogUtil.showInfo("Statistiques Détaillées", details);
            
        } catch (SQLException e) {
            DialogUtil.showError("Erreur", 
                "Impossible d'afficher les détails: " + e.getMessage());
        }
    }
}
