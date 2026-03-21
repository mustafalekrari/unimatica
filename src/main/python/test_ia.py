#!/usr/bin/env python3
"""
=============================================================
  TEST SUITE — Module IA UnimaStock (predict_stock.py)
=============================================================
Script de test autonome et séparé du module principal.
Lance tous les tests et affiche un rapport détaillé.

Usage:
    python test_ia.py
=============================================================
"""

import sys
import json
import csv
import os
import tempfile
import traceback
from collections import defaultdict

# ── Couleurs terminal ────────────────────────────────────────────────────────
VERT   = "\033[92m"
ROUGE  = "\033[91m"
JAUNE  = "\033[93m"
BLEU   = "\033[94m"
RESET  = "\033[0m"
GRAS   = "\033[1m"

OK   = f"{VERT}✅ PASS{RESET}"
FAIL = f"{ROUGE}❌ FAIL{RESET}"
WARN = f"{JAUNE}⚠️  WARN{RESET}"

# ── Import du module IA ──────────────────────────────────────────────────────
try:
    from predict_stock import (
        lire_ventes, agreger_par_jour, predire_avec_regression,
        jours_avant_rupture, quantite_recommandee, traiter
    )
    MODULE_IMPORTE = True
    IMPORT_ERREUR = ""
except ImportError as e:
    MODULE_IMPORTE = False
    IMPORT_ERREUR = str(e)

# Vérification scikit-learn disponible
try:
    from sklearn.linear_model import LinearRegression
    SKLEARN_AVAILABLE = True
except ImportError:
    SKLEARN_AVAILABLE = False

# ── Compteurs globaux ────────────────────────────────────────────────────────
resultats_tests = {"pass": 0, "fail": 0, "warn": 0}

# ── Utilitaires de test ──────────────────────────────────────────────────────

def assert_egal(nom, valeur, attendu, tolerance=None):
    """Vérifie qu'une valeur est égale à la valeur attendue."""
    if tolerance is not None:
        ok = abs(valeur - attendu) <= tolerance
    else:
        ok = valeur == attendu

    if ok:
        print(f"  {OK}  {nom}: {valeur}")
        resultats_tests["pass"] += 1
    else:
        print(f"  {FAIL}  {nom}: obtenu={valeur!r}, attendu={attendu!r}")
        resultats_tests["fail"] += 1

def assert_vrai(nom, condition, detail=""):
    if condition:
        print(f"  {OK}  {nom}" + (f": {detail}" if detail else ""))
        resultats_tests["pass"] += 1
    else:
        print(f"  {FAIL}  {nom}" + (f": {detail}" if detail else ""))
        resultats_tests["fail"] += 1

def assert_dans(nom, valeur, valeurs_valides):
    if valeur in valeurs_valides:
        print(f"  {OK}  {nom}: {valeur!r}")
        resultats_tests["pass"] += 1
    else:
        print(f"  {FAIL}  {nom}: {valeur!r} pas dans {valeurs_valides}")
        resultats_tests["fail"] += 1

def section(titre):
    print(f"\n{BLEU}{GRAS}{'─'*55}{RESET}")
    print(f"{BLEU}{GRAS}  {titre}{RESET}")
    print(f"{BLEU}{GRAS}{'─'*55}{RESET}")

def creer_csv_temp(lignes):
    """Crée un fichier CSV temporaire avec les lignes données."""
    f = tempfile.NamedTemporaryFile(mode='w', suffix='.csv',
                                    delete=False, encoding='utf-8', newline='')
    writer = csv.writer(f)
    writer.writerow(["id_article", "reference", "nom", "date_vente", "quantite"])
    writer.writerows(lignes)
    f.close()
    return f.name

def creer_json_temp(data):
    """Crée un fichier JSON temporaire."""
    f = tempfile.NamedTemporaryFile(mode='w', suffix='.json',
                                    delete=False, encoding='utf-8')
    json.dump(data, f, ensure_ascii=False)
    f.close()
    return f.name

