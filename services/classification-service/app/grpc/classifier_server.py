from concurrent import futures
import grpc

from app.grpc.classifier_servicer import (
    ClassifierServicer
)

from app.proto import (
    classifier_pb2_grpc
)


def serve():

    server = grpc.server(

        futures.ThreadPoolExecutor(
            max_workers=10
        )
    )

    classifier_pb2_grpc.add_ClassifierServiceServicer_to_server(
        ClassifierServicer(),
        server
    )

    server.add_insecure_port(
        "[::]:50051"
    )

    server.start()

    print(
        "ML gRPC Server running on port 50051"
    )

    server.wait_for_termination()


if __name__ == "__main__":

    serve()