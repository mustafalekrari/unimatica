package com.unimatic.unimastock.util;

import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.kernel.colors.ColorConstants;
import com.unimatic.unimastock.model.LigneVente;
import com.unimatic.unimastock.model.Vente;

import java.awt.Desktop;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.printing.PDFPageable;

/**
 * Générateur de factures PDF en Dirham marocain
 */
public class PDFGenerator {
    
    private static final String FACTURES_PATH = "factures/";
    private static final String CONFIG_FILE = "facture.properties";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    public static void genererFacture(Vente vente) throws FileNotFoundException {
        // Charger la configuration
        Properties config = chargerConfiguration();
        
        // Créer le dossier si nécessaire
        File dir = new File(FACTURES_PATH);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        // Nom du fichier
        String fileName = FACTURES_PATH + "facture_" + vente.getId() + ".pdf";
        
        // Créer le PDF
        PdfWriter writer = new PdfWriter(fileName);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);
        
        // En-tête entreprise
        Paragraph header = new Paragraph(config.getProperty("company.name", "UNIMATICA"))
                .setFontSize(28)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER);
        document.add(header);
        
        Paragraph subHeader = new Paragraph(config.getProperty("company.description", "Pièces de Machines Pneumatiques"))
                .setFontSize(14)
                .setTextAlignment(TextAlignment.CENTER);
        document.add(subHeader);
        
        Paragraph address = new Paragraph(config.getProperty("company.address", "123 Boulevard Mohammed V, Casablanca 20000, Maroc"))
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setItalic();
        document.add(address);
        
        document.add(new Paragraph("\n"));
        
        // Informations facture
        Paragraph factureInfo = new Paragraph("FACTURE N° " + vente.getId())
                .setFontSize(18)
                .setBold();
        document.add(factureInfo);
        
        document.add(new Paragraph("Date: " + vente.getDateVente().format(DATE_FORMATTER)));
        document.add(new Paragraph("\n"));
        
        // Informations client
        document.add(new Paragraph("CLIENT").setBold().setFontSize(14));
        document.add(new Paragraph("Nom: " + vente.getNomClient()));
        document.add(new Paragraph("Téléphone: " + vente.getTelephone()));
        if (vente.getAdresse() != null && !vente.getAdresse().isEmpty()) {
            document.add(new Paragraph("Adresse: " + vente.getAdresse()));
        }
        document.add(new Paragraph("\n"));
        
        // Tableau des articles avec HT, TVA, TTC
        float[] columnWidths = {1, 3, 1, 2, 1.5f, 2, 2};
        Table table = new Table(UnitValue.createPercentArray(columnWidths));
        table.setWidth(UnitValue.createPercentValue(100));
        
        // En-têtes
        table.addHeaderCell("Réf");
        table.addHeaderCell("Article");
        table.addHeaderCell("Qté");
        table.addHeaderCell("Prix HT (DH)");
        table.addHeaderCell("TVA %");
        table.addHeaderCell("Prix TTC (DH)");
        table.addHeaderCell("Total TTC (DH)");
        
        // Variables pour les totaux
        double totalHT = 0;
        double totalTVA = 0;
        double totalTTC = 0;
        
        // Lignes
        for (LigneVente ligne : vente.getLignes()) {
            double prixHT = ligne.getPrix(); // Prix HT unitaire
            double tva = ligne.getTva(); // TVA en %
            double prixTTC = prixHT * (1 + tva / 100); // Prix TTC unitaire
            double sousTotal = prixTTC * ligne.getQuantite(); // Total TTC pour cette ligne
            
            totalHT += prixHT * ligne.getQuantite();
            totalTVA += (prixTTC - prixHT) * ligne.getQuantite();
            totalTTC += sousTotal;
            
            table.addCell(ligne.getArticle().getReference());
            table.addCell(ligne.getArticle().getNom());
            table.addCell(String.valueOf(ligne.getQuantite()));
            table.addCell(String.format("%.2f", prixHT));
            table.addCell(String.format("%.0f%%", tva));
            table.addCell(String.format("%.2f", prixTTC));
            table.addCell(String.format("%.2f", sousTotal));
        }
        
        document.add(table);
        document.add(new Paragraph("\n"));
        
        // Totaux détaillés
        Table totalsTable = new Table(UnitValue.createPercentArray(new float[]{3, 2}));
        totalsTable.setWidth(UnitValue.createPercentValue(50));
        totalsTable.setHorizontalAlignment(com.itextpdf.layout.properties.HorizontalAlignment.RIGHT);
        
        totalsTable.addCell(new Paragraph("Total HT:").setBold());
        totalsTable.addCell(new Paragraph(String.format("%.2f DH", totalHT)).setTextAlignment(TextAlignment.RIGHT));
        
        totalsTable.addCell(new Paragraph("Total TVA:").setBold());
        totalsTable.addCell(new Paragraph(String.format("%.2f DH", totalTVA)).setTextAlignment(TextAlignment.RIGHT));
        
        totalsTable.addCell(new Paragraph("Total TTC:").setBold().setFontSize(14));
        totalsTable.addCell(new Paragraph(CurrencyUtil.format(totalTTC)).setBold().setFontSize(14).setTextAlignment(TextAlignment.RIGHT));
        
        document.add(totalsTable);
        document.add(new Paragraph("\n\n"));
        
        // Pied de page avec informations de contact (depuis la configuration)
        document.add(new Paragraph("─────────────────────────────────────────────────────────────────")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(10));
        
        document.add(new Paragraph("INFORMATIONS DE CONTACT")
                .setTextAlignment(TextAlignment.CENTER)
                .setBold()
                .setFontSize(12));
        
        document.add(new Paragraph("\n"));
        
        // Informations en 2 colonnes (depuis la configuration)
        Table contactTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}));
        contactTable.setWidth(UnitValue.createPercentValue(100));
        
        contactTable.addCell(new Paragraph("Responsable: " + config.getProperty("company.responsable", "M. Ahmed BENNANI")).setFontSize(10));
        contactTable.addCell(new Paragraph("Tél: " + config.getProperty("company.phone", "+212 5 22 XX XX XX")).setFontSize(10));
        
        contactTable.addCell(new Paragraph("Email: " + config.getProperty("company.email", "contact@unimatica.ma")).setFontSize(10));
        contactTable.addCell(new Paragraph("Fax: " + config.getProperty("company.fax", "+212 5 22 XX XX XX")).setFontSize(10));
        
        contactTable.addCell(new Paragraph("ICE: " + config.getProperty("company.ice", "000000000000000")).setFontSize(10));
        contactTable.addCell(new Paragraph("RC: " + config.getProperty("company.rc", "12345")).setFontSize(10));
        
        // Ajouter les champs personnalisés
        ajouterChampsPersonnalises(contactTable, config);
        
        document.add(contactTable);
        
        document.close();
        
        System.out.println("✓ Facture générée: " + fileName);
    }
    
    private static Properties chargerConfiguration() {
        Properties props = new Properties();
        try (FileInputStream input = new FileInputStream(CONFIG_FILE)) {
            props.load(input);
        } catch (IOException e) {
            // Fichier n'existe pas, utiliser les valeurs par défaut
            System.out.println("Configuration par défaut utilisée pour les factures");
        }
        return props;
    }
    
    private static void ajouterChampsPersonnalises(Table contactTable, Properties config) {
        int i = 1;
        while (config.containsKey("custom.field." + i + ".label")) {
            String label = config.getProperty("custom.field." + i + ".label");
            String value = config.getProperty("custom.field." + i + ".value", "");
            
            if (!label.trim().isEmpty() && !value.trim().isEmpty()) {
                contactTable.addCell(new Paragraph(label + ": " + value).setFontSize(10));
                
                // Si c'est un nombre impair, ajouter une cellule vide pour équilibrer
                if (i % 2 == 1) {
                    // Vérifier s'il y a un champ suivant
                    String nextLabel = config.getProperty("custom.field." + (i + 1) + ".label");
                    String nextValue = config.getProperty("custom.field." + (i + 1) + ".value", "");
                    
                    if (nextLabel != null && !nextLabel.trim().isEmpty() && !nextValue.trim().isEmpty()) {
                        contactTable.addCell(new Paragraph(nextLabel + ": " + nextValue).setFontSize(10));
                        i++; // Passer au champ suivant
                    } else {
                        contactTable.addCell(new Paragraph("").setFontSize(10)); // Cellule vide
                    }
                }
            }
            i++;
        }
    }
        
    /**
     * Imprimer directement une facture sans l'ouvrir
     */
    public static void imprimerFacture(Vente vente) throws Exception {
        // Générer la facture si elle n'existe pas
        String fileName = FACTURES_PATH + "facture_" + vente.getId() + ".pdf";
        File file = new File(fileName);
        
        if (!file.exists()) {
            genererFacture(vente);
        }
        
        // Imprimer le PDF
        try (PDDocument document = PDDocument.load(file)) {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPageable(new PDFPageable(document));
            
            // Afficher la boîte de dialogue d'impression
            if (job.printDialog()) {
                job.print();
                System.out.println("✓ Facture envoyée à l'imprimante");
            } else {
                System.out.println("Impression annulée par l'utilisateur");
            }
        } catch (PrinterException e) {
            throw new Exception("Erreur lors de l'impression: " + e.getMessage(), e);
        }
    }
    
    /**
     * Obtenir le chemin de la facture
     */
    public static String getFacturePath(int venteId) {
        return FACTURES_PATH + "facture_" + venteId + ".pdf";
    }
}
