"""
FeatureExtractor

Responsabilité :
    Transformer une alerte brute en objet AlertFeatures.

V1 :
    Les features sont déjà calculées et présentes dans l'alerte simulée.

Futur :
    Les features pourront être produites par l'Enrichment Service
    à partir d'alertes réelles.
"""

from app.schemas.classification import AlertFeatures


class FeatureExtractor:
    """
    Extrait les features nécessaires au modèle ML.
    """

    def extract(self, alert: dict) -> AlertFeatures:

        required_fields = [
            "department",
            "metricsSeverity",
            "businessCriticality",
            "keywordScore",
            "historicalFrequency",
            "correlationCount",
            "duplicateCount",
            "sourceReliability",
        ]

        # ----------------------------------------------------
        # Validation
        # ----------------------------------------------------

        missing_fields = [
            field
            for field in required_fields
            if field not in alert
        ]

        if missing_fields:
            raise ValueError(
                f"Features manquantes : {missing_fields}"
            )

        # ----------------------------------------------------
        # Extraction
        # ----------------------------------------------------

        return AlertFeatures(

            department=str(
                alert["department"]
            ),

            metricsSeverity=str(
                alert["metricsSeverity"]
            ),

            businessCriticality=float(
                alert["businessCriticality"]
            ),

            keywordScore=float(
                alert["keywordScore"]
            ),

            historicalFrequency=int(
                alert["historicalFrequency"]
            ),

            correlationCount=int(
                alert["correlationCount"]
            ),

            duplicateCount=int(
                alert["duplicateCount"]
            ),

            sourceReliability=float(
                alert["sourceReliability"]
            )
        )