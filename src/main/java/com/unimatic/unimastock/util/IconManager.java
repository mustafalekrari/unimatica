package com.unimatic.unimastock.util;

/**
 * Gestionnaire d'icônes pour l'application
 */
public class IconManager {
    
    // Icônes des modules
    public static final String ARTICLES = "📦";
    public static final String VENTE = "🛒";
    public static final String HISTORIQUE = "📋";
    public static final String STOCK = "📊";
    public static final String LOGS = "📊";
    public static final String LOGOUT = "🚪";
    public static final String USER = "👤";
    
    // Icônes d'actions
    public static final String ADD = "➕";
    public static final String EDIT = "✏️";
    public static final String DELETE = "🗑️";
    public static final String SEARCH = "🔍";
    public static final String REFRESH = "🔄";
    public static final String SAVE = "💾";
    public static final String CANCEL = "❌";
    public static final String VIEW = "👁️";
    public static final String PDF = "📄";
    public static final String PRINT = "🖨️";
    
    // Icônes de statut
    public static final String SUCCESS = "✅";
    public static final String WARNING = "⚠️";
    public static final String ERROR = "❌";
    public static final String INFO = "ℹ️";
    public static final String ALERT = "🔔";
    
    // Icônes métier
    public static final String MONEY = "💰";
    public static final String CLIENT = "👥";
    public static final String PHONE = "📞";
    public static final String ADDRESS = "📍";
    public static final String DATE = "📅";
    public static final String QUANTITY = "🔢";
    public static final String PRICE = "💵";
    
    // Logo et branding
    public static final String LOGO = "📦";
    public static final String COMPANY = "🏢";
    
    /**
     * Retourne une icône colorée en HTML
     */
    public static String getColoredIcon(String icon, String color) {
        return String.format("<span style='color: %s;'>%s</span>", color, icon);
    }
    
    /**
     * Retourne une icône avec taille personnalisée
     */
    public static String getIconWithSize(String icon, int size) {
        return String.format("<span style='font-size: %dpx;'>%s</span>", size, icon);
    }
}
