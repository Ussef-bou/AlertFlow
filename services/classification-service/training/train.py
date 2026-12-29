"""
train_model.py

Responsabilité :
    Entraîner le Random Forest sur les données préparées.

Il ne réalise PAS lui-même le preprocessing.
"""

from pathlib import Path

import joblib

from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import (
    accuracy_score,
    classification_report
)

from preprocess import load_and_preprocess


# ============================================================
# CHEMINS
# ============================================================

BASE_DIR = Path(__file__).resolve().parent.parent

MODEL_DIR = (
    BASE_DIR
    / "model"
)


# ============================================================
# CONFIGURATION
# ============================================================

RANDOM_SEED = 42


# ============================================================
# TRAINING
# ============================================================

def train():

    print(
        " Entraînement du Random Forest..."
    )

    # --------------------------------------------------------
    # 1. Préparation des données
    # --------------------------------------------------------

    (
        X_train,
        X_test,
        y_train,
        y_test,
        label_encoder
    ) = load_and_preprocess()

    # --------------------------------------------------------
    # 2. Initialisation du modèle
    # --------------------------------------------------------

    model = RandomForestClassifier(
        n_estimators=100,
        max_depth=10,
        min_samples_split=5,
        random_state=RANDOM_SEED,
        n_jobs=-1,
        class_weight="balanced"
    )

    # --------------------------------------------------------
    # 3. Entraînement
    # --------------------------------------------------------

    model.fit(
        X_train,
        y_train
    )

    print(
        " Modèle entraîné."
    )

    # --------------------------------------------------------
    # 4. Évaluation rapide
    # --------------------------------------------------------

    y_pred = model.predict(
        X_test
    )

    accuracy = accuracy_score(
        y_test,
        y_pred
    )

    print(
        f"\n Accuracy test : "
        f"{accuracy:.3f}"
    )

    print(
        "\n Classification report :"
    )

    print(
        classification_report(
            y_test,
            y_pred,
            target_names=label_encoder.classes_,
            zero_division=0
        )
    )

    # --------------------------------------------------------
    # 5. Sauvegarde
    # --------------------------------------------------------

    MODEL_DIR.mkdir(
        parents=True,
        exist_ok=True
    )

    model_path = (
        MODEL_DIR
        / "random_forest.pkl"
    )

    joblib.dump(
        model,
        model_path
    )

    print(
        f"\n Modèle sauvegardé : "
        f"{model_path}"
    )

    return model


# ============================================================
# MAIN
# ============================================================

if __name__ == "__main__":
    train()