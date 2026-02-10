package com.unimatic.unimastock.util;

import javafx.scene.paint.Color;

/**
 * Palette de couleurs UNIMATICA
 */
public class ThemeColors {
    
    // Couleurs principales
    public static final Color PRIMARY = Color.web("#2196F3");
    public static final Color PRIMARY_DARK = Color.web("#1565C0");
    public static final Color PRIMARY_LIGHT = Color.web("#BBDEFB");
    
    // Couleurs secondaires
    public static final Color SECONDARY = Color.web("#FF9800");
    public static final Color SECONDARY_DARK = Color.web("#F57C00");
    public static final Color SECONDARY_LIGHT = Color.web("#FFE0B2");
    
    // Couleurs de statut
    public static final Color SUCCESS = Color.web("#4CAF50");
    public static final Color WARNING = Color.web("#FF9800");
    public static final Color ERROR = Color.web("#F44336");
    public static final Color INFO = Color.web("#2196F3");
    
    // Couleurs neutres
    public static final Color BACKGROUND = Color.web("#F5F5F5");
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT_PRIMARY = Color.web("#212121");
    public static final Color TEXT_SECONDARY = Color.web("#757575");
    public static final Color DIVIDER = Color.web("#BDBDBD");
    
    // Couleurs spécifiques UNIMATICA
    public static final Color UNIMATICA_BLUE = Color.web("#1976D2");
    public static final Color UNIMATICA_ORANGE = Color.web("#FF9800");
    public static final Color UNIMATICA_DARK = Color.web("#2c3e50");
    
    /**
     * Convertit une couleur en string CSS
     */
    public static String toCSS(Color color) {
        return String.format("#%02X%02X%02X",
            (int) (color.getRed() * 255),
            (int) (color.getGreen() * 255),
            (int) (color.getBlue() * 255));
    }
    
    /**
     * Convertit une couleur en string CSS avec opacité
     */
    public static String toCSSWithOpacity(Color color, double opacity) {
        return String.format("rgba(%d, %d, %d, %.2f)",
            (int) (color.getRed() * 255),
            (int) (color.getGreen() * 255),
            (int) (color.getBlue() * 255),
            opacity);
    }
}
