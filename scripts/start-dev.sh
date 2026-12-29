#!/bin/bash
set -e
echo "Démarrage de l'infrastructure locale (Kafka, PostgreSQL, Redis)..."
docker compose up -d

echo "Attente que les services soient healthy..."
sleep 5
docker compose ps

echo ""
echo "Kafka UI  : http://localhost:8082"
echo "Adminer   : http://localhost:8081"
echo ""
echo "Pour créer les topics Kafka :"
echo "  docker exec -it alerting-kafka bash < infrastructure/kafka/create-topics.sh"