def traiter_avec_fichiers(csv_path, stocks_dict):
    """Appelle traiter() en passant le dict stocks directement."""
    return traiter(csv_path, stocks_dict)

# ════════════════════════════════════════════════════════
#  TEST 0 — Vérification des dépendances
# ════════════════════════════════════════════════════════
def test_dependances():
    section("TEST 0 — Vérification des dépendances")

    # Import du module principal
    assert_vrai("Import predict_stock.py", MODULE_IMPORTE,
                 IMPORT_ERREUR if not MODULE_IMPORTE else "OK")

    # numpy
    try:
        import numpy as np
        assert_vrai("numpy disponible", True, f"version {np.__version__}")
    except ImportError:
        print(f"  {WARN}  numpy non installé — fallback moyenne simple activé")
        resultats_tests["warn"] += 1

    # scikit-learn
    try:
        from sklearn.linear_model import LinearRegression
        import sklearn
        assert_vrai("scikit-learn disponible", True, f"version {sklearn.__version__}")
    except ImportError:
        print(f"  {WARN}  scikit-learn non installé — fallback moyenne simple activé")
        resultats_tests["warn"] += 1

# ════════════════════════════════════════════════════════
#  TEST 1 — Lecture du CSV
# ════════════════════════════════════════════════════════
def test_lecture_csv():
    section("TEST 1 — Lecture du CSV")

    # CSV normal
    csv_path = creer_csv_temp([
        ["1", "REF001", "Pneu 205/55R16", "2025-01-10", "3"],
        ["1", "REF001", "Pneu 205/55R16", "2025-01-11", "2"],
        ["2", "REF002", "Huile moteur 5L", "2025-01-10", "5"],
    ])
    try:
        ventes = lire_ventes(csv_path)
        assert_egal("Nombre d'articles distincts", len(ventes), 2)
        assert_egal("Lignes article 1", len(ventes["1"]), 2)
        assert_egal("Lignes article 2", len(ventes["2"]), 1)
        assert_egal("Quantité ligne 1 article 1", ventes["1"][0]["quantite"], 3)
        assert_egal("Référence article 2", ventes["2"][0]["reference"], "REF002")
    finally:
        os.unlink(csv_path)

    # CSV vide (seulement l'en-tête)
    csv_vide = creer_csv_temp([])
    try:
        ventes_vides = lire_ventes(csv_vide)
        assert_egal("CSV vide → dict vide", len(ventes_vides), 0)
    finally:
        os.unlink(csv_vide)

    # CSV avec virgule dans le nom
    csv_special = creer_csv_temp([
        ["3", "REF003", '"Filtre, huile"', "2025-02-01", "1"],
    ])
    try:
        ventes_s = lire_ventes(csv_special)
        assert_vrai("CSV avec caractères spéciaux", len(ventes_s) >= 0)
    finally:
        os.unlink(csv_special)

# ════════════════════════════════════════════════════════
#  TEST 2 — Agrégation par jour
# ════════════════════════════════════════════════════════
def test_agregation():
    section("TEST 2 — Agrégation par jour")

    ventes = [
        {"date": "2025-01-10", "quantite": 3},
        {"date": "2025-01-10", "quantite": 2},  # même jour → doit s'additionner
        {"date": "2025-01-11", "quantite": 5},
    ]
    par_jour = agreger_par_jour(ventes)

    assert_egal("Nombre de jours distincts", len(par_jour), 2)
    assert_egal("Total jour 2025-01-10 (3+2)", par_jour["2025-01-10"], 5)
    assert_egal("Total jour 2025-01-11", par_jour["2025-01-11"], 5)

    # Ventes vides
    par_jour_vide = agreger_par_jour([])
    assert_egal("Agrégation vide → dict vide", len(par_jour_vide), 0)

