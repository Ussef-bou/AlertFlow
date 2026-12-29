# dashboard-bff

BFF (Backend-For-Frontend) en lecture seule pour le dashboard AlertFlow. Ce service
n'écrit **jamais** dans le schéma PostgreSQL partagé — il agrège et reformate des
données déjà produites par ingestion / enrichment / classification-service /
decision-service / dispatch-service / notification-service, et fait le pont
Kafka → WebSocket pour le temps réel.

## Démarrage

1. Renseigner `src/main/resources/application.yml` :
   - `spring.datasource.*` : connexion à la même base Postgres que le reste d'AlertFlow
   - `spring.kafka.bootstrap-servers` : ton cluster Kafka
   - `alertflow.service-health.targets` : ajuster les ports si ta table de ports a changé
   - `alertflow.kafka-monitoring.pairs` : ajuster les consumer-group IDs s'ils diffèrent
     de ceux réellement utilisés dans le code Java de chaque service
2. `mvn spring-boot:run` (port par défaut : **8088**, libre dans ta table de ports actuelle)

## Endpoints

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/api/dashboard/summary` | KPI globaux (total, par sévérité, actifs, résolus, SLA breach, unassigned) |
| GET | `/api/dashboard/departments` | Répartition des alertes par département |
| GET | `/api/dashboard/sla` | Liste des alertes actuellement en breach SLA |
| GET | `/api/dashboard/alerts` | Table paginée/filtrée (`search`, `severity`, `department`, `status`, `unassigned`, `page`, `size`, `sort`) |
| GET | `/api/dashboard/alerts/unassigned` | Alertes sans destinataire assigné (cas métier, pas une erreur) |
| GET | `/api/dashboard/alerts/{id}` | Détail complet : classification, decision, SLA, assignments, notifications, timeline E2E |
| GET | `/api/dashboard/services` | Health check de chaque microservice (`/actuator/health`) |
| GET | `/api/dashboard/kafka` | Lag Kafka par (consumer-group, topic) |
| WS | `/ws` (STOMP, SockJS) | Souscrire à `/topic/alerts` pour le temps réel |

## Décisions et hypothèses à valider avant la démo

**Timeline (Option A)** — reconstruite à la lecture depuis `alerts`,
`classification_results`, `alert_assignments`, `notifications`. Aucune écriture
ajoutée aux services existants. Conséquence : pas de timestamp dédié pour
"enrichment terminé" (ce n'est tracé nulle part) ; l'étape apparaît seulement
implicitement entre `received_at` et le timestamp de classification.

**Démarrage du SLA** — fixé au premier `alert_assignments.assigned_at` pour
l'alerte (voir échange précédent). Si ta logique métier considère plutôt
`notified_at` comme point de départ, c'est à changer dans
`AlertQueryService.toSla()` et `AlertRepository.findSlaBreached()`.

**Clé des messages Kafka pour le temps réel** — `NewAlertKafkaListener` suppose
que les producteurs d'AlertFlow utilisent l'UUID de l'alerte comme **clé** du
message Kafka publié sur `routed-notifications` (pratique courante pour garder
l'ordre par alerte). Si ce n'est pas le cas dans ton code Java existant, le
listener doit être adapté pour extraire l'`alertId` autrement (désérialisation
du Protobuf, ou changement du champ utilisé comme clé côté producteur).

**Health check des microservices** — nécessite que chaque service cible ait
`spring-boot-starter-actuator` + `management.endpoints.web.exposure.include=health`
dans son propre `application.yml`. Si ce n'est pas encore le cas, ces services
apparaîtront `DOWN` avec un message d'erreur de connexion (pas un bug du BFF).

**`hibernate.ddl-auto: none`** — volontairement figé ainsi. Ce service ne doit
jamais modifier le schéma partagé.

## Ce qui n'est pas encore fait

- Filtrage/pagination avancés sur `/services` et `/kafka` (peu utile vu le
  nombre réduit de services/topics)
- Authentification (hors scope MVP, cf. liste des "à ne pas faire")
- Tests unitaires/intégration (à ajouter une fois le contrat d'API validé côté
  frontend, pour éviter de tester une forme de DTO encore susceptible de changer)
