"""
FeatureEncoder

Responsabilité :
    Transformer les features métier en vecteur compatible
    avec le Random Forest entraîné.

Preprocessing utilisé :
    - OneHotEncoder pour les variables catégorielles
    - aucune normalisation numérique
"""

from pathlib import Path

import joblib
import pandas as pd

from app.schemas.classification import AlertFeatures


class FeatureEncoder:
    """
    Utilise exactement le même OneHotEncoder
    que celui utilisé pendant l'entraînement.
    """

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

    def __init__(self, model_dir: Path):

        encoder_path = (
            model_dir
            / "onehot_encoder.joblib"
        )

        if not encoder_path.exists():
            raise FileNotFoundError(
                f"OneHotEncoder introuvable : {encoder_path}"
            )

        self.encoder = joblib.load(
            encoder_path
        )

    def encode(
        self,
        features: AlertFeatures
    ) -> pd.DataFrame:

        # ====================================================
        # 1. Variables catégorielles
        # ====================================================

        categorical_df = pd.DataFrame([
            {
                "department": features.department,
                "metricsSeverity": features.metricsSeverity
            }
        ])

        encoded_categorical = (
            self.encoder.transform(
                categorical_df
            )
        )

        encoded_columns = (
            self.encoder.get_feature_names_out(
                self.CATEGORICAL_COLS
            )
        )

        encoded_df = pd.DataFrame(
            encoded_categorical,
            columns=encoded_columns
        )

        # ====================================================
        # 2. Variables numériques
        # ====================================================
        # IMPORTANT :
        # Aucun StandardScaler.
        #
        # Random Forest n'en a pas besoin.
        # Les valeurs sont donc conservées telles quelles.

        numeric_df = pd.DataFrame([
            {
                "businessCriticality":
                    features.businessCriticality,

                "keywordScore":
                    features.keywordScore,

                "historicalFrequency":
                    features.historicalFrequency,

                "correlationCount":
                    features.correlationCount,

                "duplicateCount":
                    features.duplicateCount,

                "sourceReliability":
                    features.sourceReliability
            }
        ])

        # ====================================================
        # 3. Assemblage final
        # ====================================================

        result = pd.concat(
            [
                encoded_df,
                numeric_df
            ],
            axis=1
        )

        return result