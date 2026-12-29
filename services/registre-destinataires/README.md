# registre-destinataires

## Rôle
Gestion des utilisateurs, compétences, astreintes, sources et règles d'abonnement.

## Responsabilités
- CRUD départements, utilisateurs, compétences (`skills`, `user_skills`)
- Planning d'astreinte (`astreintes`) et absences planifiées (`user_unavailability`)
- Gestion des sources (`sources`) et de leur fiabilité
- Règles d'abonnement (`subscription_rules`)
- Expose une API gRPC "résoudre destinataires" pour le decision-service

## Stack prévue
Java / Spring Boot 3, Spring Data JPA, gRPC

## Statut
À développer — Semaine 3
