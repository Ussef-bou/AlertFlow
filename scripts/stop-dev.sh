#!/bin/bash
echo "Arrêt de l'infrastructure locale..."
docker compose down
echo "Fait. Utiliser 'docker compose down -v' pour aussi supprimer les données."
