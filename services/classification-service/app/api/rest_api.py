from fastapi import APIRouter, HTTPException
from pydantic import BaseModel, Field

from app.ml.classification_service import ClassificationService
from app.dto.classification_mapper import to_json

router = APIRouter()

classification_service = ClassificationService()


class AlertIn(BaseModel):

    department: str

    metricsSeverity: str

    businessCriticality: float = Field(
        ge=0,
        le=1
    )

    keywordScore: float = Field(
        ge=0,
        le=1
    )

    historicalFrequency: float = Field(
        ge=0
    )

    correlationCount: float = Field(
        ge=0
    )

    duplicateCount: float = Field(
        ge=0
    )

    sourceReliability: float = Field(
        ge=0,
        le=1
    )


@router.get("/health")
def health():

    return {
        "status": "ok"
    }


@router.post("/predict")
def predict(alert: AlertIn):

    try:

        result = classification_service.classify(
            alert.model_dump()
        )

        return to_json(result)

    except ValueError as e:

        raise HTTPException(
            status_code=422,
            detail=str(e)
        )

    except Exception:

        raise HTTPException(
            status_code=500,
            detail="Erreur interne de classification"
        )