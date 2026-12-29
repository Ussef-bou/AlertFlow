# ingestion-gateway

## Rôle
Point d'entrée unique pour toutes les sources (départements). Reçoit `AlertSubmission` en REST et gRPC.

## Responsabilités
- **API Controller** — expose les endpoints REST/gRPC
- **Validation** — rejette/ignore tout champ de sévérité, priorité ou tier envoyé par une source (AL-90) : seul le système détermine la classification
- **Source Resolver** — résout la source enregistrée (table `sources`)
- **Alert Builder** — construit l'objet `Alert` interne à partir d'`AlertSubmission`
- **Event Publisher** — publie sur le topic Kafka `raw-alerts`

## Stack prévue
Java / Spring Boot 3, Spring Kafka, gRPC (via `alert.proto`)

## Statut
À développer — Semaine 2
