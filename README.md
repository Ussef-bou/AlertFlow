# AlertFlow

## Présentation

AlertFlow est un projet réalisé dans le cadre de mon stage chez **OMNI NETWORKS**.

L'objectif du projet est de mettre en place une plateforme permettant de recevoir des alertes, de les enrichir, de déterminer leur niveau de sévérité, de prendre une décision et de les envoyer vers les destinataires concernés.

Le projet est basé sur une architecture **microservices** et **événementielle**.

---

## Architecture générale

Le traitement d'une alerte suit principalement ce chemin :

```text
Simulateur / Client
        |
        v
Ingestion Service
        |
        v
Kafka
alerts.received
        |
        v
Enrichment Service
        |
        v
Kafka
alerts.enriched
        |
        v
Classification Service
        |
        v
Kafka
alerts.classified
        |
        v
Decision Service
        |
        v
Kafka
routed-notifications
        |
        v
Dispatch Service
        |
        v
Kafka
notification-commands
        |
        v
Notification Service
```

---

## Services principaux

### 1. Ingestion Service

Il représente le point d'entrée des alertes.

Il permet de recevoir les alertes via REST ou gRPC et de les publier dans Kafka.

Topic utilisé :

```text
alerts.received
```

### 2. Enrichment Service

Il reçoit les alertes provenant de l'Ingestion Service et ajoute les informations nécessaires pour les traitements suivants.

Il calcule notamment les features utilisées par le modèle de classification :

```text
department
metricsSeverity
businessCriticality
keywordScore
historicalFrequency
correlationCount
duplicateCount
sourceReliability
```

Topic utilisé :

```text
alerts.enriched
```

### 3. Classification Service

Il utilise les informations produites par l'Enrichment Service pour déterminer la sévérité de l'alerte.

Le modèle utilisé est un **Random Forest**.

Le service produit notamment :

```text
severity
confidence
model_version
used_fallback
top_features
```

Topic utilisé :

```text
alerts.classified
```

### 4. Decision Service

Il reçoit les alertes classifiées et applique les règles métier.

Il s'occupe notamment de :

* la matrice de décision ;
* la criticité ;
* l'affectation ;
* les SLA ;
* l'escalade ;
* la publication de la décision.

Les règles métier sont stockées dans PostgreSQL afin de pouvoir faire évoluer le système sans modifier tout le code.

Topic de sortie :

```text
routed-notifications
```

### 5. Registre Destinataires

Ce service permet de rechercher les personnes pouvant traiter une alerte.

Il contient notamment les informations concernant :

* les utilisateurs ;
* les compétences ;
* les astreintes ;
* les disponibilités ;
* les départements.

La communication avec certains services se fait avec **gRPC**.

### 6. Dispatch Service

Il reçoit les décisions du Decision Service et prépare les commandes de notification.

Il permet de séparer la décision métier de l'envoi réel des notifications.

Topic d'entrée :

```text
routed-notifications
```

Topic de sortie :

```text
notification-commands
```

### 7. Notification Service

Il reçoit les commandes de notification et s'occupe du traitement vers les différents canaux prévus.

Les canaux actuellement prévus comprennent notamment :

```text
WebSocket
Email
```

---

## Simulateur

Un simulateur a été développé pour générer des alertes et tester le fonctionnement du pipeline sans avoir besoin d'une source réelle.

Il permet de générer des scénarios concernant différents départements, par exemple :

```text
IT
Finance
Agriculture
Maritime
Santé
Sécurité
```

Le simulateur est utilisé principalement pour les tests d'intégration et les tests E2E.

---

## Technologies utilisées

* Java
* Spring Boot
* Python
* Apache Kafka
* PostgreSQL
* Redis
* gRPC
* Protocol Buffers
* Docker
* Random Forest

---

## Pourquoi Kafka ?

Kafka est utilisé pour permettre aux microservices de communiquer de manière **asynchrone**.

Chaque service peut traiter les messages de son propre côté sans être directement dépendant de la disponibilité immédiate du service précédent.

Cela permet notamment :

* de découpler les microservices ;
* de gérer un flux important d'alertes ;
* de conserver les événements dans les topics ;
* de suivre le retard des consommateurs avec le `lag` ;
* de pouvoir faire évoluer ou redémarrer un service sans bloquer toute la chaîne.

---

## Pourquoi Redis ?

Redis est utilisé comme composant d'infrastructure pour les besoins nécessitant un accès rapide aux données et au cache.

