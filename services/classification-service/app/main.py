"""
Point d'entrée du Classification Service.

Démarre :
  1. Le serveur gRPC (app/grpc/classifier_server.py) dans un thread daemon —
     c'est le chemin de production réel, appelé par classification-service-java.
  2. L'API REST FastAPI (health check + /predict synchrone pour debug).
"""
import contextlib
import threading

from fastapi import FastAPI

from app.api.rest_api import router as rest_router
from app.config.settings import settings
from app.grpc.classifier_server import serve as serve_grpc


@contextlib.asynccontextmanager
async def lifespan(app: FastAPI):
    # Le chargement du modèle se fait déjà au niveau module dans rest_api.py
    # (classification_service = ClassificationService()) — fail-fast si les
    # artefacts sont absents, avant même que l'API accepte des requêtes.

    grpc_thread = threading.Thread(target=serve_grpc, daemon=True)
    grpc_thread.start()

    yield
    # Le thread gRPC est daemon : il s'arrête avec le process, pas besoin
    # de shutdown explicite ici pour un MVP.


app = FastAPI(title=settings.service_name, lifespan=lifespan)
app.include_router(rest_router)


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host=settings.api_host, port=settings.api_port)