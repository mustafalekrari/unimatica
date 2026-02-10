#!/bin/bash
# Script de lancement pour macOS

echo "🚀 Lancement de UnimaStock..."
echo ""

# Définir le chemin vers les modules JavaFX pour macOS (ARM64)
JAVAFX_PATH="$HOME/.m2/repository/org/openjfx/javafx-controls/21.0.1/javafx-controls-21.0.1-mac-aarch64.jar:$HOME/.m2/repository/org/openjfx/javafx-fxml/21.0.1/javafx-fxml-21.0.1-mac-aarch64.jar:$HOME/.m2/repository/org/openjfx/javafx-graphics/21.0.1/javafx-graphics-21.0.1-mac-aarch64.jar:$HOME/.m2/repository/org/openjfx/javafx-base/21.0.1/javafx-base-21.0.1-mac-aarch64.jar"

# Lancer l'application avec les modules JavaFX
java --module-path "$JAVAFX_PATH" \
     --add-modules javafx.controls,javafx.fxml \
     -jar target/unimastock-1.0.0.jar

echo ""
echo "✅ Application fermée"
