# decision-service

## Rôle
Fusionne le Workflow Engine et l'Assignation (choix pragmatique documenté : les deux évoluent toujours ensemble, l'appel réseau supplémentaire n'apportait pas assez de valeur vu le temps disponible).

## Module `workflow/`
- Conversion criticité continue → niveau (`criticality_bands`)
- Recherche dans `decision_matrix` (sévérité, niveau, corrélée → tier) — une recherche, jamais un calcul de score
- SLA Manager — démarre le timer à l'ENVOI de la notification (pas à la réception)
- Escalation Manager — surveille les timeouts, déclenche l'escalade

## Module `assignation/`
- Résolution du destinataire : compétence requise + disponibilité (temps réel ET planifiée) + astreinte
- Passage automatique au destinataire suivant si indisponible

## Stack prévue
Java / Spring Boot 3, gRPC (appel vers registre-destinataires)

## Statut
À développer — Semaine 6
