package com.unimatic.unimastock.util;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Utilitaire pour créer des dialogues personnalisés qui ne sortent pas du plein écran
 */
public class DialogUtil {
    
    private static final String STYLE_SUCCESS = "-fx-background-color: #4CAF50; -fx-text-fill: white;";
    private static final String STYLE_ERROR = "-fx-background-color: #F44336; -fx-text-fill: white;";
    private static final String STYLE_WARNING = "-fx-background-color: #FF9800; -fx-text-fill: white;";
    private static final String STYLE_INFO = "-fx-background-color: #2196F3; -fx-text-fill: white;";
    
    /**
     * Affiche un dialogue de succès
     */
    public static void showSuccess(String title, String message) {
        showDialog(title, message, DialogType.SUCCESS);
    }
    
    /**
     * Affiche un dialogue d'erreur
     */
    public static void showError(String title, String message) {
        showDialog(title, message, DialogType.ERROR);
    }
    
    /**
     * Affiche un dialogue d'avertissement
     */
    public static void showWarning(String title, String message) {
        showDialog(title, message, DialogType.WARNING);
    }
    
    /**
     * Affiche un dialogue d'information
     */
    public static void showInfo(String title, String message) {
        showDialog(title, message, DialogType.INFO);
    }
    
    /**
     * Affiche un dialogue de confirmation et retourne true si OK
     */
    public static boolean showConfirmation(String title, String message) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initStyle(StageStyle.UNDECORATED);
        dialog.setResizable(false);
        
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);");
        
        // Icône
        Label icon = new Label("⚠️");
        icon.setStyle("-fx-font-size: 48px;");
        
        // Titre
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #FF9800;");
        
        // Message
        Label messageLabel = new Label(message);
        messageLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #424242; -fx-wrap-text: true;");
        messageLabel.setMaxWidth(400);
        messageLabel.setWrapText(true);
        
        // Boutons
        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER);
        
        final boolean[] result = {false};
        
        Button btnOk = new Button("✓ Confirmer");
        btnOk.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; " +
                      "-fx-padding: 10px 25px; -fx-font-size: 14px; -fx-font-weight: 600; " +
                      "-fx-background-radius: 4px; -fx-cursor: hand;");
        btnOk.setOnAction(e -> {
            result[0] = true;
            dialog.close();
        });
        
        Button btnCancel = new Button("✗ Annuler");
        btnCancel.setStyle("-fx-background-color: #757575; -fx-text-fill: white; " +
                          "-fx-padding: 10px 25px; -fx-font-size: 14px; -fx-font-weight: 600; " +
                          "-fx-background-radius: 4px; -fx-cursor: hand;");
        btnCancel.setOnAction(e -> {
            result[0] = false;
            dialog.close();
        });
        
        buttons.getChildren().addAll(btnOk, btnCancel);
        
        root.getChildren().addAll(icon, titleLabel, messageLabel, buttons);
        
        Scene scene = new Scene(root);
        scene.setFill(null);
        dialog.setScene(scene);
        dialog.showAndWait();
        
        return result[0];
    }
    
    /**
     * Affiche un dialogue simple
     */
    private static void showDialog(String title, String message, DialogType type) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initStyle(StageStyle.UNDECORATED);
        dialog.setResizable(false);
        
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);");
        
        // Icône et couleur selon le type
        String icon = "";
        String color = "";
        
        switch (type) {
            case SUCCESS:
                icon = "✓";
                color = "#4CAF50";
                break;
            case ERROR:
                icon = "✗";
                color = "#F44336";
                break;
            case WARNING:
                icon = "⚠";
                color = "#FF9800";
                break;
            case INFO:
                icon = "ℹ";
                color = "#2196F3";
                break;
        }
        
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 48px; -fx-text-fill: " + color + ";");
        
        // Titre
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        
        // Message
        Label messageLabel = new Label(message);
        messageLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #424242; -fx-wrap-text: true;");
        messageLabel.setMaxWidth(400);
        messageLabel.setWrapText(true);
        
        // Bouton OK
        Button btnOk = new Button("OK");
        btnOk.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                      "-fx-padding: 10px 30px; -fx-font-size: 14px; -fx-font-weight: 600; " +
                      "-fx-background-radius: 4px; -fx-cursor: hand;");
        btnOk.setOnAction(e -> dialog.close());
        
        // Fermeture automatique après 3 secondes pour les succès
        if (type == DialogType.SUCCESS) {
            new Thread(() -> {
                try {
                    Thread.sleep(3000);
                    javafx.application.Platform.runLater(dialog::close);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        }
        
        root.getChildren().addAll(iconLabel, titleLabel, messageLabel, btnOk);
        
        Scene scene = new Scene(root);
        scene.setFill(null);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
    
    private enum DialogType {
        SUCCESS, ERROR, WARNING, INFO
    }
}
