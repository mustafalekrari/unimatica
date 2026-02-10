package com.unimatic.unimastock.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Utilitaire pour le formatage de la devise (Dirham marocain)
 */
public class CurrencyUtil {
    
    private static final DecimalFormat FORMATTER;
    
    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("ar", "MA"));
        symbols.setGroupingSeparator(' ');
        symbols.setDecimalSeparator('.');
        FORMATTER = new DecimalFormat("#,##0.00", symbols);
    }
    
    /**
     * Formate un montant en Dirham marocain
     * @param amount Montant à formater
     * @return Montant formaté avec "DH" (ex: "1 250.50 DH")
     */
    public static String format(double amount) {
        return FORMATTER.format(amount) + " DH";
    }
    
    /**
     * Formate un montant en Dirham marocain (version courte)
     * @param amount Montant à formater
     * @return Montant formaté avec "MAD" (ex: "1 250.50 MAD")
     */
    public static String formatMAD(double amount) {
        return FORMATTER.format(amount) + " MAD";
    }
    
    /**
     * Retourne le symbole de la devise
     * @return "DH"
     */
    public static String getSymbol() {
        return "DH";
    }
    
    /**
     * Retourne le code ISO de la devise
     * @return "MAD"
     */
    public static String getCode() {
        return "MAD";
    }
}
