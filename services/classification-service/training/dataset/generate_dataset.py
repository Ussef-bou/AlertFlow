"""
generate_dataset.py

Responsabilité :
    Générer un dataset synthétique d'alertes pour la V1 du projet.

IMPORTANT :
    Ce dataset est utilisé uniquement pour le prototypage ML.
    Les labels "severity" sont générés par des règles contrôlées
    et du bruit.

    Le modèle Random Forest apprend donc une approximation de cette
    fonction de génération. Dans une future version, les données
    historiques réelles remplaceront progressivement ce dataset
    synthétique.

Pipeline :

    generate_raw_features()
            ↓
    apply_metric_rules()
            ↓
    compute_business_features()
            ↓
    assign_severity()
            ↓
    dataset d'entraînement
"""

import argparse
import random
from pathlib import Path

import pandas as pd


# ============================================================
# CONFIGURATION
# ============================================================

RANDOM_SEED = 42

DEPARTMENTS = [
    "IT",
    "Finance",
    "Agriculture",
    "Maritime",
    "Sante",
    "Securite"
]

SEVERITIES = [
    "INFO",
    "MINOR",
    "MAJOR",
    "CRITICAL"
]

random.seed(RANDOM_SEED)


# ============================================================
# SEUILS DES FEATURES
# ============================================================

BUSINESS_MAJOR = 0.6
BUSINESS_CRITICAL = 0.8

KEYWORD_MAJOR = 0.6
KEYWORD_CRITICAL = 0.8

FREQ_MAJOR = 4
FREQ_CRITICAL = 8

CORRELATION_MAJOR = 3
CORRELATION_CRITICAL = 5


# ============================================================
# POINTS DE BASE DE metricsSeverity
# ============================================================

METRICS_SEVERITY_POINTS = {
    "INFO": 0,
    "MINOR": 1,
    "MAJOR": 2,
    "CRITICAL": 3
}


# ============================================================
# MÉTRIQUES PAR DÉPARTEMENT
# ============================================================

DEPARTMENT_METRICS = {

    "IT": {
        "metric_name": "cpu_usage",
        "range": (0, 100),
        "direction": "high",
        "thresholds": {
            "MINOR": 60,
            "MAJOR": 80,
            "CRITICAL": 95
        }
    },

    "Finance": {
        "metric_name": "fraud_score",
        "range": (0, 100),
        "direction": "high",
        "thresholds": {
            "MINOR": 40,
            "MAJOR": 70,
            "CRITICAL": 90
        }
    },

    "Agriculture": {
        "metric_name": "soil_humidity",
        "range": (0, 60),
        "direction": "low",
        "thresholds": {
            "MINOR": 30,
            "MAJOR": 20,
            "CRITICAL": 15
        }
    },

    "Maritime": {
        "metric_name": "wave_height_m",
        "range": (0, 12),
        "direction": "high",
        "thresholds": {
            "MINOR": 3,
            "MAJOR": 5,
            "CRITICAL": 8
        }
    },

    "Sante": {
        "metric_name": "oxygen_saturation",
        "range": (70, 100),
        "direction": "low",
        "thresholds": {
            "MINOR": 95,
            "MAJOR": 90,
            "CRITICAL": 85
        }
    },

    "Securite": {
        "metric_name": "intrusion_score",
        "range": (0, 100),
        "direction": "high",
        "thresholds": {
            "MINOR": 40,
            "MAJOR": 65,
            "CRITICAL": 85
        }
    }
}


# ============================================================
# RISQUE PAR DÉPARTEMENT
# ============================================================

DEPARTMENT_RISK = {
    "IT": 0.70,
    "Finance": 0.90,
    "Agriculture": 0.60,
    "Maritime": 0.85,
    "Sante": 0.80,
    "Securite": 0.90
}


# ============================================================
# ÉTAPE 1 : MÉTRIQUES BRUTES
# ============================================================

def generate_raw_features(n: int) -> pd.DataFrame:
    """
    Simule les métriques provenant des sources d'alertes.
    """

    rows = []

    for _ in range(n):

        department = random.choice(DEPARTMENTS)
        spec = DEPARTMENT_METRICS[department]

        low, high = spec["range"]

        rows.append({
            "department": department,
            "metric_name": spec["metric_name"],
            "metric_value": round(
                random.uniform(low, high),
                1
            )
        })

    return pd.DataFrame(rows)


# ============================================================
# ÉTAPE 2 : METRIC RULES SIMULATOR
# ============================================================