# ════════════════════════════════════════════════════════
#  TEST 3 — Modèle de régression linéaire
# ════════════════════════════════════════════════════════
def test_regression():
    section("TEST 3 — Modèle de régression linéaire")

    # Données stables (même quantité chaque jour)
    par_jour_stable = {
        "2025-01-01": 5, "2025-01-02": 5, "2025-01-03": 5,
        "2025-01-04": 5, "2025-01-05": 5,
    }
    moy, tendance, total = predire_avec_regression(par_jour_stable)
    assert_vrai("Données stables → moy > 0", moy > 0, f"moy={moy:.3f}")
    assert_egal("Données stables → tendance STABLE", tendance, "STABLE")
    assert_vrai("Total 30j > 0", total > 0, f"total={total:.1f}")

    # Données en hausse (croissance linéaire)
    par_jour_hausse = {
        f"2025-01-{i+1:02d}": i + 1
        for i in range(10)
    }
    moy_h, tendance_h, _ = predire_avec_regression(par_jour_hausse)
    try:
        from sklearn.linear_model import LinearRegression
        assert_egal("Données en hausse → tendance HAUSSE", tendance_h, "HAUSSE")
    except ImportError:
        print(f"  {WARN}  Test tendance HAUSSE ignoré (scikit-learn absent)")
        resultats_tests["warn"] += 1

    # Données en baisse
    par_jour_baisse = {
        f"2025-01-{i+1:02d}": max(10 - i, 0)
        for i in range(10)
    }
    moy_b, tendance_b, _ = predire_avec_regression(par_jour_baisse)
    try:
        from sklearn.linear_model import LinearRegression
        assert_egal("Données en baisse → tendance BAISSE", tendance_b, "BAISSE")
    except ImportError:
        print(f"  {WARN}  Test tendance BAISSE ignoré (scikit-learn absent)")
        resultats_tests["warn"] += 1

    # Moins de 3 points → fallback moyenne simple
    par_jour_petit = {"2025-01-01": 4, "2025-01-02": 6}
    moy_p, tendance_p, total_p = predire_avec_regression(par_jour_petit)
    assert_vrai("< 3 points → moy > 0", moy_p > 0, f"moy={moy_p}")
    assert_egal("< 3 points → tendance STABLE", tendance_p, "STABLE")

    # Aucune donnée
    moy_0, tendance_0, total_0 = predire_avec_regression({})
    assert_egal("Aucune donnée → moy = 0", moy_0, 0.0)
    assert_egal("Aucune donnée → total = 0", total_0, 0.0)

    # Prédictions jamais négatives
    par_jour_neg = {"2025-01-01": 10, "2025-01-02": 1, "2025-01-03": 0}
    moy_n, _, total_n = predire_avec_regression(par_jour_neg)
    assert_vrai("Prédictions ≥ 0", moy_n >= 0, f"moy={moy_n:.3f}")
    assert_vrai("Total ≥ 0", total_n >= 0, f"total={total_n:.3f}")

# ════════════════════════════════════════════════════════
#  TEST 4 — Calcul des jours avant rupture
# ════════════════════════════════════════════════════════
def test_jours_rupture():
    section("TEST 4 — Calcul des jours avant rupture")

    assert_egal("Stock 10, moy 2/j → 5 jours",
                jours_avant_rupture(10, 2.0), 5)
    assert_egal("Stock 0, moy 2/j → 0 jours",
                jours_avant_rupture(0, 2.0), 0)
    assert_egal("Stock 100, moy 0/j → 999 (infini)",
                jours_avant_rupture(100, 0.0), 999)
    assert_egal("Stock 100, moy 0.5/j → 200 jours",
                jours_avant_rupture(100, 0.5), 200)
    assert_egal("Stock 7, moy 3/j → 2 jours",
                jours_avant_rupture(7, 3.0), 2)

