import grpc

from app.proto import classifier_pb2
from app.proto import classifier_pb2_grpc


def main():

    # --------------------------------------------------
    # 1. Connexion au serveur gRPC
    # --------------------------------------------------

    channel = grpc.insecure_channel(
        "localhost:50051"
    )

    stub = (
        classifier_pb2_grpc.ClassifierServiceStub(
            channel
        )
    )

    print("🔌 Connexion au serveur gRPC...")

    # --------------------------------------------------
    # 2. Construire la requête
    # --------------------------------------------------

    request = classifier_pb2.ClassifyRequest(

        alert_id="test-grpc-001",

        correlation_id="corr-grpc-001",

        department="IT",

        metrics_severity="CRITICAL",

        business_criticality=0.92,

        keyword_score=0.91,

        historical_frequency_24h=10,

        correlation_count=6,

        duplicate_count=1,

        source_reliability_score=0.95
    )

    print("📤 Envoi de la requête...")
    print(request)

    # --------------------------------------------------
    # 3. Appel gRPC
    # --------------------------------------------------

    try:

        response = stub.Classify(
            request,
            timeout=10
        )

    except grpc.RpcError as e:

        print("\n❌ Erreur gRPC")
        print(
            f"Code    : {e.code()}"
        )
        print(
            f"Details : {e.details()}"
        )

        return

    # --------------------------------------------------
    # 4. Afficher la réponse
    # --------------------------------------------------

    print("\n==============================")
    print("       GRPC RESPONSE")
    print("==============================")

    print(
        f"Severity      : "
        f"{response.severity}"
    )

    print(
        f"Confidence    : "
        f"{response.confidence}"
    )

    print(
        f"Model version : "
        f"{response.model_version}"
    )

    print(
        f"Fallback      : "
        f"{response.used_fallback}"
    )

    print(
        f"Top features  : "
        f"{len(response.top_features)}"
    )

    # --------------------------------------------------
    # 5. Afficher les top features
    # --------------------------------------------------

    if response.top_features:

        print("\nTop features:")

        for feature in response.top_features:

            print(
                f"  - {feature.feature_name}"
                f" : {feature.importance}"
            )

    else:

        print(
            "\nℹ️ Aucune top feature retournée "
            "pour le moment."
        )


if __name__ == "__main__":
    main()