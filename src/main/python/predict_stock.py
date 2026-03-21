#!/usr/bin/env python3
"""
Script de prédiction IA pour UnimaStock
Utilise scikit-learn (Linear Regression + Moving Average)

Entrée  : fichier CSV avec l'historique des ventes par article
Sortie  : JSON avec les prédictions par article

Usage:
    python predict_stock.py <chemin_csv>
"""

import sys
import json
import csv
from datetime import datetime, timedelta
from collections import defaultdict

# ── Imports IA ──────────────────────────────────────────────────────────────
try:
    import numpy as np
    from sklearn.linear_model import LinearRegression
    SKLEARN_AVAILABLE = True
except ImportError:
    SKLEARN_AVAILABLE = False

# ── Lecture du CSV ───────────────────────────────────────────────────────────
def lire_ventes(chemin_csv):
    """
    Lit le CSV exporté par Java.
    Format attendu: id_article,reference,nom,date_vente,quantite
    """
    ventes_par_article = defaultdict(list)

    with open(chemin_csv, newline='', encoding='utf-8') as f:
        reader = csv.DictReader(f)
        for row in reader:
            id_art = row['id_article']
            ventes_par_article[id_art].append({
                'reference': row['reference'],
                'nom':       row['nom'],
                'date':      row['date_vente'][:10],   # YYYY-MM-DD
                'quantite':  int(row['quantite'])
            })

    return ventes_par_article

# ── Agrégation par jour ──────────────────────────────────────────────────────
def agreger_par_jour(ventes):
    """Regroupe les ventes par date et calcule le total journalier."""
    par_jour = defaultdict(int)
    for v in ventes:
        par_jour[v['date']] += v['quantite']
    return dict(sorted(par_jour.items()))

# ── Modèle IA : Linear Regression ───────────────────────────────────────────
def predire_avec_regression(par_jour, jours_futur=30):
    """
    Entraîne une régression linéaire sur l'historique.
    X = numéro du jour (0, 1, 2, ...)
    y = quantité vendue ce jour-là

    Retourne la prédiction moyenne pour les 30 prochains jours.
    """
    if not SKLEARN_AVAILABLE or len(par_jour) < 3:
        # Fallback : moyenne simple si pas assez de données
        if len(par_jour) == 0:
            return 0.0, "STABLE", 0.0
        moy = sum(par_jour.values()) / len(par_jour)
        return moy, "STABLE", moy * jours_futur

    dates  = sorted(par_jour.keys())
    X = np.array(range(len(dates))).reshape(-1, 1)
    y = np.array([par_jour[d] for d in dates])

    # Entraînement du modèle
    model = LinearRegression()
    model.fit(X, y)

    # Prédiction pour les 30 prochains jours
    n = len(dates)
    X_futur = np.array(range(n, n + jours_futur)).reshape(-1, 1)
    predictions = model.predict(X_futur)
    predictions = np.maximum(predictions, 0)   # pas de valeurs négatives

    moy_jour_futur = float(np.mean(predictions))
    total_futur    = float(np.sum(predictions))

    # Tendance : pente du modèle
    pente = float(model.coef_[0])
    if   pente >  0.05: tendance = "HAUSSE"
    elif pente < -0.05: tendance = "BAISSE"
    else:               tendance = "STABLE"

    return moy_jour_futur, tendance, total_futur

# ── Calcul des jours avant rupture ──────────────────────────────────────────
def jours_avant_rupture(stock_actuel, moy_jour):
    if moy_jour <= 0:
        return 999
    return max(0, int(stock_actuel / moy_jour))

# ── Calcul de la quantité recommandée ───────────────────────────────────────
def quantite_recommandee(total_30j, tendance, stock_actuel, seuil_min):
    base = total_30j * 1.2   # marge sécurité 20%
    if tendance == "HAUSSE":
        base *= 1.3
    elif tendance == "BAISSE":
        base *= 0.8
    minimum = max(seuil_min * 2, 10)
    qte = max(int(base), minimum) - stock_actuel
    return max(qte, 0)

# ── Traitement principal ─────────────────────────────────────────────────────
def traiter(chemin_csv, stocks_json):
    """
    stocks_json : dict { id_article: {stock, seuil_min, prix_achat, ...} }
    """
    ventes_par_article = lire_ventes(chemin_csv)
    resultats = []

    # Traiter aussi les articles sans ventes
    tous_ids = set(ventes_par_article.keys()) | set(stocks_json.keys())

    for id_art in tous_ids:
        info   = stocks_json.get(id_art, {})
        ventes = ventes_par_article.get(id_art, [])

        reference  = info.get('reference', ventes[0]['reference'] if ventes else '?')
        nom        = info.get('nom',       ventes[0]['nom']       if ventes else '?')
        stock      = int(info.get('stock', 0))
        seuil_min  = int(info.get('seuil_min', 5))
        prix_achat = float(info.get('prix_achat', 0))
        prix_vente = float(info.get('prix_vente', 0))

        par_jour = agreger_par_jour(ventes)

        moy_jour, tendance, total_30j = predire_avec_regression(par_jour)

        jours_rupture = jours_avant_rupture(stock, moy_jour)
        qte_reco      = quantite_recommandee(total_30j, tendance, stock, seuil_min)

        # Fallback si prix_achat = 0 : utiliser prix_vente * 0.7 (marge 30%)
        if prix_achat <= 0 and prix_vente > 0:
            prix_achat = prix_vente * 0.7
        cout_estime   = qte_reco * prix_achat

        # Niveau d'alerte
        if stock == 0 or jours_rupture <= 3:
            niveau = "CRITIQUE"
        elif stock <= seuil_min or jours_rupture <= 7:
            niveau = "URGENT"
        elif stock <= seuil_min * 1.5 or jours_rupture <= 14:
            niveau = "ATTENTION"
        else:
            niveau = "NORMAL"

        resultats.append({
            "id_article":          id_art,
            "reference":           reference,
            "nom":                 nom,
            "stock_actuel":        stock,
            "moy_ventes_jour":     round(moy_jour, 3),
            "moy_ventes_semaine":  round(moy_jour * 7, 3),
            "moy_ventes_mois":     round(total_30j, 3),
            "jours_avant_rupture": jours_rupture,
            "tendance":            tendance,
            "qte_recommandee":     qte_reco,
            "cout_estime":         round(cout_estime, 2),
            "niveau_alerte":       niveau,
            "modele_ia":           "LinearRegression" if SKLEARN_AVAILABLE and len(par_jour) >= 3 else "Moyenne"
        })

    # Trier par jours_avant_rupture croissant
    resultats.sort(key=lambda x: x['jours_avant_rupture'])
    return resultats

# ── Point d'entrée ───────────────────────────────────────────────────────────
if __name__ == "__main__":
    if len(sys.argv) < 3:
        print(json.dumps({"erreur": "Usage: predict_stock.py <ventes.csv> <stocks.json>"}))
        sys.exit(1)

    chemin_csv   = sys.argv[1]
    chemin_stock = sys.argv[2]

    with open(chemin_stock, encoding='utf-8') as f:
        stocks_json = json.load(f)

    resultats = traiter(chemin_csv, stocks_json)
    print(json.dumps(resultats, ensure_ascii=False, indent=2))
