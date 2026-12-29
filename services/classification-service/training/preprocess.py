"""
preprocess.py

Responsabilité :
    - charger le dataset ;
    - séparer X et y ;
    - effectuer le train/test split ;
    - entraîner le OneHotEncoder uniquement sur TRAIN ;
    - transformer TRAIN et TEST avec le même encoder ;
    - encoder le label ;
    - sauvegarder les artefacts nécessaires.

IMPORTANT :
    - Aucun entraînement du Random Forest ici.
    - Aucun StandardScaler.
    - Aucun fit sur les données de test.
"""

from pathlib import Path

import joblib
import pandas as pd

from sklearn.model_selection import train_test_split
from sklearn.preprocessing import OneHotEncoder, LabelEncoder


# ============================================================
# CHEMINS
# ============================================================

BASE_DIR = Path(__file__).resolve().parent.parent

DATASET_PATH = (
    BASE_DIR
    / "training"
    / "dataset"
    / "alerts.csv"
)

MODEL_DIR = (
    BASE_DIR
    / "model"
)


# ============================================================
# CONSTANTES
# ============================================================

CATEGORICAL_COLS = [
    "department",
    "metricsSeverity"
]

NUMERIC_COLS = [
    "businessCriticality",
    "keywordScore",
    "historicalFrequency",
    "correlationCount",
    "duplicateCount",
    "sourceReliability"
]

TARGET_COL = "severity"

RANDOM_SEED = 42
TEST_SIZE = 0.20


# ============================================================
# VALIDATION
# ============================================================

def validate_dataset(df: pd.DataFrame) -> None:
    """
    Vérifie que toutes les colonnes nécessaires existent.
    """

    required_columns = (
        CATEGORICAL_COLS
        + NUMERIC_COLS
        + [TARGET_COL]
    )

    missing_columns = [
        column
        for column in required_columns
        if column not in df.columns
    ]

    if missing_columns:
        raise ValueError(
            f"Colonnes manquantes dans le dataset : "
            f"{missing_columns}"
        )


# ============================================================
# CHARGEMENT
# ============================================================

def load_dataset() -> pd.DataFrame:

    print(
        f" Chargement du dataset : "
        f"{DATASET_PATH}"
    )

    if not DATASET_PATH.exists():
        raise FileNotFoundError(
            f"Dataset introuvable : {DATASET_PATH}"
        )

    df = pd.read_csv(DATASET_PATH)

    validate_dataset(df)

    return df


# ============================================================
# PREPROCESSING POUR TRAINING
# ============================================================