def apply_metric_rules(df: pd.DataFrame) -> pd.DataFrame:
    """
    Transforme la métrique spécifique au département
    en metricsSeverity.

    Cette étape simule le Metric Rules Engine.
    """

    def classify_metric(row) -> str:

        spec = DEPARTMENT_METRICS[row["department"]]

        value = row["metric_value"]
        thresholds = spec["thresholds"]

        if spec["direction"] == "high":

            if value >= thresholds["CRITICAL"]:
                return "CRITICAL"

            if value >= thresholds["MAJOR"]:
                return "MAJOR"

            if value >= thresholds["MINOR"]:
                return "MINOR"

            return "INFO"

        # direction == "low"

        if value <= thresholds["CRITICAL"]:
            return "CRITICAL"

        if value <= thresholds["MAJOR"]:
            return "MAJOR"

        if value <= thresholds["MINOR"]:
            return "MINOR"

        return "INFO"

    result = df.copy()

    result["metricsSeverity"] = result.apply(
        classify_metric,
        axis=1
    )

    return result


# ============================================================
# ÉTAPE 3 : FEATURES GÉNÉRIQUES
# ============================================================

def compute_business_features(df: pd.DataFrame) -> pd.DataFrame:
    """
    Génère les features génériques utilisées par le modèle.

    Les dépendances sont volontairement conservées pour produire
    un dataset synthétique plus réaliste.
    """

    result = df.copy()

    # --------------------------------------------------------
    # businessCriticality
    # --------------------------------------------------------

    result["businessCriticality"] = result["department"].apply(
        lambda department: round(
            DEPARTMENT_RISK[department]
            + random.uniform(-0.1, 0.1),
            2
        )
    )

    result["businessCriticality"] = (
        result["businessCriticality"]
        .clip(0, 1)
    )

    # --------------------------------------------------------
    # correlationCount
    # --------------------------------------------------------

    result["correlationCount"] = [
        (
            random.randint(0, 6)
            if random.random() < 0.7
            else random.randint(3, 8)
        )
        for _ in range(len(result))
    ]

    # --------------------------------------------------------
    # keywordScore
    # --------------------------------------------------------

    def generate_keyword_score(row):

        severity = row["metricsSeverity"]

        if severity == "CRITICAL":
            return round(random.uniform(0.7, 1.0), 2)

        if severity == "MAJOR":
            return round(random.uniform(0.5, 0.85), 2)

        if severity == "MINOR":
            return round(random.uniform(0.3, 0.65), 2)

        return round(random.uniform(0.0, 0.4), 2)

    result["keywordScore"] = result.apply(
        generate_keyword_score,
        axis=1
    )

    # --------------------------------------------------------
    # historicalFrequency
    # --------------------------------------------------------

    def generate_historical_frequency(row):

        severity = row["metricsSeverity"]

        if severity == "CRITICAL":
            base = random.randint(4, 12)

        elif severity == "MAJOR":
            base = random.randint(2, 8)

        elif severity == "MINOR":
            base = random.randint(1, 4)

        else:
            base = random.randint(0, 2)

        # La corrélation influence l'historique,
        # mais ne définit pas directement la sévérité.

        if row["correlationCount"] >= CORRELATION_CRITICAL:

            base += random.randint(2, 4)

        elif row["correlationCount"] >= CORRELATION_MAJOR:

            base += random.randint(1, 3)

        return min(base, 20)

    result["historicalFrequency"] = result.apply(
        generate_historical_frequency,
        axis=1
    )

    # --------------------------------------------------------
    # duplicateCount
    # --------------------------------------------------------
    # Feature volontairement indépendante.
    # Elle ne participe PAS directement au label.

    result["duplicateCount"] = [
        random.randint(0, 5)
        for _ in range(len(result))
    ]

    # --------------------------------------------------------
    # sourceReliability
    # --------------------------------------------------------
    # Feature indépendante du score de base.
    # Elle intervient ensuite uniquement dans le niveau de bruit.

    result["sourceReliability"] = [
        round(random.uniform(0.6, 1.0), 2)
        for _ in range(len(result))
    ]

    return result


# ============================================================
# ÉTAPE 4 : LABEL SYNTHÉTIQUE
# ============================================================