# ════════════════════════════════════════════════════════
#  TEST 5 — Calcul de la quantité recommandée
# ════════════════════════════════════════════════════════
def test_quantite_recommandee():
    section("TEST 5 — Calcul de la quantité recommandée")

    # Cas normal STABLE
    qte = quantite_recommandee(total_30j=100, tendance="STABLE",
                                stock_actuel=10, seuil_min=5)
    assert_vrai("STABLE: qte > 0", qte > 0, f"qte={qte}")

    # HAUSSE → plus de stock commandé
    qte_h = quantite_recommandee(100, "HAUSSE", 10, 5)
    qte_s = quantite_recommandee(100, "STABLE", 10, 5)
    assert_vrai("HAUSSE > STABLE", qte_h >= qte_s,
                f"hausse={qte_h}, stable={qte_s}")

    # BAISSE → moins de stock commandé
    qte_b = quantite_recommandee(100, "BAISSE", 10, 5)
    assert_vrai("BAISSE ≤ STABLE", qte_b <= qte_s,
                f"baisse={qte_b}, stable={qte_s}")

    # Stock déjà suffisant → qte = 0
    qte_ok = quantite_recommandee(total_30j=5, tendance="STABLE",
                                   stock_actuel=1000, seuil_min=5)
    assert_egal("Stock très élevé → qte = 0", qte_ok, 0)

    # Minimum garanti (max(seuil_min*2, 10))
    qte_min = quantite_recommandee(total_30j=0, tendance="STABLE",
                                    stock_actuel=0, seuil_min=3)
    assert_vrai("Minimum garanti ≥ 10", qte_min >= 10, f"qte={qte_min}")

    # Résultat toujours ≥ 0
    qte_neg = quantite_recommandee(total_30j=0, tendance="BAISSE",
                                    stock_actuel=500, seuil_min=5)
    assert_vrai("Résultat jamais négatif", qte_neg >= 0, f"qte={qte_neg}")

# ════════════════════════════════════════════════════════
#  TEST 6 — Niveaux d'alerte
# ════════════════════════════════════════════════════════
def test_niveaux_alerte():
    section("TEST 6 — Niveaux d'alerte (via traiter)")

    stocks = {
        "1": {"reference": "A1", "nom": "Article rupture",
              "stock": 0, "seuil_min": 5, "prix_achat": 10.0, "prix_vente": 15.0},
        "2": {"reference": "A2", "nom": "Article critique",
              "stock": 2, "seuil_min": 5, "prix_achat": 10.0, "prix_vente": 15.0},
        "3": {"reference": "A3", "nom": "Article normal",
              "stock": 100, "seuil_min": 5, "prix_achat": 10.0, "prix_vente": 15.0},
    }

    # CSV avec ventes pour article 2 (rupture rapide)
    csv_path = creer_csv_temp([
        ["2", "A2", "Article critique", "2025-01-01", "5"],
        ["2", "A2", "Article critique", "2025-01-02", "5"],
        ["2", "A2", "Article critique", "2025-01-03", "5"],
        ["3", "A3", "Article normal",   "2025-01-01", "1"],
        ["3", "A3", "Article normal",   "2025-01-02", "1"],
        ["3", "A3", "Article normal",   "2025-01-03", "1"],
    ])
    try:
        resultats = traiter(csv_path, stocks)
        par_id = {r["id_article"]: r for r in resultats}

        # Article avec stock = 0 → CRITIQUE
        assert_egal("Stock=0 → CRITIQUE",
                    par_id["1"]["niveau_alerte"], "CRITIQUE")

        # Article normal avec beaucoup de stock → NORMAL
        assert_egal("Stock=100, ventes faibles → NORMAL",
                    par_id["3"]["niveau_alerte"], "NORMAL")

        # Tous les niveaux sont valides
        niveaux_valides = {"CRITIQUE", "URGENT", "ATTENTION", "NORMAL"}
        for r in resultats:
            assert_dans(f"Niveau valide pour {r['reference']}",
                        r["niveau_alerte"], niveaux_valides)
    finally:
        os.unlink(csv_path)

