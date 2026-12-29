FROM python:3.12-slim

WORKDIR /srv

# Dépendances système minimales pour scikit-learn / shap (compilation numpy)
RUN apt-get update && apt-get install -y --no-install-recommends \
    build-essential \
    && rm -rf /var/lib/apt/lists/*

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY app/ ./app/
COPY models/ ./models/

ENV CLASSIFICATION_KAFKA_BOOTSTRAP_SERVERS=kafka:9092 \
    CLASSIFICATION_API_HOST=0.0.0.0 \
    CLASSIFICATION_API_PORT=8000

EXPOSE 8000

CMD ["python", "-m", "uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
