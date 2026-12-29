# Classification Service — AlertFlow V2

## 1. Entraîner le modèle (à faire une fois, avant de lancer le service)

```bash
pip install -r requirements.txt

python training/generate_dataset.py --n 20000
python training/train.py
python training/evaluate.py
python training/export_model.py --version rf_v1
```

Ça produit `models/severity_model.pkl` et `models/metadata.json`.

## 2. Lancer les tests

```bash
python -m pytest tests/ -v
```

## 3. Lancer le service en local (sans Docker)

```bash
python -m uvicorn app.main:app --reload
```

- `GET  /health`  → statut + version du modèle chargé
- `POST /predict` → classification synchrone d'une alerte (debug/rejeu manuel)

Le consumer Kafka démarre en tâche de fond ; s'il n'y a pas de broker
disponible sur `localhost:9092`, il retente automatiquement (le endpoint
`/predict` reste utilisable pendant ce temps).

## 4. Lancer avec Docker

```bash
docker build -t classification-service .
docker run -p 8000:8000 --env CLASSIFICATION_KAFKA_BOOTSTRAP_SERVERS=kafka:9092 classification-service
```

À brancher dans votre `docker-compose.yml` global aux côtés de Kafka,
de l'Enrichment Service et du Decision Service.

## 5. Points à adapter avant l'intégration réelle (S5, jour 7-8)

- `app/dto/alert_mapper.py` : remplacer le passthrough JSON par le
  décodage du schéma Protobuf canonique défini en S1.
- `app/config/settings.py` : vérifier les noms exacts des topics Kafka
  utilisés par l'Enrichment Service (`processed-alerts`) et le Decision
  Service (`classified-alerts`).
- `app/features/validators.py` : `VALID_DEPARTMENTS` doit correspondre
  exactement à la liste des départements gérés par le simulateur (S2).
- Seuil de fallback (`confidence_threshold` = 0.55 par défaut) : à
  recalibrer une fois le vrai dataset (ou un dataset plus réaliste)
  disponible.