def load_and_preprocess():

    df = load_dataset()

    # --------------------------------------------------------
    # 1. Séparer X et y
    # --------------------------------------------------------

    X = df[
        CATEGORICAL_COLS + NUMERIC_COLS
    ].copy()

    y = df[TARGET_COL].copy()

    # --------------------------------------------------------
    # 2. Encoder le label
    # --------------------------------------------------------

    print(" Encodage du label...")

    label_encoder = LabelEncoder()

    y_encoded = label_encoder.fit_transform(y)

    # --------------------------------------------------------
    # 3. Split AVANT le fit des features
    # --------------------------------------------------------

    print(" Split Train/Test...")

    X_train_raw, X_test_raw, y_train, y_test = (
        train_test_split(
            X,
            y_encoded,
            test_size=TEST_SIZE,
            random_state=RANDOM_SEED,
            stratify=y_encoded
        )
    )

    # --------------------------------------------------------
    # 4. OneHotEncoder
    # --------------------------------------------------------
    # IMPORTANT :
    # fit uniquement sur TRAIN.

    print(
        " Encodage des variables catégorielles..."
    )

    encoder = OneHotEncoder(
        sparse_output=False,
        handle_unknown="ignore"
    )

    X_train_cat = encoder.fit_transform(
        X_train_raw[CATEGORICAL_COLS]
    )

    X_test_cat = encoder.transform(
        X_test_raw[CATEGORICAL_COLS]
    )

    encoded_columns = (
        encoder.get_feature_names_out(
            CATEGORICAL_COLS
        )
    )

    X_train_cat_df = pd.DataFrame(
        X_train_cat,
        columns=encoded_columns,
        index=X_train_raw.index
    )

    X_test_cat_df = pd.DataFrame(
        X_test_cat,
        columns=encoded_columns,
        index=X_test_raw.index
    )

    # --------------------------------------------------------
    # 5. Features numériques
    # --------------------------------------------------------
    # Pas de StandardScaler :
    # Random Forest n'en a pas besoin.

    X_train_num = X_train_raw[
        NUMERIC_COLS
    ].copy()

    X_test_num = X_test_raw[
        NUMERIC_COLS
    ].copy()

    # --------------------------------------------------------
    # 6. Assembler les features
    # --------------------------------------------------------

    X_train_processed = pd.concat(
        [
            X_train_cat_df,
            X_train_num
        ],
        axis=1
    )

    X_test_processed = pd.concat(
        [
            X_test_cat_df,
            X_test_num
        ],
        axis=1
    )

    # Important : ordre identique
    X_test_processed = X_test_processed[
        X_train_processed.columns
    ]

    # --------------------------------------------------------
    # 7. Sauvegarder les artefacts
    # --------------------------------------------------------

    MODEL_DIR.mkdir(
        parents=True,
        exist_ok=True
    )

    joblib.dump(
        encoder,
        MODEL_DIR / "onehot_encoder.joblib"
    )

    joblib.dump(
        label_encoder,
        MODEL_DIR / "label_encoder.joblib"
    )

    print(
        " Encodeurs sauvegardés dans : "
        f"{MODEL_DIR}"
    )

    # --------------------------------------------------------
    # 8. Résumé
    # --------------------------------------------------------

    print("\n Prétraitement terminé.")

    print(
        f"   - Train : "
        f"{len(X_train_processed)} échantillons"
    )

    print(
        f"   - Test  : "
        f"{len(X_test_processed)} échantillons"
    )

    print(
        f"   - Features : "
        f"{X_train_processed.shape[1]}"
    )

    print(
        f"   - Classes : "
        f"{list(label_encoder.classes_)}"
    )

    print(
        f"   - Feature order : "
        f"{list(X_train_processed.columns)}"
    )

    return (
        X_train_processed,
        X_test_processed,
        y_train,
        y_test,
        label_encoder
    )


# ============================================================
# PREPROCESSING POUR ÉVALUATION
# ============================================================

def load_test_data():

    df = load_dataset()

    X = df[
        CATEGORICAL_COLS + NUMERIC_COLS
    ].copy()

    y = df[TARGET_COL].copy()

    encoder_path = (
        MODEL_DIR
        / "onehot_encoder.joblib"
    )

    label_encoder_path = (
        MODEL_DIR
        / "label_encoder.joblib"
    )

    if not encoder_path.exists():
        raise FileNotFoundError(
            "OneHotEncoder introuvable. "
            "Exécute d'abord preprocess/train."
        )

    if not label_encoder_path.exists():
        raise FileNotFoundError(
            "LabelEncoder introuvable."
        )

    encoder = joblib.load(
        encoder_path
    )

    label_encoder = joblib.load(
        label_encoder_path
    )

    y_encoded = label_encoder.transform(y)

    _, X_test_raw, _, y_test = (
        train_test_split(
            X,
            y_encoded,
            test_size=TEST_SIZE,
            random_state=RANDOM_SEED,
            stratify=y_encoded
        )
    )

    X_test_cat = encoder.transform(
        X_test_raw[CATEGORICAL_COLS]
    )

    encoded_columns = (
        encoder.get_feature_names_out(
            CATEGORICAL_COLS
        )
    )

    X_test_cat_df = pd.DataFrame(
        X_test_cat,
        columns=encoded_columns,
        index=X_test_raw.index
    )

    X_test_num = X_test_raw[
        NUMERIC_COLS
    ].copy()

    X_test_processed = pd.concat(
        [
            X_test_cat_df,
            X_test_num
        ],
        axis=1
    )

    return (
        X_test_processed,
        y_test,
        label_encoder
    )


# ============================================================
# MAIN
# ============================================================

if __name__ == "__main__":

    load_and_preprocess()