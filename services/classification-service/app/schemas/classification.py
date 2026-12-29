from dataclasses import dataclass
from typing import List


@dataclass
class AlertFeatures:
    """
    Features nécessaires au modèle ML.
    """

    department: str
    metricsSeverity: str

    businessCriticality: float
    keywordScore: float
    historicalFrequency: int
    correlationCount: int
    duplicateCount: int
    sourceReliability: float


@dataclass
class FeatureContribution:
    """
    Contribution d'une feature selon le Random Forest.
    """

    feature_name: str
    importance: float


@dataclass
class ClassificationResult:
    """
    Résultat produit par le modèle ML.
    """

    severity: str
    confidence: float
    model_version: str = "1.0.0"
    used_fallback: bool = False
    top_features: List[FeatureContribution] = None

    def __post_init__(self):
        if self.top_features is None:
            self.top_features = []