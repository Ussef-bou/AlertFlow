"""
export_model.py

Responsabilité :
    Préparer les artefacts nécessaires au microservice IA.

Exports :
    - Random Forest
    - OneHotEncoder
    - LabelEncoder
    - metadata.json

Le StandardScaler n'est pas nécessaire :
Random Forest travaille directement avec les features numériques.
"""

import json
import shutil
from datetime import datetime, timezone
from pathlib import Path

import joblib


# ============================================================
# CHEMINS
# ============================================================

BASE_DIR = Path(__file__).resolve().parent.parent

TRAINING_MODEL_DIR = (
    BASE_DIR
    / "model"
)

APP_MODEL_DIR = (
    BASE_DIR
    / "app"
    / "model"
)


# ============================================================
# CONFIGURATION
# ============================================================

MODEL_VERSION = "1.0.0"


# ============================================================
# EXPORT
# ============================================================

def export():

    print(
        "Export des artefacts du modèle..."
    )

    APP_MODEL_DIR.mkdir(
        parents=True,
        exist_ok=True
    )

    # --------------------------------------------------------
    # 1. Vérification des fichiers
    # --------------------------------------------------------

    model_path = (
        TRAINING_MODEL_DIR
        / "random_forest.pkl"
    )

    encoder_path = (
        TRAINING_MODEL_DIR
        / "onehot_encoder.joblib"
    )

    label_encoder_path = (
        TRAINING_MODEL_DIR
        / "label_encoder.joblib"
    )

    required_files = [
        model_path,
        encoder_path,
        label_encoder_path
    ]

    for file_path in required_files:

        if not file_path.exists():

            raise FileNotFoundError(
                f"Artefact introuvable : "
                f"{file_path}"
            )

    # --------------------------------------------------------
    # 2. Charger les artefacts
    # --------------------------------------------------------

    model = joblib.load(
        model_path
    )

    encoder = joblib.load(
        encoder_path
    )

    label_encoder = joblib.load(
        label_encoder_path
    )

    # --------------------------------------------------------
    # 3. Copier les fichiers
    # --------------------------------------------------------

    destination_model = (
        APP_MODEL_DIR
        / "random_forest.pkl"
    )

    destination_encoder = (
        APP_MODEL_DIR
        / "onehot_encoder.joblib"
    )

    destination_label_encoder = (
        APP_MODEL_DIR
        / "label_encoder.joblib"
    )

    shutil.copy2(
        model_path,
        destination_model
    )

    shutil.copy2(
        encoder_path,
        destination_encoder
    )

    shutil.copy2(
        label_encoder_path,
        destination_label_encoder
    )

    print(
        f"   {model_path.name} → app/model/"
    )

    print(
        f"   {encoder_path.name} → app/model/"
    )

    print(
        f"   {label_encoder_path.name} → app/model/"
    )

    # --------------------------------------------------------
    # 4. Construire feature_order
    # --------------------------------------------------------

    categorical_columns = [
        "department",
        "metricsSeverity"
    ]

    numeric_columns = [
        "businessCriticality",
        "keywordScore",
        "historicalFrequency",
        "correlationCount",
        "duplicateCount",
        "sourceReliability"
    ]

    encoded_features = (
        list(
            encoder.get_feature_names_out(
                categorical_columns
            )
        )
    )

    feature_order = (
        encoded_features
        + numeric_columns
    )

    # --------------------------------------------------------
    # 5. Metadata
    # --------------------------------------------------------

    metadata = {

        "model": "RandomForestClassifier",

        "version": MODEL_VERSION,

        "exported_at": datetime.now(
            timezone.utc
        ).isoformat(),

        "training_type": "synthetic_v1",

        "algorithm_parameters": {
            "n_estimators": model.n_estimators,
            "max_depth": model.max_depth,
            "min_samples_split": model.min_samples_split,
            "class_weight": model.class_weight
        },

        "input_features": [
            "department",
            "metricsSeverity",
            "businessCriticality",
            "keywordScore",
            "historicalFrequency",
            "correlationCount",
            "duplicateCount",
            "sourceReliability"
        ],

        "categorical_features": [
            "department",
            "metricsSeverity"
        ],

        "numeric_features": [
            "businessCriticality",
            "keywordScore",
            "historicalFrequency",
            "correlationCount",
            "duplicateCount",
            "sourceReliability"
        ],

        "encoded_feature_order": feature_order,

        "classes": list(
            label_encoder.classes_
        ),

        "preprocessing": {
            "categorical_encoder": "OneHotEncoder",
            "handle_unknown": "ignore",
            "numeric_scaling": False
        }
    }

    # --------------------------------------------------------
    # 6. Sauvegarder metadata
    # --------------------------------------------------------

    metadata_path = (
        APP_MODEL_DIR
        / "metadata.json"
    )

    with open(
        metadata_path,
        "w",
        encoding="utf-8"
    ) as file:

        json.dump(
            metadata,
            file,
            indent=2,
            ensure_ascii=False
        )

    print(
        f"   metadata.json → app/model/"
    )

    print(
        "\nExport terminé."
    )

    print(
        f"Destination : {APP_MODEL_DIR}"
    )


# ============================================================
# MAIN
# ============================================================

if __name__ == "__main__":
    export()