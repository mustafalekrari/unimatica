package com.unimatic.unimastock;

import com.unimatic.unimastock.util.DataInitializer;
import com.unimatic.unimastock.util.SplashScreen;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Application principale UnimaStock
 * Gestion de stock et facturation pour UNIMATICA
 */
public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        
        // Afficher le splash screen
        SplashScreen splash = new SplashScreen();
        splash.show();
        
        // Initialisation en arrière-plan
        new Thread(() -> {
            try {
                // Étape 1: Initialisation de la base de données
                Platform.runLater(() -> splash.updateProgress(0.3, "Initialisation de la base de données..."));
                Thread.sleep(500);
                DataInitializer.initializeSampleData();
                
                // Étape 2: Chargement des ressources
                Platform.runLater(() -> splash.updateProgress(0.6, "Chargement des ressources..."));
                Thread.sleep(500);
                
                // Étape 3: Préparation de l'interface
                Platform.runLater(() -> splash.updateProgress(0.9, "Préparation de l'interface..."));
                Thread.sleep(500);
                
                // Étape 4: Ouverture de l'écran de connexion
                Platform.runLater(() -> {
                    try {
                        splash.updateProgress(1.0, "Prêt !");
                        Thread.sleep(300);
                        
                        // Charger l'écran de connexion
                        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("/fxml/login-view.fxml"));
                        Scene scene = new Scene(fxmlLoader.load(), 500, 650);
                        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
                        
                        stage.setTitle("UnimaStock - Connexion");
                        stage.setScene(scene);
                        stage.setResizable(false);
                        
                        // Fermer le splash et afficher la fenêtre principale
                        splash.close();
                        stage.show();
                        
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch();
    }
}