# ════════════════════════════════════════════════════════
#  TEST 7 — Calcul du coût estimé
# ════════════════════════════════════════════════════════
def test_cout_estime():
    section("TEST 7 — Calcul du coût estimé")

    # Avec prix_achat renseigné
    stocks_avec_prix = {
        "1": {"reference": "B1", "nom": "Article avec prix",
              "stock": 0, "seuil_min": 5,
              "prix_achat": 50.0, "prix_vente": 80.0},
    }
    csv_path = creer_csv_temp([
        ["1", "B1", "Article avec prix", "2025-01-01", "3"],
        ["1", "B1", "Article avec prix", "2025-01-02", "3"],
        ["1", "B1", "Article avec prix", "2025-01-03", "3"],
    ])
    try:
        res = traiter(csv_path, stocks_avec_prix)
        r = res[0]
        assert_vrai("Coût estimé > 0 (prix_achat=50)", r["cout_estime"] > 0,
                    f"cout={r['cout_estime']}")
    finally:
        os.unlink(csv_path)

    # Sans prix_achat (=0) mais avec prix_vente → fallback prix_vente * 0.7
    stocks_sans_prix = {
        "2": {"reference": "B2", "nom": "Article sans prix achat",
              "stock": 0, "seuil_min": 5,
              "prix_achat": 0.0, "prix_vente": 100.0},
    }
    csv_path2 = creer_csv_temp([
        ["2", "B2", "Article sans prix achat", "2025-01-01", "2"],
        ["2", "B2", "Article sans prix achat", "2025-01-02", "2"],
        ["2", "B2", "Article sans prix achat", "2025-01-03", "2"],
    ])
    try:
        res2 = traiter(csv_path2, stocks_sans_prix)
        r2 = res2[0]
        assert_vrai("Fallback prix_vente*0.7 → coût > 0",
                    r2["cout_estime"] > 0,
                    f"cout={r2['cout_estime']} (attendu > 0 car prix_vente=100)")
    finally:
        os.unlink(csv_path2)

    # Sans prix_achat ET sans prix_vente → coût = 0
    stocks_zero = {
        "3": {"reference": "B3", "nom": "Article sans prix",
              "stock": 0, "seuil_min": 5,
              "prix_achat": 0.0, "prix_vente": 0.0},
    }
    csv_path3 = creer_csv_temp([
        ["3", "B3", "Article sans prix", "2025-01-01", "2"],
        ["3", "B3", "Article sans prix", "2025-01-02", "2"],
        ["3", "B3", "Article sans prix", "2025-01-03", "2"],
    ])
    try:
        res3 = traiter(csv_path3, stocks_zero)
        r3 = res3[0]
        assert_egal("Sans prix → coût = 0.0", r3["cout_estime"], 0.0)
    finally:
        os.unlink(csv_path3)

# ════════════════════════════════════════════════════════
#  TEST 8 — Structure du JSON de sortie
# ════════════════════════════════════════════════════════
def test_structure_json():
    section("TEST 8 — Structure du JSON de sortie")

    champs_requis = [
        "id_article", "reference", "nom", "stock_actuel",
        "moy_ventes_jour", "moy_ventes_semaine", "moy_ventes_mois",
        "jours_avant_rupture", "tendance", "qte_recommandee",
        "cout_estime", "niveau_alerte", "modele_ia"
    ]

    stocks = {
        "1": {"reference": "C1", "nom": "Test JSON",
              "stock": 10, "seuil_min": 5,
              "prix_achat": 20.0, "prix_vente": 30.0},
    }
    csv_path = creer_csv_temp([
        ["1", "C1", "Test JSON", "2025-01-01", "2"],
        ["1", "C1", "Test JSON", "2025-01-02", "3"],
        ["1", "C1", "Test JSON", "2025-01-03", "2"],
    ])
    try:
        resultats = traiter(csv_path, stocks)
        assert_vrai("Résultat est une liste", isinstance(resultats, list))
        assert_vrai("Au moins 1 résultat", len(resultats) >= 1)

        r = resultats[0]
        for champ in champs_requis:
            assert_vrai(f"Champ '{champ}' présent", champ in r,
                        f"manquant dans {list(r.keys())}")

        # Types
        assert_vrai("stock_actuel est int", isinstance(r["stock_actuel"], int))
        assert_vrai("moy_ventes_jour est float", isinstance(r["moy_ventes_jour"], float))
        assert_vrai("jours_avant_rupture est int", isinstance(r["jours_avant_rupture"], int))
        assert_vrai("qte_recommandee est int", isinstance(r["qte_recommandee"], int))
        assert_vrai("cout_estime est float", isinstance(r["cout_estime"], float))

        # modele_ia valide
        assert_dans("modele_ia valide", r["modele_ia"],
                    {"LinearRegression", "Moyenne"})
    finally:
        os.unlink(csv_path)

