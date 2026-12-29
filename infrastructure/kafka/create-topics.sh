#!/bin/bash


set -e

BOOTSTRAP_SERVER="localhost:9092"

create_topic() {
  local topic=$1
  local partitions=$2
  kafka-topics.sh --create --if-not-exists \
    --topic "$topic" \
    --bootstrap-server "$BOOTSTRAP_SERVER" \
    --partitions "$partitions" \
    --replication-factor 1
  echo "Topic créé ou déjà existant : $topic"
}

create_topic "alerts.received" 3
create_topic "alerts.enriched" 3
create_topic "alerts.classified" 3
create_topic "routed-notifications" 3
create_topic "notification-commands" 3
create_topic "dead-letter-alerts" 1

echo "Tous les topics sont prêts."
