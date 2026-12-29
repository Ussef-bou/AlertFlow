import logging

from app.ml.classification_service import ClassificationService

from app.proto import classifier_pb2
from app.proto import classifier_pb2_grpc
from app.proto import alert_pb2

logger = logging.getLogger(__name__)


class ClassifierServicer(
    classifier_pb2_grpc.ClassifierServiceServicer
):

    def __init__(self):

        self.service = (
            ClassificationService()
        )

        logger.info(
            "ClassifierServicer prêt"
        )

    def Classify(
        self,
        request,
        context
    ):

        try:

            alert = {

                "department":
                    request.department,

                "metricsSeverity":
                    request.metrics_severity,

                "businessCriticality":
                    request.business_criticality,

                "keywordScore":
                    request.keyword_score,

                "historicalFrequency":
                    request.historical_frequency_24h,

                "correlationCount":
                    request.correlation_count,

                "duplicateCount":
                    request.duplicate_count,

                "sourceReliability":
                    request.source_reliability_score
            }

            result = (
                self.service.classify(
                    alert
                )
            )

            response = (
                classifier_pb2.ClassifyResponse(
                    severity=getattr(
                        alert_pb2,
                        result.severity
                    ),

                    confidence=result.confidence,

                    model_version=result.model_version,

                    used_fallback=result.used_fallback
                )
            )

            # -----------------------------
            # top_features
            # -----------------------------

            for feature in result.top_features:

                response.top_features.append(

                    alert_pb2.FeatureContribution(
                        feature_name=
                            feature.feature_name,

                        importance=
                            feature.importance
                    )
                )

            return response

        except Exception as e:

            logger.exception(e)

            context.set_code(
                grpc.StatusCode.INTERNAL
            )

            context.set_details(
                str(e)
            )

            return (
                classifier_pb2.ClassifyResponse()
            )