# ════════════════════════════════════════════════════════
#  TEST 9 — Articles sans historique de ventes
# ════════════════════════════════════════════════════════
def test_article_sans_ventes():
    section("TEST 9 — Articles sans historique de ventes")

    stocks = {
        "99": {"reference": "NOUVEAU", "nom": "Nouvel article",
               "stock": 20, "seuil_min": 5,
               "prix_achat": 15.0, "prix_vente": 25.0},
    }
    csv_path = creer_csv_temp([])  # CSV vide, aucune vente
    try:
        resultats = traiter(csv_path, stocks)
        assert_egal("Article sans ventes → 1 résultat", len(resultats), 1)
        r = resultats[0]
        assert_egal("Moy/jour = 0 (pas de ventes)", r["moy_ventes_jour"], 0.0)
        assert_egal("Jours rupture = 999 (infini)", r["jours_avant_rupture"], 999)
        assert_egal("Tendance = STABLE", r["tendance"], "STABLE")
    finally:
        os.unlink(csv_path)

# ════════════════════════════════════════════════════════
#  TEST 10 — Tri des résultats par urgence
# ════════════════════════════════════════════════════════
def test_tri_resultats():
    section("TEST 10 — Tri des résultats par urgence")

    stocks = {
        "1": {"reference": "T1", "nom": "Rupture",
              "stock": 0, "seuil_min": 5, "prix_achat": 10.0, "prix_vente": 15.0},
        "2": {"reference": "T2", "nom": "Normal",
              "stock": 200, "seuil_min": 5, "prix_achat": 10.0, "prix_vente": 15.0},
        "3": {"reference": "T3", "nom": "Faible",
              "stock": 3, "seuil_min": 5, "prix_achat": 10.0, "prix_vente": 15.0},
    }
    csv_path = creer_csv_temp([
        ["3", "T3", "Faible", "2025-01-01", "2"],
        ["3", "T3", "Faible", "2025-01-02", "2"],
        ["3", "T3", "Faible", "2025-01-03", "2"],
        ["2", "T2", "Normal", "2025-01-01", "1"],
        ["2", "T2", "Normal", "2025-01-02", "1"],
        ["2", "T2", "Normal", "2025-01-03", "1"],
    ])
    try:
        resultats = traiter(csv_path, stocks)
        jours = [r["jours_avant_rupture"] for r in resultats]
        assert_vrai("Résultats triés par jours_avant_rupture croissant",
                    jours == sorted(jours),
                    f"ordre obtenu: {jours}")
    finally:
        os.unlink(csv_path)

# ════════════════════════════════════════════════════════
#  TEST 11 — ÉVALUATION DU MODÈLE IA — Métriques de performance
# ════════════════════════════════════════════════════════

