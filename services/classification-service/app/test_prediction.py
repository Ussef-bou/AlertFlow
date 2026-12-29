from app.ml.classification_service import (
    ClassificationService
)


def main():

    service = ClassificationService()

    alert = {

        "department": "IT",

        "metricsSeverity": "CRITICAL",

        "businessCriticality": 0.92,

        "keywordScore": 0.91,

        "historicalFrequency": 10,

        "correlationCount": 6,

        "duplicateCount": 1,

        "sourceReliability": 0.95
    }

    result = service.classify(
        alert
    )

    print("\n==============================")
    print("       ML PREDICTION")
    print("==============================")

    print(
        f"Severity   : {result.severity}"
    )

    print(
        f"Confidence : {result.confidence}"
    )

    print(
        f"Model      : {result.model_version}"
    )

    print(
        f"Fallback   : {result.used_fallback}"
    )

    print("\nTop Features:")

    for feature in result.top_features:

        print(
            f"  - {feature.feature_name}"
            f" : {feature.importance}"
        )


if __name__ == "__main__":
    main()