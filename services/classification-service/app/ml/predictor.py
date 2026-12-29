"""
Predictor

Responsabilité :
    Effectuer la prédiction avec le Random Forest.

Produit :
    - severity
    - confidence
    - model_version
    - top_features
"""

import pandas as pd

from app.ml.model_loader import ModelLoader
from app.schemas.classification import (
    ClassificationResult,
    FeatureContribution
)


class Predictor:
    """
    Effectue la prédiction avec le Random Forest.
    """

    TOP_FEATURES_COUNT = 3

    def __init__(
        self,
        model_loader: ModelLoader
    ):

        self.model = (
            model_loader.get_model()
        )

        self.label_encoder = (
            model_loader.get_label_encoder()
        )

        self.metadata = (
            model_loader.get_metadata()
        )

    # ========================================================
    # TOP FEATURES
    # ========================================================

    def _get_top_features(
        self,
        encoded_features: pd.DataFrame
    ):

        # ----------------------------------------------------
        # Importances du Random Forest
        # ----------------------------------------------------

        importances = (
            self.model.feature_importances_
        )

        # ----------------------------------------------------
        # Noms des features
        # ----------------------------------------------------

        feature_names = (
            encoded_features.columns
        )

        # ----------------------------------------------------
        # Associer nom + importance
        # ----------------------------------------------------

        feature_importance = list(
            zip(
                feature_names,
                importances
            )
        )

        # ----------------------------------------------------
        # Trier par importance décroissante
        # ----------------------------------------------------

        feature_importance.sort(
            key=lambda item: item[1],
            reverse=True
        )

        # ----------------------------------------------------
        # Garder les N meilleures
        # ----------------------------------------------------

        top_features = []

        for feature_name, importance in (
            feature_importance[
                :self.TOP_FEATURES_COUNT
            ]
        ):

            top_features.append(
                FeatureContribution(
                    feature_name=feature_name,
                    importance=round(
                        float(importance),
                        4
                    )
                )
            )

        return top_features

    # ========================================================
    # PREDICTION
    # ========================================================

    def predict(
        self,
        encoded_features: pd.DataFrame
    ) -> ClassificationResult:

        # ====================================================
        # 1. Validation
        # ====================================================

        if encoded_features is None:
            raise ValueError(
                "Les features encodées sont nulles."
            )

        if encoded_features.empty:
            raise ValueError(
                "Les features encodées sont vides."
            )

        # ====================================================
        # 2. Vérification du nombre de features
        # ====================================================

        expected_features = (
            len(self.model.feature_names_in_)
            if hasattr(
                self.model,
                "feature_names_in_"
            )
            else None
        )

        if (
            expected_features is not None
            and encoded_features.shape[1]
            != expected_features
        ):

            raise ValueError(
                "Nombre de features incorrect : "
                f"attendu={expected_features}, "
                f"reçu={encoded_features.shape[1]}"
            )

        # ====================================================
        # 3. Prédiction
        # ====================================================

        predicted_class = (
            self.model.predict(
                encoded_features
            )[0]
        )

        # ====================================================
        # 4. Conversion classe → severity
        # ====================================================

        severity = (
            self.label_encoder.inverse_transform(
                [predicted_class]
            )[0]
        )

        # ====================================================
        # 5. Probabilités
        # ====================================================

        probabilities = (
            self.model.predict_proba(
                encoded_features
            )[0]
        )

        # ====================================================
        # 6. Confidence
        # ====================================================

        confidence = float(
            max(probabilities)
        )

        # ====================================================
        # 7. Top features
        # ====================================================

        top_features = (
            self._get_top_features(
                encoded_features
            )
        )

        # ====================================================
        # 8. Résultat
        # ====================================================

        return ClassificationResult(

            severity=severity,

            confidence=round(
                confidence,
                4
            ),

            model_version=self.metadata.get(
                "version",
                "unknown"
            ),

            used_fallback=False,

            top_features=top_features
        )