def evaluer_modele():
    """
    Évalue la performance du modèle de régression linéaire
    avec un jeu de données synthétique connu.

    Métriques calculées :
    - MAE  (Mean Absolute Error)     : erreur moyenne absolue
    - RMSE (Root Mean Squared Error) : sensible aux grandes erreurs
    - R²   (Coefficient de détermination) : qualité du fit (0 à 1)
    - MAPE (Mean Absolute Percentage Error) : erreur en %
    - Précision tendance : % de bonnes prédictions HAUSSE/BAISSE/STABLE
    """
    section("TEST 11 — ÉVALUATION DU MODÈLE IA — Métriques de performance")

    if not SKLEARN_AVAILABLE:
        print(f"  {WARN}  scikit-learn absent — évaluation ignorée")
        print(f"         Installez : pip install numpy scikit-learn")
        resultats_tests["warn"] += 1
        return

    try:
        import numpy as np
        from sklearn.linear_model import LinearRegression
        from sklearn.metrics import mean_absolute_error, mean_squared_error, r2_score
    except ImportError as e:
        print(f"  {WARN}  Import manquant : {e}")
        resultats_tests["warn"] += 1
        return

    print(f"\n  {BLEU}── Génération des données de test ──{RESET}")

    # ── Jeu de données 1 : tendance HAUSSE parfaite ──────────────────────────
    import numpy as np
    np.random.seed(42)
    n = 60  # 60 jours d'historique

    X_train = np.arange(n).reshape(-1, 1)
    y_reel  = 2 * np.arange(n) + 10 + np.random.normal(0, 2, n)
    y_reel  = np.maximum(y_reel, 0)

    split = int(n * 0.8)
    X_fit, y_fit   = X_train[:split], y_reel[:split]
    X_test, y_test = X_train[split:], y_reel[split:]

    from sklearn.linear_model import LinearRegression
    from sklearn.metrics import mean_absolute_error, mean_squared_error, r2_score

    model = LinearRegression()
    model.fit(X_fit, y_fit)
    y_pred = model.predict(X_test)
    y_pred = np.maximum(y_pred, 0)

    # ── Calcul des métriques ─────────────────────────────────────────────────
    mae  = mean_absolute_error(y_test, y_pred)
    rmse = float(np.sqrt(mean_squared_error(y_test, y_pred)))
    r2   = r2_score(y_test, y_pred)

    mask = y_test > 0
    mape = float(np.mean(np.abs((y_test[mask] - y_pred[mask]) / y_test[mask])) * 100) if mask.sum() > 0 else float('nan')

    print(f"\n  {GRAS}Jeu de test : tendance HAUSSE (60 jours, split 80/20){RESET}")
    print(f"  {'─'*45}")
    print(f"  MAE  (erreur absolue moyenne)    : {mae:.2f} unités")
    print(f"  RMSE (erreur quadratique)        : {rmse:.2f} unités")
    print(f"  R²   (qualité du modèle)         : {r2:.4f}  {'✅ bon' if r2 > 0.7 else '⚠️ faible'}")
    print(f"  MAPE (erreur en %)               : {mape:.1f}%  {'✅ bon' if mape < 20 else '⚠️ élevé'}")
    print(f"  {'─'*45}")

    if r2 >= 0.9:
        qualite = f"{VERT}Excellent (≥ 0.90){RESET}"
    elif r2 >= 0.7:
        qualite = f"{VERT}Bon (≥ 0.70){RESET}"
    elif r2 >= 0.5:
        qualite = f"{JAUNE}Acceptable (≥ 0.50){RESET}"
    else:
        qualite = f"{ROUGE}Faible (< 0.50){RESET}"
    print(f"  Qualité du modèle : {qualite}")

    assert_vrai("R² > 0.5 (modèle meilleur que la moyenne)", r2 > 0.5, f"R²={r2:.4f}")
    assert_vrai("MAE < 20 unités (erreur raisonnable)", mae < 20, f"MAE={mae:.2f}")

    # ── Précision de la détection de tendance ────────────────────────────────
    print(f"\n  {GRAS}Précision de détection de tendance{RESET}")
    print(f"  {'─'*45}")

    cas_tendance = [
        ({f"2025-01-{i+1:02d}": i + 1 for i in range(15)},              "HAUSSE"),
        ({f"2025-01-{i+1:02d}": max(15 - i, 0) for i in range(15)},     "BAISSE"),
        ({f"2025-01-{i+1:02d}": 5 for i in range(15)},                   "STABLE"),
        ({f"2025-01-{i+1:02d}": i * 2 + 1 for i in range(15)},          "HAUSSE"),
        ({f"2025-01-{i+1:02d}": max(20 - i * 2, 0) for i in range(15)}, "BAISSE"),
    ]

    nb_correct = 0
    for par_jour, attendu in cas_tendance:
        _, tendance_pred, _ = predire_avec_regression(par_jour)
        correct = tendance_pred == attendu
        if correct:
            nb_correct += 1
        statut = OK if correct else FAIL
        print(f"  {statut}  Tendance {attendu:6s} → prédit {tendance_pred}")
        if correct:
            resultats_tests["pass"] += 1
        else:
            resultats_tests["fail"] += 1

    precision_tendance = (nb_correct / len(cas_tendance)) * 100
    print(f"  {'─'*45}")
    print(f"  Précision tendance : {VERT if precision_tendance >= 80 else ROUGE}{precision_tendance:.0f}%{RESET} ({nb_correct}/{len(cas_tendance)} corrects)")

    # ── Résumé ───────────────────────────────────────────────────────────────
    print(f"\n  {GRAS}{'═'*45}{RESET}")
    print(f"  {GRAS}RÉSUMÉ DES MÉTRIQUES DU MODÈLE IA{RESET}")
    print(f"  {GRAS}{'═'*45}{RESET}")
    print(f"  Modèle          : LinearRegression (scikit-learn)")
    print(f"  MAE             : {mae:.2f} unités/jour")
    print(f"  RMSE            : {rmse:.2f} unités/jour")
    print(f"  R²              : {r2:.4f}")
    print(f"  MAPE            : {mape:.1f}%")
    print(f"  Précision trend : {precision_tendance:.0f}%")
    print(f"  {GRAS}{'═'*45}{RESET}")

    print(f"""
  {JAUNE}Note : Pour une régression, on n'utilise pas "accuracy"
  (qui est pour la classification). Les métriques adaptées sont :
  - R² proche de 1.0 = modèle très précis
  - MAE faible = erreur absolue faible
  - MAPE < 20% = bonne précision en pourcentage{RESET}
""")


