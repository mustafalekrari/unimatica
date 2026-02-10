package com.unimatic.unimastock.util;

import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

/**
 * Écran de démarrage (Splash Screen)
 */
public class SplashScreen {
    
    private Stage splashStage;
    private ProgressBar progressBar;
    private Label statusLabel;
    
    public SplashScreen() {
        splashStage = new Stage();
        splashStage.initStyle(StageStyle.UNDECORATED);
        
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #2196F3, #1565C0); " +
                     "-fx-padding: 50px; " +
                     "-fx-background-radius: 15px;");
        
        // Logo (emoji temporaire, sera remplacé par l'image)
        Label logo = new Label("📦");
        logo.setStyle("-fx-font-size: 80px;");
        
        // Titre
        Label title = new Label("UNIMATICA");
        title.setFont(Font.font("System", FontWeight.BOLD, 36));
        title.setTextFill(Color.WHITE);
        
        // Sous-titre
        Label subtitle = new Label("UnimaStock - Gestion de Stock");
        subtitle.setFont(Font.font("System", FontWeight.NORMAL, 16));
        subtitle.setTextFill(Color.rgb(255, 255, 255, 0.8));
        
        // Barre de progression
        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(300);
        progressBar.setStyle("-fx-accent: #FF9800;");
        
        // Statut
        statusLabel = new Label("Initialisation...");
        statusLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        statusLabel.setTextFill(Color.rgb(255, 255, 255, 0.9));
        
        // Version
        Label version = new Label("Version 1.0.0");
        version.setFont(Font.font("System", FontWeight.NORMAL, 12));
        version.setTextFill(Color.rgb(255, 255, 255, 0.6));
        
        root.getChildren().addAll(logo, title, subtitle, progressBar, statusLabel, version);
        
        Scene scene = new Scene(root, 500, 400);
        scene.setFill(Color.TRANSPARENT);
        splashStage.setScene(scene);
    }
    
    public void show() {
        splashStage.show();
    }
    
    public void updateProgress(double progress, String status) {
        progressBar.setProgress(progress);
        statusLabel.setText(status);
    }
    
    public void close() {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), splashStage.getScene().getRoot());
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> splashStage.close());
        fadeOut.play();
    }
}
