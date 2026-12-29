"""
ClassificationService

Responsabilité :
    Orchestrer le pipeline complet d'inférence ML.

Pipeline :

    Alert
      ↓
    FeatureExtractor
      ↓
    FeatureEncoder
      ↓
    Random Forest
      ↓
    ClassificationResult
"""

from pathlib import Path

from app.ml.feature_extractor import FeatureExtractor
from app.ml.feature_encoder import FeatureEncoder
from app.ml.model_loader import ModelLoader
from app.ml.predictor import Predictor


class ClassificationService:
    """
    Orchestre tout le pipeline de classification ML.
    """

    def __init__(self):

        # ====================================================
        # Localisation des artefacts
        # ====================================================

        base_dir = Path(__file__).resolve().parent.parent
        model_dir = base_dir / "model"

        # ====================================================
        # Composants
        # ====================================================

        self.feature_extractor = (
            FeatureExtractor()
        )

        self.feature_encoder = (
            FeatureEncoder(
                model_dir
            )
        )

        self.model_loader = (
            ModelLoader(
                model_dir
            )
        )

        self.predictor = (
            Predictor(
                self.model_loader
            )
        )

        print(
            "✅ ClassificationService initialisé."
        )

    def classify(
        self,
        alert: dict
    ):

        # ====================================================
        # 1. Extraction
        # ====================================================

        features = (
            self.feature_extractor.extract(
                alert
            )
        )

        # ====================================================
        # 2. Encodage
        # ====================================================

        encoded_features = (
            self.feature_encoder.encode(
                features
            )
        )

        # ====================================================
        # 3. Prédiction
        # ====================================================

        result = (
            self.predictor.predict(
                encoded_features
            )
        )

        return result