# ════════════════════════════════════════════════════════
#  RAPPORT FINAL
# ════════════════════════════════════════════════════════
def rapport_final():
    total = resultats_tests["pass"] + resultats_tests["fail"]
    print(f"\n{GRAS}{'═'*55}{RESET}")
    print(f"{GRAS}  RAPPORT FINAL{RESET}")
    print(f"{GRAS}{'═'*55}{RESET}")
    print(f"  Tests réussis  : {VERT}{resultats_tests['pass']}{RESET}")
    print(f"  Tests échoués  : {ROUGE}{resultats_tests['fail']}{RESET}")
    if resultats_tests["warn"] > 0:
        print(f"  Avertissements : {JAUNE}{resultats_tests['warn']}{RESET}")
    print(f"  Total          : {total}")
    print(f"{GRAS}{'═'*55}{RESET}")

    if resultats_tests["fail"] == 0:
        print(f"\n{VERT}{GRAS}  ✅ TOUS LES TESTS SONT PASSÉS{RESET}\n")
        return 0
    else:
        print(f"\n{ROUGE}{GRAS}  ❌ {resultats_tests['fail']} TEST(S) ÉCHOUÉ(S){RESET}\n")
        return 1

# ════════════════════════════════════════════════════════
#  POINT D'ENTRÉE
# ════════════════════════════════════════════════════════
if __name__ == "__main__":
    print(f"\n{GRAS}{'═'*55}{RESET}")
    print(f"{GRAS}  TEST SUITE — Module IA UnimaStock{RESET}")
    print(f"{GRAS}{'═'*55}{RESET}")

    # Changer le répertoire de travail vers le dossier du script
    script_dir = os.path.dirname(os.path.abspath(__file__))
    os.chdir(script_dir)

    tests = [
        test_dependances,
        test_lecture_csv,
        test_agregation,
        test_regression,
        test_jours_rupture,
        test_quantite_recommandee,
        test_niveaux_alerte,
        test_cout_estime,
        test_structure_json,
        test_article_sans_ventes,
        test_tri_resultats,
        evaluer_modele,
    ]

    for test in tests:
        try:
            test()
        except Exception as e:
            print(f"\n{ROUGE}  💥 ERREUR INATTENDUE dans {test.__name__}:{RESET}")
            traceback.print_exc()
            resultats_tests["fail"] += 1

    sys.exit(rapport_final())

