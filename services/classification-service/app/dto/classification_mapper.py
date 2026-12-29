"""
Mappe un ClassificationResult interne vers le JSON exposé par l'API.
"""
from app.schemas.classification import ClassificationResult


def to_json(result: ClassificationResult) -> dict:
    return {
        "severity": result.severity,
        "confidence": round(result.confidence, 4),
        "modelVersion": result.model_version,
        "usedFallback": result.used_fallback,
        "topFeatures": [
            {
                "featureName": feature.feature_name,
                "importance": feature.importance,
            }
            for feature in (result.top_features or [])
        ],
    }