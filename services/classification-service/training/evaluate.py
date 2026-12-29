"""
evaluate_model.py

Responsabilité :
    Évaluer le modèle Random Forest déjà entraîné.

Ce fichier :
    - ne réentraîne pas le modèle ;
    - utilise le jeu de test ;
    - calcule les métriques ;
    - génère la matrice de confusion ;
    - analyse l'importance des features.
"""

from pathlib import Path

import joblib
import pandas as pd
import matplotlib.pyplot as plt

from sklearn.metrics import (
    accuracy_score,
    classification_report,
    confusion_matrix,
    ConfusionMatrixDisplay
)

from preprocess import load_test_data


# ============================================================
# CHEMINS
# ============================================================

BASE_DIR = Path(__file__).resolve().parent.parent

MODEL_DIR = (
    BASE_DIR
    / "model"
)

RESULTS_DIR = (
    BASE_DIR
    / "training"
    / "results"
)


# ============================================================
# EVALUATION
# ============================================================

def evaluate():

    print(
        "Évaluation du modèle..."
    )

    RESULTS_DIR.mkdir(
        parents=True,
        exist_ok=True
    )

    # --------------------------------------------------------
    # 1. Charger le jeu de test
    # --------------------------------------------------------

    (
        X_test,
        y_test,
        label_encoder
    ) = load_test_data()

    # --------------------------------------------------------
    # 2. Charger le modèle
    # --------------------------------------------------------

    model_path = (
        MODEL_DIR
        / "random_forest.pkl"
    )

    if not model_path.exists():
        raise FileNotFoundError(
            f"Modèle introuvable : {model_path}"
        )

    model = joblib.load(
        model_path
    )

    print(
        " Modèle chargé."
    )

    # --------------------------------------------------------
    # 3. Prédiction
    # --------------------------------------------------------

    y_pred = model.predict(
        X_test
    )

    # --------------------------------------------------------
    # 4. Accuracy
    # --------------------------------------------------------

    accuracy = accuracy_score(
        y_test,
        y_pred
    )

    print(
        f"\n Accuracy : "
        f"{accuracy:.3f}"
    )

    # --------------------------------------------------------
    # 5. Classification Report
    # --------------------------------------------------------

    report = classification_report(
        y_test,
        y_pred,
        target_names=label_encoder.classes_,
        output_dict=True,
        zero_division=0
    )

    print(
        "\nClassification Report :"
    )

    print(
        classification_report(
            y_test,
            y_pred,
            target_names=label_encoder.classes_,
            zero_division=0
        )
    )

    # Sauvegarder les métriques
    report_df = pd.DataFrame(
        report
    ).transpose()

    report_path = (
        RESULTS_DIR
        / "classification_report.csv"
    )

    report_df.to_csv(
        report_path
    )

    # --------------------------------------------------------
    # 6. Matrice de confusion
    # --------------------------------------------------------

    cm = confusion_matrix(
        y_test,
        y_pred
    )

    fig, ax = plt.subplots(
        figsize=(8, 6)
    )

    display = ConfusionMatrixDisplay(
        confusion_matrix=cm,
        display_labels=label_encoder.classes_
    )

    display.plot(
        ax=ax,
        values_format="d"
    )

    ax.set_title(
        "Random Forest - Confusion Matrix"
    )

    fig.tight_layout()

    confusion_path = (
        RESULTS_DIR
        / "confusion_matrix.png"
    )

    fig.savefig(
        confusion_path,
        dpi=150
    )

    plt.close(fig)

    print(
        f"Matrice sauvegardée : "
        f"{confusion_path}"
    )

    # --------------------------------------------------------
    # 7. Feature Importance
    # --------------------------------------------------------

    importance_df = pd.DataFrame({
        "feature": X_test.columns,
        "importance": model.feature_importances_
    })

    importance_df = (
        importance_df
        .sort_values(
            by="importance",
            ascending=False
        )
        .reset_index(drop=True)
    )

    print(
        "\n Feature Importance :"
    )

    print(
        importance_df.to_string(
            index=False
        )
    )

    importance_path = (
        RESULTS_DIR
        / "feature_importance.csv"
    )

    importance_df.to_csv(
        importance_path,
        index=False
    )

    print(
        f"\n Feature importance sauvegardée : "
        f"{importance_path}"
    )

    # --------------------------------------------------------
    # 8. Vérification des features importantes
    # --------------------------------------------------------

    print(
        "\nVérification des features discutées :"
    )

    for feature in [
        "duplicateCount",
        "sourceReliability"
    ]:

        matches = importance_df[
            importance_df["feature"] == feature
        ]

        if not matches.empty:

            importance = matches.iloc[0][
                "importance"
            ]

            print(
                f"   {feature}: "
                f"{importance:.4f}"
            )

    return {
        "accuracy": accuracy,
        "classification_report": report_df,
        "confusion_matrix": cm,
        "feature_importance": importance_df
    }


# ============================================================
# MAIN
# ============================================================

if __name__ == "__main__":
    evaluate()