Il est prévu pour éviter de solliciter PostgreSQL pour certaines informations qui peuvent être consultées fréquemment.

---

## Base de données

PostgreSQL contient les principales données métier du projet.

On y retrouve notamment les informations concernant :

* les départements ;
* les sources ;
* les utilisateurs ;
* les astreintes ;
* les compétences ;
* les règles métier ;
* la matrice de décision ;
* les règles de sévérité ;
* les SLA ;
* les alertes.

---

## Machine Learning

Le Classification Service utilise un modèle **Random Forest**.

Les données utilisées pour la classification sont les features produites par l'Enrichment Service.

Lors des tests réalisés sur le dataset utilisé pour le projet, le modèle a obtenu une précision d'environ **96,27 %**.

Cette valeur doit cependant être considérée avec prudence car le dataset actuel est principalement synthétique.

Une évolution future pourra utiliser des données réelles et historiques.

---

## Test E2E

Un test de bout en bout a été réalisé afin de vérifier le passage d'une alerte à travers les différents services.

Le scénario est :

```text
Simulateur
    ↓
Ingestion
    ↓
Enrichment
    ↓
Classification
    ↓
Decision
    ↓
Dispatch
    ↓
Notification
```

Les topics Kafka ont été vérifiés pendant le test ainsi que les consumer groups.

Le `lag` Kafka permet également de vérifier si les services ont consommé les messages disponibles.



---

## État actuel du projet

### Déjà réalisé

* Architecture microservices
* Communication Kafka
* Contrats Protobuf
* Communication gRPC
* Simulateur
* Ingestion Service
* Enrichment Service
* Classification avec Machine Learning
* Decision Service
* Matrice de décision
* Gestion des destinataires
* Gestion des SLA
* Dispatch
* Notification
* PostgreSQL
* Redis
* Infrastructure Docker
* Premier test E2E

### Pas encore réalisé

* Dashboard
* Interface utilisateur finale
* Utilisation de données ML réelles


---

## MVP et évolution future

Le projet est actuellement réalisé sous forme de **MVP**.

L'objectif était d'abord de mettre en place et de valider le pipeline principal avant de développer toutes les fonctionnalités supplémentaires.

L'architecture a été conçue pour permettre une **amélioration progressive** du projet.

Les fonctionnalités futures pourront donc être ajoutées sans remettre en cause les services déjà fonctionnels.

Par exemple, il sera possible d'ajouter :

* un dashboard ;
* de nouveaux canaux de notification ;
* une meilleure gestion des escalades ;
* de nouvelles règles métier ;
* de nouveaux modèles Machine Learning ;
* des données réelles ;
* l'autoremédiation ;
* une observabilité plus complète.

Le fait d'avoir séparé les responsabilités entre les microservices permet de faire évoluer une partie du système sans devoir reconstruire toute l'application.

---

## Prochaine étape

La prochaine étape principale du projet est le développement du **Dashboard**.

Il permettra notamment de visualiser :

* les alertes ;
* leur sévérité ;
* leur statut ;
* les destinataires ;
* les SLA ;
* les escalades ;
* les alertes critiques ;
* l'état des services ;
* le lag Kafka.

Le dashboard permettra ainsi de passer d'un système principalement vérifié avec les logs et les outils techniques à une interface utilisable pour la supervision du système.

---

## Démarrage

Pour démarrer l'infrastructure :

```bash
docker compose up -d
```

Pour vérifier les conteneurs :

```bash
docker compose ps
```

Les principaux composants d'infrastructure sont :

```text
Kafka
PostgreSQL
Redis
Kafka UI
Adminer
```

Les différents microservices peuvent ensuite être lancés selon leur configuration.

---

## Structure du projet

```text
AlertFlow/
│
├── infrastructure/
│   ├── kafka/
│   ├── postgres/
│   └── redis/
│
├── proto/
│   ├── alert.proto
│   └── classifier.proto
│
├── services/
│   ├── ingestion-gateway/
│   ├── ia-enrichment/
│   ├── classification-service/
│   ├── decision-service/
│   ├── dispatch-service/
│   ├── notification-service/
│   ├── registre-destinataires/
│   └── simulateur/
│
└── dashboard/
```

---

## Auteur

Projet réalisé dans le cadre du stage chez **OMNI NETWORKS**.

**AlertFlow — Système de gestion et de dispatching intelligent des alertes.**
