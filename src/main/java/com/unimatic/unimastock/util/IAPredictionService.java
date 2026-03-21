package com.unimatic.unimastock.util;

import com.google.gson.*;

import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service IA : exporte les données vers Python (scikit-learn),
 * récupère les prédictions en JSON et les retourne à l'application.
 * Utilise Gson pour le parsing JSON (pas de dépendance org.json).
 */
public class IAPredictionService {

    // ── Résultat de prédiction IA ────────────────────────────────────────────
    public static class ResultatIA {
        public String  idArticle;
        public String  reference;
        public String  nom;
        public int     stockActuel;
        public double  moyVentesJour;
        public double  moyVentesSemaine;
        public double  moyVentesMois;
        public int     joursAvantRupture;
        public String  tendance;
        public int     qteRecommandee;
        public double  coutEstime;
        public String  niveauAlerte;
        public String  modeleIA;

        public String  getIdArticle()         { return idArticle; }
        public String  getReference()         { return reference; }
        public String  getNom()               { return nom; }
        public int     getStockActuel()       { return stockActuel; }
        public double  getMoyVentesJour()     { return moyVentesJour; }
        public double  getMoyVentesSemaine()  { return moyVentesSemaine; }
        public double  getMoyVentesMois()     { return moyVentesMois; }
        public int     getJoursAvantRupture() { return joursAvantRupture; }
        public String  getTendance()          { return tendance; }
        public int     getQteRecommandee()    { return qteRecommandee; }
        public double  getCoutEstime()        { return coutEstime; }
        public String  getNiveauAlerte()      { return niveauAlerte; }
        public String  getModeleIA()          { return modeleIA; }
    }

    // ── Chemin du script Python ──────────────────────────────────────────────
    private static String getPythonScript() {
        String[] chemins = {
            "src/main/python/predict_stock.py",
            "predict_stock.py",
            System.getProperty("user.dir") + "/src/main/python/predict_stock.py"
        };
        for (String c : chemins) {
            if (new File(c).exists()) return c;
        }
        return "src/main/python/predict_stock.py";
    }

    // ── Export CSV des ventes ────────────────────────────────────────────────
    private static File exporterVentesCSV() throws SQLException, IOException {
        File csv = File.createTempFile("ventes_", ".csv");
        csv.deleteOnExit();

        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sql = """
            SELECT lv.id_article, a.reference, a.nom,
                   date(v.date_vente) as date_vente,
                   SUM(lv.quantite) as quantite
            FROM ligne_vente lv
            JOIN vente v   ON lv.id_vente   = v.id
            JOIN article a ON lv.id_article = a.id
            GROUP BY lv.id_article, date(v.date_vente)
            ORDER BY lv.id_article, date_vente
            """;

        try (PrintWriter pw = new PrintWriter(new FileWriter(csv));
             Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {

            pw.println("id_article,reference,nom,date_vente,quantite");
            while (rs.next()) {
                pw.printf("%s,%s,%s,%s,%d%n",
                    rs.getString("id_article"),
                    escapeCsv(rs.getString("reference")),
                    escapeCsv(rs.getString("nom")),
                    rs.getString("date_vente"),
                    rs.getInt("quantite"));
            }
        }
        return csv;
    }

    // ── Export JSON des stocks (via Gson) ────────────────────────────────────
    private static File exporterStocksJSON() throws SQLException, IOException {
        File jsonFile = File.createTempFile("stocks_", ".json");
        jsonFile.deleteOnExit();

        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sql = "SELECT id, reference, nom, quantite, seuil_min, prix_achat, prix_vente FROM article";

        JsonObject root = new JsonObject();
        try (Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String id = String.valueOf(rs.getInt("id"));
                JsonObject art = new JsonObject();
                art.addProperty("reference",  rs.getString("reference"));
                art.addProperty("nom",        rs.getString("nom"));
                art.addProperty("stock",      rs.getInt("quantite"));
                art.addProperty("seuil_min",  rs.getInt("seuil_min"));
                art.addProperty("prix_achat", rs.getDouble("prix_achat"));
                art.addProperty("prix_vente", rs.getDouble("prix_vente"));
                root.add(id, art);
            }
        }

        Files.writeString(jsonFile.toPath(), new GsonBuilder().setPrettyPrinting().create().toJson(root));
        return jsonFile;
    }

    // ── Appel du script Python ───────────────────────────────────────────────
    private static String appellerPython(File csv, File stocksJson) throws IOException, InterruptedException {
        String script = getPythonScript();

        for (String python : new String[]{"python3", "python"}) {
            ProcessBuilder pb = new ProcessBuilder(python, script,
                csv.getAbsolutePath(), stocksJson.getAbsolutePath());
            pb.redirectErrorStream(false);

            Process process = pb.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) output.append(line).append("\n");
            }

            StringBuilder errors = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = reader.readLine()) != null) errors.append(line).append("\n");
            }

            int exitCode = process.waitFor();

            if (exitCode == 0 && output.length() > 0) {
                System.out.println("✅ Python IA exécuté avec succès (" + python + ")");
                return output.toString();
            }
            System.err.println("⚠️ Erreur Python (" + python + "): " + errors);
        }

        throw new IOException("Python introuvable ou erreur d'exécution. Installez Python + scikit-learn.");
    }

    // ── Parsing du JSON retourné par Python (via Gson) ───────────────────────
    private static List<ResultatIA> parserResultats(String jsonStr) {
        List<ResultatIA> liste = new ArrayList<>();
        JsonArray array = JsonParser.parseString(jsonStr.trim()).getAsJsonArray();

        for (JsonElement el : array) {
            JsonObject o = el.getAsJsonObject();
            ResultatIA r = new ResultatIA();
            r.idArticle         = o.get("id_article").getAsString();
            r.reference         = o.get("reference").getAsString();
            r.nom               = o.get("nom").getAsString();
            r.stockActuel       = o.get("stock_actuel").getAsInt();
            r.moyVentesJour     = o.get("moy_ventes_jour").getAsDouble();
            r.moyVentesSemaine  = o.get("moy_ventes_semaine").getAsDouble();
            r.moyVentesMois     = o.get("moy_ventes_mois").getAsDouble();
            r.joursAvantRupture = o.get("jours_avant_rupture").getAsInt();
            r.tendance          = o.get("tendance").getAsString();
            r.qteRecommandee    = o.get("qte_recommandee").getAsInt();
            r.coutEstime        = o.get("cout_estime").getAsDouble();
            r.niveauAlerte      = o.get("niveau_alerte").getAsString();
            r.modeleIA          = o.get("modele_ia").getAsString();
            liste.add(r);
        }
        return liste;
    }

    // ── Méthode principale appelée par le contrôleur ─────────────────────────
    public static List<ResultatIA> analyser() throws Exception {
        System.out.println("🤖 Démarrage de l'analyse IA...");

        File csv        = exporterVentesCSV();
        File stocksJson = exporterStocksJSON();

        System.out.println("📤 Données exportées → Python");
        String jsonResult = appellerPython(csv, stocksJson);

        System.out.println("📥 Résultats reçus de Python");
        return parserResultats(jsonResult);
    }

    // ── Utilitaire ───────────────────────────────────────────────────────────
    private static String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n"))
            return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }
}
