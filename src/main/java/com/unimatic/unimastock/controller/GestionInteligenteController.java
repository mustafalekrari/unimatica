package com.unimatic.unimastock.controller;

import com.unimatic.unimastock.util.*;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class GestionInteligenteController implements Initializable {

    // Onglet Prédictions
    @FXML private TableView<PredictionVentes.ResultatPrediction> tablePredictions;
    @FXML private TableColumn<PredictionVentes.ResultatPrediction, String>  colPredRef;
    @FXML private TableColumn<PredictionVentes.ResultatPrediction, String>  colPredNom;
    @FXML private TableColumn<PredictionVentes.ResultatPrediction, Integer> colPredStock;
    @FXML private TableColumn<PredictionVentes.ResultatPrediction, Double>  colPredMoyJour;
    @FXML private TableColumn<PredictionVentes.ResultatPrediction, Double>  colPredMoyMois;
    @FXML private TableColumn<PredictionVentes.ResultatPrediction, Integer> colPredJoursRupture;
    @FXML private TableColumn<PredictionVentes.ResultatPrediction, String>  colPredTendance;

    // Onglet Alertes
    @FXML private TableView<AlerteStock.Alerte> tableAlertes;
    @FXML private TableColumn<AlerteStock.Alerte, String>  colAlerteRef;
    @FXML private TableColumn<AlerteStock.Alerte, String>  colAlerteNom;
    @FXML private TableColumn<AlerteStock.Alerte, Integer> colAlerteStock;
    @FXML private TableColumn<AlerteStock.Alerte, String>  colAlerteNiveau;
    @FXML private TableColumn<AlerteStock.Alerte, String>  colAlerteMessage;
    @FXML private TableColumn<AlerteStock.Alerte, Integer> colAlerteJours;
    @FXML private Label lblAlerteCritique;
    @FXML private Label lblAlerteUrgent;
    @FXML private Label lblAlerteAttention;
    @FXML private Label lblAlerteTotal;

    // Onglet Recommandations
    @FXML private TableView<RecommandationReapprovisionnement.Recommandation> tableRecommandations;
    @FXML private TableColumn<RecommandationReapprovisionnement.Recommandation, String>  colRecoRef;
    @FXML private TableColumn<RecommandationReapprovisionnement.Recommandation, String>  colRecoNom;
    @FXML private TableColumn<RecommandationReapprovisionnement.Recommandation, String>  colRecoFournisseur;
    @FXML private TableColumn<RecommandationReapprovisionnement.Recommandation, Integer> colRecoStock;
    @FXML private TableColumn<RecommandationReapprovisionnement.Recommandation, Integer> colRecoQuantite;
    @FXML private TableColumn<RecommandationReapprovisionnement.Recommandation, Double>  colRecoCout;
    @FXML private TableColumn<RecommandationReapprovisionnement.Recommandation, String>  colRecoPriorite;
    @FXML private Label lblRecoCoutTotal;
    @FXML private Label lblRecoNbArticles;
    @FXML private ComboBox<String> cmbFiltrePriorite;

    private ObservableList<PredictionVentes.ResultatPrediction> predictions;
    private ObservableList<AlerteStock.Alerte> alertes;
    private ObservableList<RecommandationReapprovisionnement.Recommandation> recommandations;
    private List<RecommandationReapprovisionnement.Recommandation> toutesRecommandations;
    private final DecimalFormat fmt = new DecimalFormat("#,##0.00");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        predictions    = FXCollections.observableArrayList();
        alertes        = FXCollections.observableArrayList();
        recommandations = FXCollections.observableArrayList();

        configurerTablePredictions();
        configurerTableAlertes();
        configurerTableRecommandations();

        if (cmbFiltrePriorite != null) {
            cmbFiltrePriorite.getItems().addAll("Toutes", "Immédiate", "Haute", "Moyenne", "Basse");
            cmbFiltrePriorite.setValue("Toutes");
            cmbFiltrePriorite.setOnAction(e -> filtrerRecommandations());
        }

        chargerDonnees();
    }

    // ─── Prédictions ────────────────────────────────────────────────────────────

    private void configurerTablePredictions() {
        colPredRef.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getReference()));
        colPredNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        colPredStock.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQuantiteActuelle()).asObject());
        colPredMoyJour.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getMoyenneVentesJour()).asObject());
        colPredMoyMois.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getMoyenneVentesMois()).asObject());
        colPredJoursRupture.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getJoursAvantRupture()).asObject());
        colPredTendance.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTendance()));

        colPredMoyJour.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : fmt.format(v));
            }
        });
        colPredMoyMois.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : fmt.format(v));
            }
        });
        colPredJoursRupture.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v >= 999 ? "∞" : v.toString());
                if      (v <= 3)  setStyle("-fx-text-fill:#d32f2f;-fx-font-weight:bold;");
                else if (v <= 7)  setStyle("-fx-text-fill:#f57c00;-fx-font-weight:bold;");
                else if (v <= 14) setStyle("-fx-text-fill:#fbc02d;");
                else              setStyle("-fx-text-fill:#388e3c;");
            }
        });
        colPredTendance.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                switch (v) {
                    case "HAUSSE" -> { setText("📈 " + v); setStyle("-fx-text-fill:#2e7d32;-fx-font-weight:bold;"); }
                    case "BAISSE" -> { setText("📉 " + v); setStyle("-fx-text-fill:#d32f2f;-fx-font-weight:bold;"); }
                    default       -> { setText("➡️ " + v); setStyle("-fx-text-fill:#757575;"); }
                }
            }
        });
    }

    // ─── Alertes ────────────────────────────────────────────────────────────────

    private void configurerTableAlertes() {
        colAlerteRef.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getReference()));
        colAlerteNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        colAlerteStock.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQuantiteActuelle()).asObject());
        colAlerteNiveau.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNiveau().getLibelle()));
        colAlerteMessage.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMessage()));
        colAlerteJours.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getJoursAvantRupture()).asObject());

        colAlerteNiveau.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                AlerteStock.Alerte a = getTableRow() != null ? getTableRow().getItem() : null;
                if (a != null)
                    setStyle("-fx-text-fill:" + a.getNiveau().getCouleur() + ";-fx-font-weight:bold;");
            }
        });
        colAlerteJours.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v >= 999 ? "∞" : v.toString());
                if      (v <= 3)  setStyle("-fx-text-fill:#d32f2f;-fx-font-weight:bold;");
                else if (v <= 7)  setStyle("-fx-text-fill:#f57c00;-fx-font-weight:bold;");
                else if (v <= 14) setStyle("-fx-text-fill:#fbc02d;");
                else              setStyle("-fx-text-fill:#388e3c;");
            }
        });
    }

    // ─── Recommandations ────────────────────────────────────────────────────────

    private void configurerTableRecommandations() {
        colRecoRef.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getReference()));
        colRecoNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        colRecoFournisseur.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFournisseur()));
        colRecoStock.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQuantiteActuelle()).asObject());
        colRecoQuantite.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQuantiteRecommandee()).asObject());
        colRecoCout.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getCoutEstime()).asObject());
        colRecoPriorite.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPriorite().getLibelle()));

        colRecoCout.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : CurrencyUtil.format(v));
            }
        });
        colRecoPriorite.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                RecommandationReapprovisionnement.Recommandation r =
                    getTableRow() != null ? getTableRow().getItem() : null;
                if (r != null) {
                    String couleur = switch (r.getPriorite()) {
                        case IMMEDIATE -> "#d32f2f";
                        case HAUTE     -> "#f57c00";
                        case MOYENNE   -> "#fbc02d";
                        case BASSE     -> "#388e3c";
                    };
                    setStyle("-fx-text-fill:" + couleur + ";-fx-font-weight:bold;");
                }
            }
        });

        tableRecommandations.setRowFactory(tv -> {
            TableRow<RecommandationReapprovisionnement.Recommandation> row = new TableRow<>();
            row.setOnMouseEntered(e -> {
                if (!row.isEmpty()) {
                    Tooltip tip = new Tooltip(row.getItem().getJustification());
                    tip.setWrapText(true);
                    tip.setMaxWidth(400);
                    Tooltip.install(row, tip);
                }
            });
            return row;
        });
    }

    // ─── Chargement des données ──────────────────────────────────────────────────

    @FXML
    private void chargerDonnees() {
        try {
            // ── Appel du service IA Python ──────────────────────────────────
            List<IAPredictionService.ResultatIA> resultatsIA = IAPredictionService.analyser();

            // ── Onglet Prédictions ──────────────────────────────────────────
            predictions.clear();
            for (IAPredictionService.ResultatIA r : resultatsIA) {
                PredictionVentes.ResultatPrediction p = new PredictionVentes.ResultatPrediction(
                    Integer.parseInt(r.idArticle), r.reference, r.nom);
                p.setQuantiteActuelle(r.stockActuel);
                p.setMoyenneVentesJour(r.moyVentesJour);
                p.setMoyenneVentesSemaine(r.moyVentesSemaine);
                p.setMoyenneVentesMois(r.moyVentesMois);
                p.setJoursAvantRupture(r.joursAvantRupture);
                p.setTendance(r.tendance);
                p.setQuantiteRecommandee(r.qteRecommandee);
                predictions.add(p);
            }
            tablePredictions.setItems(predictions);

            // ── Onglet Alertes ──────────────────────────────────────────────
            alertes.clear();
            int critique = 0, urgent = 0, attention = 0;
            for (IAPredictionService.ResultatIA r : resultatsIA) {
                if ("NORMAL".equals(r.niveauAlerte)) continue;

                AlerteStock.Alerte a = new AlerteStock.Alerte(
                    Integer.parseInt(r.idArticle), r.reference, r.nom,
                    r.stockActuel, 0);
                AlerteStock.NiveauAlerte niveau = switch (r.niveauAlerte) {
                    case "CRITIQUE"  -> AlerteStock.NiveauAlerte.CRITIQUE;
                    case "URGENT"    -> AlerteStock.NiveauAlerte.URGENT;
                    case "ATTENTION" -> AlerteStock.NiveauAlerte.ATTENTION;
                    default          -> AlerteStock.NiveauAlerte.NORMAL;
                };
                a.setNiveau(niveau);
                a.setMessage(r.niveauAlerte.equals("CRITIQUE") && r.stockActuel == 0
                    ? "RUPTURE DE STOCK - Réapprovisionnement immédiat"
                    : String.format("Stock %s (%d unités) - Rupture dans %d jours",
                        r.niveauAlerte.toLowerCase(), r.stockActuel, r.joursAvantRupture));
                a.setJoursAvantRupture(r.joursAvantRupture);
                a.setQuantiteRecommandee(r.qteRecommandee);
                alertes.add(a);

                switch (r.niveauAlerte) {
                    case "CRITIQUE"  -> critique++;
                    case "URGENT"    -> urgent++;
                    case "ATTENTION" -> attention++;
                }
            }
            tableAlertes.setItems(alertes);

            if (lblAlerteCritique  != null) lblAlerteCritique.setText(String.valueOf(critique));
            if (lblAlerteUrgent    != null) lblAlerteUrgent.setText(String.valueOf(urgent));
            if (lblAlerteAttention != null) lblAlerteAttention.setText(String.valueOf(attention));
            if (lblAlerteTotal     != null) lblAlerteTotal.setText(String.valueOf(alertes.size()));

            // ── Onglet Recommandations ──────────────────────────────────────
            toutesRecommandations = new ArrayList<>();
            for (IAPredictionService.ResultatIA r : resultatsIA) {
                if (r.qteRecommandee <= 0) continue;

                RecommandationReapprovisionnement.Recommandation reco =
                    new RecommandationReapprovisionnement.Recommandation(
                        Integer.parseInt(r.idArticle), r.reference, r.nom);
                reco.setQuantiteActuelle(r.stockActuel);
                reco.setQuantiteRecommandee(r.qteRecommandee);
                reco.setCoutEstime(r.coutEstime);
                reco.setJoursAvantRupture(r.joursAvantRupture);
                reco.setMoyenneVentesJour(r.moyVentesJour);

                RecommandationReapprovisionnement.Priorite priorite = switch (r.niveauAlerte) {
                    case "CRITIQUE"  -> RecommandationReapprovisionnement.Priorite.IMMEDIATE;
                    case "URGENT"    -> RecommandationReapprovisionnement.Priorite.HAUTE;
                    case "ATTENTION" -> RecommandationReapprovisionnement.Priorite.MOYENNE;
                    default          -> RecommandationReapprovisionnement.Priorite.BASSE;
                };
                reco.setPriorite(priorite);
                reco.setJustification(String.format(
                    "🤖 Modèle IA: %s\nTendance: %s | Moy/jour: %.2f\nRupture dans %d jours → Commander %d unités",
                    r.modeleIA, r.tendance, r.moyVentesJour, r.joursAvantRupture, r.qteRecommandee));
                toutesRecommandations.add(reco);
            }
            filtrerRecommandations();

        } catch (Exception e) {
            System.err.println("⚠️ IA Python indisponible, fallback calculs Java: " + e.getMessage());
            // Fallback vers les calculs Java si Python n'est pas disponible
            chargerDonneesJava();
        }
    }

    /** Fallback : calculs Java si Python/scikit-learn non installé */
    private void chargerDonneesJava() {
        try {
            predictions.clear();
            predictions.addAll(PredictionVentes.calculerToutesPredictions());
            tablePredictions.setItems(predictions);

            alertes.clear();
            alertes.addAll(AlerteStock.genererAlertes());
            tableAlertes.setItems(alertes);

            AlerteStock.AlerteStats stats = AlerteStock.getStatistiques();
            if (lblAlerteCritique  != null) lblAlerteCritique.setText(String.valueOf(stats.getCritique()));
            if (lblAlerteUrgent    != null) lblAlerteUrgent.setText(String.valueOf(stats.getUrgent()));
            if (lblAlerteAttention != null) lblAlerteAttention.setText(String.valueOf(stats.getAttention()));
            if (lblAlerteTotal     != null) lblAlerteTotal.setText(String.valueOf(stats.getTotal()));

            toutesRecommandations = RecommandationReapprovisionnement.genererRecommandations();
            filtrerRecommandations();
        } catch (SQLException ex) {
            ex.printStackTrace();
            DialogUtil.showError("Erreur", "Impossible de charger les données: " + ex.getMessage());
        }
    }

    private void filtrerRecommandations() {
        if (toutesRecommandations == null) return;
        recommandations.clear();
        String filtre = cmbFiltrePriorite != null ? cmbFiltrePriorite.getValue() : "Toutes";

        if ("Toutes".equals(filtre)) {
            recommandations.addAll(toutesRecommandations);
        } else {
            RecommandationReapprovisionnement.Priorite p = switch (filtre) {
                case "Immédiate" -> RecommandationReapprovisionnement.Priorite.IMMEDIATE;
                case "Haute"     -> RecommandationReapprovisionnement.Priorite.HAUTE;
                case "Moyenne"   -> RecommandationReapprovisionnement.Priorite.MOYENNE;
                case "Basse"     -> RecommandationReapprovisionnement.Priorite.BASSE;
                default          -> null;
            };
            if (p != null)
                recommandations.addAll(RecommandationReapprovisionnement.filtrerParPriorite(toutesRecommandations, p));
        }

        tableRecommandations.setItems(recommandations);
        double cout = RecommandationReapprovisionnement.calculerCoutTotal(recommandations);
        if (lblRecoCoutTotal  != null) lblRecoCoutTotal.setText(CurrencyUtil.format(cout));
        if (lblRecoNbArticles != null) lblRecoNbArticles.setText(String.valueOf(recommandations.size()));
    }

    // ─── Dialogues de détails ────────────────────────────────────────────────────

    @FXML
    private void afficherDetailsPrediction() {
        PredictionVentes.ResultatPrediction s = tablePredictions.getSelectionModel().getSelectedItem();
        if (s == null) { DialogUtil.showWarning("Aucune sélection", "Sélectionnez un article"); return; }
        DialogUtil.showInfo("Prédiction", String.format(
            "Article: %s - %s\nStock: %d\nMoy/jour: %.2f | Moy/mois: %.2f\nJours avant rupture: %s\nTendance: %s\nQté recommandée: %d",
            s.getReference(), s.getNom(), s.getQuantiteActuelle(),
            s.getMoyenneVentesJour(), s.getMoyenneVentesMois(),
            s.getJoursAvantRupture() >= 999 ? "∞" : s.getJoursAvantRupture() + " j",
            s.getTendance(), s.getQuantiteRecommandee()));
    }

    @FXML
    private void afficherDetailsRecommandation() {
        RecommandationReapprovisionnement.Recommandation s = tableRecommandations.getSelectionModel().getSelectedItem();
        if (s == null) { DialogUtil.showWarning("Aucune sélection", "Sélectionnez une recommandation"); return; }
        DialogUtil.showInfo("Recommandation", String.format(
            "Article: %s - %s\nFournisseur: %s\nStock: %d | Seuil: %d\nJours avant rupture: %d\nPriorité: %s\nQté à commander: %d\nCoût estimé: %s\n\n%s",
            s.getReference(), s.getNom(), s.getFournisseur(),
            s.getQuantiteActuelle(), s.getSeuilMin(), s.getJoursAvantRupture(),
            s.getPriorite().getLibelle(), s.getQuantiteRecommandee(),
            CurrencyUtil.format(s.getCoutEstime()), s.getJustification()));
    }
}
