"""
ModelLoader

Responsabilité :
    Charger les artefacts du modèle ML.

Artefacts :
    - random_forest.pkl
    - onehot_encoder.joblib
    - label_encoder.joblib
    - metadata.json
"""

import json
from pathlib import Path

import joblib


class ModelLoader:

    def __init__(self, model_dir: Path):

        self.model_dir = model_dir

        # ====================================================
        # Chemins
        # ====================================================

        self.model_path = (
            model_dir
            / "random_forest.pkl"
        )

        self.label_encoder_path = (
            model_dir
            / "label_encoder.joblib"
        )

        self.metadata_path = (
            model_dir
            / "metadata.json"
        )

        # ====================================================
        # Vérification
        # ====================================================

        required_files = [
            self.model_path,
            self.label_encoder_path,
            self.metadata_path
        ]

        for path in required_files:

            if not path.exists():

                raise FileNotFoundError(
                    f"Artefact ML introuvable : {path}"
                )

        # ====================================================
        # Chargement
        # ====================================================

        self.model = joblib.load(
            self.model_path
        )

        self.label_encoder = joblib.load(
            self.label_encoder_path
        )

        with open(
            self.metadata_path,
            "r",
            encoding="utf-8"
        ) as file:

            self.metadata = json.load(file)

        print(
            f"Modèle chargé : "
            f"{self.metadata.get('model', 'Unknown')}"
        )

        print(
            f"   Version : "
            f"{self.metadata.get('version', 'Unknown')}"
        )

    # ========================================================
    # Getters
    # ========================================================

    def get_model(self):
        return self.model

    def get_label_encoder(self):
        return self.label_encoder

    def get_metadata(self):
        return self.metadata

    def get_version(self) -> str:

        return self.metadata.get(
            "version",
            "unknown"
        )