def assign_severity(df: pd.DataFrame) -> pd.DataFrame:
    """
    Génère le label synthétique "severity".

    IMPORTANT :
        Cette fonction appartient au générateur de dataset.
        Elle ne sera PAS utilisée en production.

    Le label est produit par :
        - un système de points ;
        - une règle d'escalade spéciale ;
        - un bruit contrôlé dépendant de sourceReliability.
    """

    result = df.copy()

    # --------------------------------------------------------
    # Calcul du score de base
    # --------------------------------------------------------

    def calculate_points(row) -> int:

        points = METRICS_SEVERITY_POINTS[
            row["metricsSeverity"]
        ]

        # businessCriticality
        if row["businessCriticality"] > BUSINESS_CRITICAL:
            points += 2

        elif row["businessCriticality"] > BUSINESS_MAJOR:
            points += 1

        # keywordScore
        if row["keywordScore"] > KEYWORD_CRITICAL:
            points += 2

        elif row["keywordScore"] > KEYWORD_MAJOR:
            points += 1

        # historicalFrequency
        if row["historicalFrequency"] >= FREQ_CRITICAL:
            points += 2

        elif row["historicalFrequency"] >= FREQ_MAJOR:
            points += 1

        # correlationCount
        if row["correlationCount"] >= CORRELATION_CRITICAL:
            points += 2

        elif row["correlationCount"] >= CORRELATION_MAJOR:
            points += 1

        return points

    result["_base_points"] = result.apply(
        calculate_points,
        axis=1
    )

    # --------------------------------------------------------
    # Bruit contrôlé
    # --------------------------------------------------------

    def apply_noise(row) -> int:
        """
        sourceReliability influence uniquement la probabilité
        de bruit.

        reliability = 1.0 → 5% de bruit
        reliability = 0.6 → 13% de bruit

        Cela évite de transformer directement reliability
        en pénalité de sévérité.
        """

        unreliability = 1.0 - row["sourceReliability"]

        noise_probability = (
            0.05
            + 0.20 * unreliability
        )

        points = row["_base_points"]

        if random.random() < noise_probability:

            points += random.choice([-1, 1])

            points = max(points, 0)

        return points

    result["_points"] = result.apply(
        apply_noise,
        axis=1
    )

    # --------------------------------------------------------
    # Conversion points → severity
    # --------------------------------------------------------

    def convert_to_severity(row) -> str:

        # Règle spéciale du générateur synthétique.
        #
        # Elle sert uniquement à créer les labels V1.
        # Elle ne sera PAS réappliquée après la prédiction ML.

        if (
            row["metricsSeverity"] == "CRITICAL"
            and row["businessCriticality"] > BUSINESS_CRITICAL
        ):
            return "CRITICAL"

        points = row["_points"]

        if points <= 1:
            return "INFO"

        if points <= 3:
            return "MINOR"

        if points <= 5:
            return "MAJOR"

        return "CRITICAL"

    result["severity"] = result.apply(
        convert_to_severity,
        axis=1
    )

    return result.drop(
        columns=["_base_points", "_points"]
    )


# ============================================================
# PIPELINE COMPLET
# ============================================================

def generate(n: int) -> pd.DataFrame:

    df = generate_raw_features(n)

    df = apply_metric_rules(df)

    df = compute_business_features(df)

    df = assign_severity(df)

    return df


# ============================================================
# DATASET D'ENTRAÎNEMENT
# ============================================================

def generate_training_dataset(
    df: pd.DataFrame
) -> pd.DataFrame:

    training_features = [
        "department",
        "metricsSeverity",
        "businessCriticality",
        "keywordScore",
        "historicalFrequency",
        "correlationCount",
        "duplicateCount",
        "sourceReliability",
        "severity"
    ]

    return df[training_features].copy()


# ============================================================
# MAIN
# ============================================================

def main():

    parser = argparse.ArgumentParser(
        description="Generate synthetic AlertFlow dataset"
    )

    parser.add_argument(
        "--n",
        type=int,
        default=20000
    )

    parser.add_argument(
        "--out",
        type=str,
        default="training/dataset/alerts.csv"
    )

    args = parser.parse_args()

    # Génération
    df = generate(args.n)

    # Dossier de sortie
    output_path = Path(args.out)
    output_path.parent.mkdir(
        parents=True,
        exist_ok=True
    )

    # Dataset complet
    full_path = (
        output_path.parent
        / "alerts_full.csv"
    )

    df.to_csv(
        full_path,
        index=False
    )

    print(
        f"✅ Dataset complet : "
        f"{full_path} ({len(df)} lignes)"
    )

    # Dataset d'entraînement
    training_df = generate_training_dataset(df)

    training_df.to_csv(
        output_path,
        index=False
    )

    print(
        f"✅ Dataset entraînement : "
        f"{output_path} ({len(training_df)} lignes)"
    )

    # --------------------------------------------------------
    # Statistiques
    # --------------------------------------------------------

    print("\n📊 Distribution des sévérités :")

    print(
        df["severity"]
        .value_counts(normalize=True)
        .sort_index()
        .round(3)
    )

    print("\n📊 Répartition par département :")

    print(
        pd.crosstab(
            df["department"],
            df["severity"],
            normalize="index"
        )
        .round(2)
    )

    print("\n📊 Features d'entraînement :")

    print(
        training_df.columns.tolist()
    )


if __name__ == "__main__":
    main()