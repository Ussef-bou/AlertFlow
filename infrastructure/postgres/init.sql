-- ============================================================================
-- ALERTFLOW - PostgreSQL INITIAL SCHEMA
-- Version : v4
--
-- Architecture :
--
-- Source réelle / Simulator
--          |
--          v
--     Ingestion Service
--          |
--       raw-alerts
--          |
--          v
--   Enrichment Service
--          |
--    processed-alerts
--          |
--          v
-- Classification Service
--          |
--  classified-alerts
--          |
--          v
--   Decision Service
--
-- IMPORTANT :
-- Le dataset ML synthétique n'est PAS utilisé par les microservices
-- en production/runtime.
--
-- Les règles d'enrichissement sont pilotées par PostgreSQL.
-- Ajouter un nouveau département ou une nouvelle métrique ne nécessite
-- normalement aucune modification du code Java.
-- ============================================================================


-- ============================================================================
-- 0. EXTENSIONS
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";


-- ============================================================================
-- 1. DEPARTMENTS
-- ============================================================================
--
-- Référentiel central des départements.
--
-- IMPORTANT :
-- Les noms utilisés ici doivent être exactement les mêmes que ceux utilisés
-- par les sources d'alertes.
--
-- Pas de logique métier hardcodée dans Java.
-- ============================================================================

CREATE TABLE departments (
                             id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                             name        VARCHAR(50) NOT NULL UNIQUE,

                             active      BOOLEAN NOT NULL DEFAULT TRUE,

                             created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_departments_active
    ON departments(active);


INSERT INTO departments (name)
VALUES
    ('IT'),
    ('Finance'),
    ('RH'),
    ('Securite'),
    ('Logistique'),
    ('Agricole'),
    ('Maritime'),
    ('Sante');


-- ============================================================================
-- 2. SOURCES
-- ============================================================================
--
-- Les systèmes qui génèrent les alertes.
--
-- Une source appartient techniquement à un département.
-- Mais le département concerné par une alerte peut être différent.
--
-- reliability_score :
--     calculé/maintenu par le système.
--     la source ne doit jamais l'envoyer elle-même.
-- ============================================================================

CREATE TABLE sources (
                         id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                         name                VARCHAR(100) NOT NULL,

                         type                VARCHAR(30) NOT NULL
                             CHECK (
                                 type IN (
                                          'MONITORING',
                                          'IOT',
                                          'API_EXTERNAL',
                                          'MANUAL',
                                          'SIMULATOR'
                                     )
                                 ),

                         department_id       UUID NOT NULL
                             REFERENCES departments(id),

                         reliability_score   NUMERIC(3,2) NOT NULL DEFAULT 0.80
                             CHECK (
                                 reliability_score BETWEEN 0 AND 1
                                 ),

                         active              BOOLEAN NOT NULL DEFAULT TRUE,

                         created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),

                         CONSTRAINT uq_source_name UNIQUE(name)
);

CREATE INDEX idx_sources_department
    ON sources(department_id);

CREATE INDEX idx_sources_type
    ON sources(type);

CREATE INDEX idx_sources_active
    ON sources(active);


-- Une source SIMULATOR par département pour les tests.
INSERT INTO sources (
    name,
    type,
    department_id,
    reliability_score
)
SELECT
    'Simulateur - ' || name,
    'SIMULATOR',
    id,
    0.95
FROM departments;

-- ============================================================================
-- 2bis. SOURCES DÉTAILLÉES DU SIMULATEUR
-- ============================================================================
--
-- Ces noms doivent correspondre EXACTEMENT à SourceProfile.sourceId()
-- dans ScenarioRegistry.java côté simulateur.
-- ============================================================================

INSERT INTO sources (name, type, department_id, reliability_score)
SELECT 'monitoring-prod-01', 'SIMULATOR', id, 0.98
FROM departments WHERE name = 'IT';

INSERT INTO sources (name, type, department_id, reliability_score)
SELECT 'monitoring-network-01', 'SIMULATOR', id, 0.96
FROM departments WHERE name = 'IT';

INSERT INTO sources (name, type, department_id, reliability_score)
SELECT 'fraud-engine-01', 'SIMULATOR', id, 0.97
FROM departments WHERE name = 'Finance';

INSERT INTO sources (name, type, department_id, reliability_score)
SELECT 'transaction-monitor-01', 'SIMULATOR', id, 0.94
FROM departments WHERE name = 'Finance';

INSERT INTO sources (name, type, department_id, reliability_score)
SELECT 'agri-sensor-01', 'SIMULATOR', id, 0.92
FROM departments WHERE name = 'Agricole';

INSERT INTO sources (name, type, department_id, reliability_score)
SELECT 'agri-weather-01', 'SIMULATOR', id, 0.90
FROM departments WHERE name = 'Agricole';

INSERT INTO sources (name, type, department_id, reliability_score)
SELECT 'maritime-station-01', 'SIMULATOR', id, 0.95
FROM departments WHERE name = 'Maritime';

INSERT INTO sources (name, type, department_id, reliability_score)
SELECT 'medical-monitor-01', 'SIMULATOR', id, 0.97
FROM departments WHERE name = 'Sante';

INSERT INTO sources (name, type, department_id, reliability_score)
SELECT 'security-system-01', 'SIMULATOR', id, 0.96
FROM departments WHERE name = 'Securite';

INSERT INTO sources (name, type, department_id, reliability_score)
SELECT 'security-auth-01', 'SIMULATOR', id, 0.93
FROM departments WHERE name = 'Securite';
-- ============================================================================
-- 3. USERS
-- ============================================================================

CREATE TABLE users (
                       id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                       full_name            VARCHAR(150) NOT NULL,

                       email                VARCHAR(150) NOT NULL UNIQUE,

                       department_id        UUID NOT NULL
                           REFERENCES departments(id),

                       role                 VARCHAR(30) NOT NULL
                           CHECK (
                               role IN (
                                        'TECHNICIAN',
                                        'MANAGER',
                                        'ADMIN'
                                   )
                               ),

                       availability_status  VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
                           CHECK (
                               availability_status IN (
                                                       'AVAILABLE',
                                                       'UNAVAILABLE',
                                                       'ON_LEAVE'
                                   )
                               ),

                       created_at           TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_users_department
    ON users(department_id);

CREATE INDEX idx_users_availability
    ON users(availability_status);


-- ============================================================================
-- 4. SKILLS
-- ============================================================================

CREATE TABLE skills (
                        id      UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                        name    VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE user_skills (
                             user_id     UUID NOT NULL
                                 REFERENCES users(id)
                                     ON DELETE CASCADE,

                             skill_id    UUID NOT NULL
                                 REFERENCES skills(id)
                                     ON DELETE CASCADE,

                             PRIMARY KEY(user_id, skill_id)
);

CREATE INDEX idx_user_skills_skill
    ON user_skills(skill_id);


-- ============================================================================
-- 5. USER UNAVAILABILITY
-- ============================================================================

CREATE TABLE user_unavailability (
                                     id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                     user_id     UUID NOT NULL
                                         REFERENCES users(id)
                                             ON DELETE CASCADE,

                                     starts_at   TIMESTAMPTZ NOT NULL,

                                     ends_at     TIMESTAMPTZ NOT NULL,

                                     reason      VARCHAR(100),

                                     created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),

                                     CHECK (ends_at > starts_at)
);

CREATE INDEX idx_user_unavailability_lookup
    ON user_unavailability(
                           user_id,
                           starts_at,
                           ends_at
        );


-- ============================================================================
-- 6. ASTREINTES
-- ============================================================================

CREATE TABLE astreintes (
                            id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                            user_id           UUID NOT NULL
                                REFERENCES users(id)
                                    ON DELETE CASCADE,

                            department_id     UUID NOT NULL
                                REFERENCES departments(id),

                            escalation_level  INT NOT NULL
                                CHECK (
                                    escalation_level BETWEEN 1 AND 5
                                    ),

                            starts_at         TIMESTAMPTZ NOT NULL,

                            ends_at           TIMESTAMPTZ NOT NULL,

                            created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),

                            CHECK (ends_at > starts_at)
);

CREATE INDEX idx_on_call_lookup
    ON astreintes(
                  department_id,
                  escalation_level,
                  starts_at,
                  ends_at
        );


-- ============================================================================
-- 7. AUTOMATIONS
-- ============================================================================

CREATE TABLE automations (
                             id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                             name           VARCHAR(100) NOT NULL,

                             department_id  UUID NOT NULL
                                 REFERENCES departments(id),

                             webhook_url    VARCHAR(255) NOT NULL,

                             active         BOOLEAN NOT NULL DEFAULT TRUE,

                             created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_automations_department
    ON automations(department_id);


-- ============================================================================
-- 8. SUBSCRIPTION RULES
-- ============================================================================

CREATE TABLE subscription_rules (
                                    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                    department_id  UUID NOT NULL
                                        REFERENCES departments(id),

                                    min_severity   VARCHAR(20) NOT NULL
                                        CHECK (
                                            min_severity IN (
                                                             'INFO',
                                                             'MINOR',
                                                             'MAJOR',
                                                             'CRITICAL'
                                                )
                                            ),

                                    tier           VARCHAR(30)
                                        CHECK (
                                            tier IN (
                                                     'TIER_1_AUTOMATED',
                                                     'TIER_2_STANDARD',
                                                     'TIER_3_CRITICAL'
                                                )
                                            ),

                                    channel        VARCHAR(30) NOT NULL
                                        CHECK (
                                            channel IN (
                                                        'WEBSOCKET',
                                                        'EMAIL',
                                                        'WHATSAPP',
                                                        'AUTOMATION_WEBHOOK'
                                                )
                                            ),

                                    target_type    VARCHAR(20) NOT NULL
                                        CHECK (
                                            target_type IN (
                                                            'USER',
                                                            'TEAM',
                                                            'AUTOMATION'
                                                )
                                            ),

                                    target_id      UUID NOT NULL,

                                    active         BOOLEAN NOT NULL DEFAULT TRUE,

                                    created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_subscription_rules_lookup
    ON subscription_rules(
                          department_id,
                          min_severity,
                          tier
        )
    WHERE active = TRUE;


-- ============================================================================
-- 9. BUSINESS CRITICALITY RULES
-- ============================================================================
--
-- Source unique de vérité pour businessCriticality.
--
-- Le code Java ne contient aucun :
--
-- if department == "IT"
--
-- La valeur est chargée depuis cette table.
-- ============================================================================

CREATE TABLE business_criticality_rules (
                                            id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                            department_id       UUID NOT NULL
                                                REFERENCES departments(id),

                                            criticality_score   NUMERIC(3,2) NOT NULL
                                                CHECK (
                                                    criticality_score BETWEEN 0 AND 1
                                                    ),

                                            active              BOOLEAN NOT NULL DEFAULT TRUE,

                                            created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),

                                            CONSTRAINT uq_business_criticality_department
                                                UNIQUE(department_id)
);

CREATE INDEX idx_business_criticality_active
    ON business_criticality_rules(active);


INSERT INTO business_criticality_rules (
    department_id,
    criticality_score
)
SELECT
    id,
    CASE name
        WHEN 'IT'          THEN 0.70
        WHEN 'Finance'     THEN 0.90
        WHEN 'RH'          THEN 0.50
        WHEN 'Securite'    THEN 0.90
        WHEN 'Logistique'  THEN 0.60
        WHEN 'Agricole'    THEN 0.60
        WHEN 'Maritime'    THEN 0.85
        WHEN 'Sante'       THEN 0.80
        END
FROM departments;


-- ============================================================================
-- 10. CRITICALITY BANDS
-- ============================================================================

CREATE TABLE criticality_bands (
                                   id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                   label       VARCHAR(10) NOT NULL UNIQUE
                                       CHECK (
                                           label IN (
                                                     'LOW',
                                                     'MEDIUM',
                                                     'HIGH'
                                               )
                                           ),

                                   min_value   NUMERIC(3,2) NOT NULL,

                                   max_value   NUMERIC(3,2) NOT NULL,

                                   CHECK (min_value <= max_value),

                                   CHECK (
                                       min_value BETWEEN 0 AND 1
                                           AND
                                       max_value BETWEEN 0 AND 1
                                       )
);

INSERT INTO criticality_bands (
    label,
    min_value,
    max_value
)
VALUES
    ('LOW',    0.00, 0.39),
    ('MEDIUM', 0.40, 0.70),
    ('HIGH',   0.71, 1.00);


-- ============================================================================
-- 11. METRIC RULES
-- ============================================================================
--
-- Transforme les métriques brutes :
--
-- cpu_usage = 94
--
-- en information standardisée :
--
-- metricsSeverity = MAJOR
--
-- IMPORTANT :
-- Cette table permet d'ajouter une nouvelle métrique sans modifier Java.
-- ============================================================================

CREATE TABLE metric_rules (
                              id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                              department_id   UUID NOT NULL
                                  REFERENCES departments(id),

                              metric          VARCHAR(100) NOT NULL,

                              operator        VARCHAR(2) NOT NULL
                                  CHECK (
                                      operator IN (
                                                   '>',
                                                   '<',
                                                   '>=',
                                                   '<=',
                                                   '=='
                                          )
                                      ),

                              threshold       NUMERIC(10,2) NOT NULL,

                              severity        VARCHAR(20) NOT NULL
                                  CHECK (
                                      severity IN (
                                                   'INFO',
                                                   'MINOR',
                                                   'MAJOR',
                                                   'CRITICAL'
                                          )
                                      ),

                              weight          NUMERIC(3,2) NOT NULL DEFAULT 1.0
                                  CHECK (
                                      weight BETWEEN 0 AND 1
                                      ),

                              active          BOOLEAN NOT NULL DEFAULT TRUE,

                              created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),

                              CONSTRAINT uq_metric_rule
                                  UNIQUE (
                                          department_id,
                                          metric,
                                          operator,
                                          threshold
                                      )
);

CREATE INDEX idx_metric_rules_lookup
    ON metric_rules(
                    department_id,
                    metric,
                    active
        );


-- ============================================================================
-- 12. KEYWORD RULES
-- ============================================================================
--
-- Une seule table pour les règles lexicales.
--
-- department_id NULL = règle générique.
-- department_id non NULL = règle spécifique au département.
--
-- score :
--     valeur normalisée entre 0 et 1.
-- ============================================================================

CREATE TABLE keyword_rules (
                               id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                               keyword         VARCHAR(100) NOT NULL,

                               score           NUMERIC(4,3) NOT NULL
                                   CHECK (
                                       score BETWEEN 0 AND 1
                                       ),

                               department_id   UUID
                                   REFERENCES departments(id),

                               active          BOOLEAN NOT NULL DEFAULT TRUE,

                               created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_keyword_rules_lookup
    ON keyword_rules(
                     department_id,
                     active
        );

CREATE INDEX idx_keyword_rules_keyword
    ON keyword_rules(keyword);


-- ============================================================================
-- 13. DECISION MATRIX
-- ============================================================================

CREATE TABLE decision_matrix (
                                 id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                 severity           VARCHAR(20) NOT NULL
                                     CHECK (
                                         severity IN (
                                                      'MINOR',
                                                      'MAJOR',
                                                      'CRITICAL'
                                             )
                                         ),

                                 criticality_level  VARCHAR(10) NOT NULL
                                     CHECK (
                                         criticality_level IN (
                                                               'LOW',
                                                               'MEDIUM',
                                                               'HIGH'
                                             )
                                         ),

                                 correlated         BOOLEAN NOT NULL,

                                 tier               VARCHAR(30) NOT NULL
                                     CHECK (
                                         tier IN (
                                                  'TIER_2_STANDARD',
                                                  'TIER_3_CRITICAL'
                                             )
                                         ),

                                 UNIQUE (
                                         severity,
                                         criticality_level,
                                         correlated
                                     )
);


INSERT INTO decision_matrix (
    severity,
    criticality_level,
    correlated,
    tier
)
VALUES
    ('MINOR',    'LOW',    FALSE, 'TIER_2_STANDARD'),
    ('MINOR',    'LOW',    TRUE,  'TIER_2_STANDARD'),
    ('MINOR',    'MEDIUM', FALSE, 'TIER_2_STANDARD'),
    ('MINOR',    'MEDIUM', TRUE,  'TIER_2_STANDARD'),
    ('MINOR',    'HIGH',   FALSE, 'TIER_2_STANDARD'),
    ('MINOR',    'HIGH',   TRUE,  'TIER_2_STANDARD'),

    ('MAJOR',    'LOW',    FALSE, 'TIER_2_STANDARD'),
    ('MAJOR',    'LOW',    TRUE,  'TIER_2_STANDARD'),
    ('MAJOR',    'MEDIUM', FALSE, 'TIER_2_STANDARD'),
    ('MAJOR',    'MEDIUM', TRUE,  'TIER_2_STANDARD'),
    ('MAJOR',    'HIGH',   FALSE, 'TIER_2_STANDARD'),
    ('MAJOR',    'HIGH',   TRUE,  'TIER_3_CRITICAL'),

    ('CRITICAL', 'LOW',    FALSE, 'TIER_2_STANDARD'),
    ('CRITICAL', 'LOW',    TRUE,  'TIER_2_STANDARD'),
    ('CRITICAL', 'MEDIUM', FALSE, 'TIER_2_STANDARD'),
    ('CRITICAL', 'MEDIUM', TRUE,  'TIER_3_CRITICAL'),
    ('CRITICAL', 'HIGH',   FALSE, 'TIER_3_CRITICAL'),
    ('CRITICAL', 'HIGH',   TRUE,  'TIER_3_CRITICAL');


-- ============================================================================
-- 14. SLA TIMERS
-- ============================================================================

CREATE TABLE sla_timers (
                            id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                            tier              VARCHAR(30) NOT NULL
                                CHECK (
                                    tier IN (
                                             'TIER_1_AUTOMATED',
                                             'TIER_2_STANDARD',
                                             'TIER_3_CRITICAL'
                                        )
                                    ),

                            severity          VARCHAR(20) NOT NULL
                                CHECK (
                                    severity IN (
                                                 'INFO',
                                                 'MINOR',
                                                 'MAJOR',
                                                 'CRITICAL'
                                        )
                                    ),

                            duration_seconds  INT NOT NULL
                                CHECK (duration_seconds > 0),

                            UNIQUE(tier, severity)
);

INSERT INTO sla_timers (
    tier,
    severity,
    duration_seconds
)
VALUES
    ('TIER_3_CRITICAL', 'CRITICAL', 300),
    ('TIER_2_STANDARD', 'MAJOR',    1800),
    ('TIER_2_STANDARD', 'MINOR',    3600),
    ('TIER_1_AUTOMATED', 'CRITICAL', 120);


-- ============================================================================
-- 15. ALERTS
-- ============================================================================
--
-- Table centrale du système.
--
-- Elle représente l'état courant d'une alerte et contient également
-- les features enrichies nécessaires au pipeline ML.
-- ============================================================================

CREATE TABLE alerts (
                        id                         UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                        correlation_id             UUID NOT NULL,

                        source_id                  UUID NOT NULL
                            REFERENCES sources(id),

                        source_type_snapshot       VARCHAR(30) NOT NULL
                            CHECK (
                                source_type_snapshot IN (
                                                         'MONITORING',
                                                         'IOT',
                                                         'API_EXTERNAL',
                                                         'MANUAL',
                                                         'SIMULATOR'
                                    )
                                ),

                        department_id              UUID NOT NULL
                            REFERENCES departments(id),

                        confidentiality_level      VARCHAR(20) NOT NULL DEFAULT 'INTERNAL'
                            CHECK (
                                confidentiality_level IN (
                                                          'PUBLIC',
                                                          'INTERNAL',
                                                          'CONFIDENTIAL',
                                                          'RESTRICTED'
                                    )
                                ),

                        title                      VARCHAR(200) NOT NULL,

                        description                TEXT,

                        required_skill_id          UUID
                            REFERENCES skills(id),

    -- ========================================================================
    -- FEATURES PRODUITES PAR ENRICHMENT SERVICE
    -- ========================================================================

                        business_criticality       NUMERIC(3,2)
                            CHECK (
                                business_criticality BETWEEN 0 AND 1
                                ),

                        source_reliability_snapshot NUMERIC(3,2)
                            CHECK (
                                source_reliability_snapshot
                                    BETWEEN 0 AND 1
                                ),

                        historical_frequency_24h   INT NOT NULL DEFAULT 0
                            CHECK (
                                historical_frequency_24h >= 0
                                ),

                        correlation_count          INT NOT NULL DEFAULT 0
                            CHECK (
                                correlation_count >= 0
                                ),

                        is_duplicate               BOOLEAN NOT NULL DEFAULT FALSE,

                        duplicate_count            INT NOT NULL DEFAULT 0
                            CHECK (
                                duplicate_count >= 0
                                ),

                        metrics_severity           VARCHAR(20)
                            CHECK (
                                metrics_severity IN (
                                                     'INFO',
                                                     'MINOR',
                                                     'MAJOR',
                                                     'CRITICAL'
                                    )
                                ),

                        keyword_score              NUMERIC(4,3)
                            CHECK (
                                keyword_score BETWEEN 0 AND 1
                                ),

                        resource_name              VARCHAR(255),

    -- ========================================================================
    -- CLASSIFICATION ML
    -- ========================================================================

                        severity                   VARCHAR(20)
                            CHECK (
                                severity IN (
                                             'INFO',
                                             'MINOR',
                                             'MAJOR',
                                             'CRITICAL'
                                    )
                                ),

                        tier                       VARCHAR(30)
                            CHECK (
                                tier IN (
                                         'TIER_1_AUTOMATED',
                                         'TIER_2_STANDARD',
                                         'TIER_3_CRITICAL'
                                    )
                                ),

                        confidence                 NUMERIC(4,3)
                            CHECK (
                                confidence BETWEEN 0 AND 1
                                ),

                        model_version              VARCHAR(50),

                        used_fallback              BOOLEAN NOT NULL DEFAULT FALSE,

    -- ========================================================================
    -- DECISION SNAPSHOT
    -- ========================================================================

                        criticality_level_applied  VARCHAR(10)
                            CHECK (
                                criticality_level_applied IN (
                                                              'LOW',
                                                              'MEDIUM',
                                                              'HIGH'
                                    )
                                ),

                        correlated_applied         BOOLEAN,

                        decision_matrix_id         UUID
                            REFERENCES decision_matrix(id)
                                                            ON DELETE SET NULL,

    -- ========================================================================
    -- LIFECYCLE
    -- ========================================================================

                        status                     VARCHAR(30) NOT NULL DEFAULT 'RECEIVED'
                            CHECK (
                                status IN (
                                           'RECEIVED',
                                           'VALIDATED',
                                           'ENRICHED',
                                           'CLASSIFIED',
                                           'ASSIGNED',
                                           'NOTIFIED',
                                           'ACKNOWLEDGED',
                                           'IN_PROGRESS',
                                           'ESCALATED',
                                           'RESOLVED',
                                           'CLOSED',
                                           'REJECTED',
                                           'DUPLICATE_MERGED'
                                    )
                                ),

    -- ========================================================================
    -- ASSIGNMENT
    -- ========================================================================

                        assigned_user_id           UUID
                            REFERENCES users(id),

                        assigned_automation_id     UUID
                            REFERENCES automations(id),

                        escalation_level           INT NOT NULL DEFAULT 0,

                        CHECK (
                            assigned_user_id IS NULL
                                OR
                            assigned_automation_id IS NULL
                            ),

    -- ========================================================================
    -- RESOLUTION
    -- ========================================================================

                        resolution_note            TEXT,

                        resolved_by                UUID
                            REFERENCES users(id),

    -- ========================================================================
    -- TIMESTAMPS
    -- ========================================================================

                        received_at                TIMESTAMPTZ NOT NULL DEFAULT now(),

                        notified_at                TIMESTAMPTZ,

                        acknowledged_at            TIMESTAMPTZ,

                        resolved_at                TIMESTAMPTZ,

                        closed_at                  TIMESTAMPTZ,

                        updated_at                 TIMESTAMPTZ NOT NULL DEFAULT now()
);


-- ============================================================================
-- ALERT INDEXES
-- ============================================================================
ALTER TABLE alerts ADD COLUMN sla_duration_seconds INT;
CREATE INDEX idx_alerts_status
    ON alerts(status);

CREATE INDEX idx_alerts_severity
    ON alerts(severity);

CREATE INDEX idx_alerts_department
    ON alerts(department_id);

CREATE INDEX idx_alerts_correlation_id
    ON alerts(correlation_id);

CREATE INDEX idx_alerts_received_at
    ON alerts(received_at DESC);

CREATE INDEX idx_alerts_required_skill
    ON alerts(required_skill_id);

CREATE INDEX idx_alerts_assigned_user
    ON alerts(assigned_user_id);

CREATE INDEX idx_alerts_decision_matrix
    ON alerts(decision_matrix_id);

CREATE INDEX idx_alerts_source
    ON alerts(source_id);


-- ============================================================================
-- INDEX IMPORTANT POUR HISTORICAL FREQUENCY
-- ============================================================================
--
-- Permet au HistoricalFrequencyService de rechercher efficacement :
--
-- department + période temporelle
-- ============================================================================

CREATE INDEX idx_alerts_department_received
    ON alerts(
              department_id,
              received_at DESC
        );


-- ============================================================================
-- INDEX POUR CORRELATION
-- ============================================================================

CREATE INDEX idx_alerts_department_correlation
    ON alerts(
              department_id,
              correlation_id,
              received_at DESC
        );


-- ============================================================================
-- 16. ALERT ASSIGNMENTS
-- ============================================================================

CREATE TABLE alert_assignments (
                                   id                        UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                   alert_id                 UUID NOT NULL
                                       REFERENCES alerts(id)
                                           ON DELETE CASCADE,

                                   assigned_user_id         UUID
                                       REFERENCES users(id),

                                   assigned_automation_id   UUID
                                       REFERENCES automations(id),

                                   escalation_level         INT NOT NULL,

                                   outcome                  VARCHAR(30) NOT NULL
                                       CHECK (
                                           outcome IN (
                                                       'NOTIFIED',
                                                       'SKIPPED_UNAVAILABLE',
                                                       'ACKNOWLEDGED',
                                                       'TIMED_OUT'
                                               )
                                           ),

                                   assigned_at              TIMESTAMPTZ NOT NULL DEFAULT now(),

                                   outcome_at               TIMESTAMPTZ,

                                   CHECK (
                                       assigned_user_id IS NULL
                                           OR
                                       assigned_automation_id IS NULL
                                       )
);

CREATE INDEX idx_alert_assignments_alert
    ON alert_assignments(
                         alert_id,
                         assigned_at
        );


-- ============================================================================
-- 17. NOTIFICATIONS
-- ============================================================================

CREATE TABLE notifications (
                               id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                               alert_id       UUID NOT NULL
                                   REFERENCES alerts(id)
                                       ON DELETE CASCADE,

                               recipient_id   UUID
                                   REFERENCES users(id),

                               channel        VARCHAR(30) NOT NULL
                                   CHECK (
                                       channel IN (
                                                   'WEBSOCKET',
                                                   'EMAIL',
                                                   'WHATSAPP',
                                                   'AUTOMATION_WEBHOOK'
                                           )
                                       ),

                               status         VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                                   CHECK (
                                       status IN (
                                                  'PENDING',
                                                  'SENT',
                                                  'DELIVERED',
                                                  'FAILED'
                                           )
                                       ),

                               retry_count    INT NOT NULL DEFAULT 0,

                               max_retries    INT NOT NULL DEFAULT 3,

                               next_retry_at  TIMESTAMPTZ,

                               sent_at        TIMESTAMPTZ,

                               created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_notifications_alert
    ON notifications(alert_id);

CREATE INDEX idx_notifications_pending_retry
    ON notifications(status, next_retry_at)
    WHERE status = 'FAILED';

ALTER TABLE notifications
    ADD COLUMN notification_id VARCHAR(255) UNIQUE,
    ADD COLUMN subject VARCHAR(255),
    ADD COLUMN message TEXT;
-- ============================================================================
-- 18. ALERT EVENTS
-- ============================================================================

CREATE TABLE alert_events (
                              id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                              alert_id      UUID NOT NULL
                                  REFERENCES alerts(id)
                                      ON DELETE CASCADE,

                              event_type    VARCHAR(40) NOT NULL,

                              actor         VARCHAR(150) NOT NULL,

                              detail        TEXT,

                              occurred_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_alert_events_timeline
    ON alert_events(
                    alert_id,
                    occurred_at
        );


-- ============================================================================
-- 19. ALERT VIEWS
-- ============================================================================

CREATE TABLE alert_views (
                             id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                             alert_id   UUID NOT NULL
                                 REFERENCES alerts(id)
                                     ON DELETE CASCADE,

                             viewed_by  UUID NOT NULL
                                 REFERENCES users(id),

                             viewed_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_alert_views_alert
    ON alert_views(
                   alert_id,
                   viewed_at
        );


-- ============================================================================
-- 20. CLASSIFICATION RESULTS
-- ============================================================================
--
-- Historique complet des prédictions ML.
-- ============================================================================

CREATE TABLE classification_results (
                                        id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                        alert_id       UUID NOT NULL
                                            REFERENCES alerts(id)
                                                ON DELETE CASCADE,

                                        severity       VARCHAR(20) NOT NULL
                                            CHECK (
                                                severity IN (
                                                             'INFO',
                                                             'MINOR',
                                                             'MAJOR',
                                                             'CRITICAL'
                                                    )
                                                ),

                                        confidence     NUMERIC(4,3) NOT NULL
                                            CHECK (
                                                confidence BETWEEN 0 AND 1
                                                ),

                                        model_version  VARCHAR(50) NOT NULL,

                                        used_fallback  BOOLEAN NOT NULL DEFAULT FALSE,

                                        top_features   JSONB,

                                        created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_classification_results_alert
    ON classification_results(alert_id);


-- ============================================================================
-- 21. CLASSIFICATION FEEDBACK
-- ============================================================================

CREATE TABLE classification_feedback (
                                         id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                         alert_id            UUID NOT NULL
                                             REFERENCES alerts(id)
                                                 ON DELETE CASCADE,

                                         original_severity   VARCHAR(20) NOT NULL
                                             CHECK (
                                                 original_severity IN (
                                                                       'INFO',
                                                                       'MINOR',
                                                                       'MAJOR',
                                                                       'CRITICAL'
                                                     )
                                                 ),

                                         corrected_severity  VARCHAR(20) NOT NULL
                                             CHECK (
                                                 corrected_severity IN (
                                                                        'INFO',
                                                                        'MINOR',
                                                                        'MAJOR',
                                                                        'CRITICAL'
                                                     )
                                                 ),

                                         corrected_by        UUID NOT NULL
                                             REFERENCES users(id),

                                         created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_classification_feedback_alert
    ON classification_feedback(alert_id);


-- ============================================================================
-- 22. SEED DATA - SKILLS
-- ============================================================================

INSERT INTO skills(name)
VALUES
    ('reseau'),
    ('base de donnees'),
    ('securite'),
    ('paie-finance');


-- ============================================================================
-- 23. SEED DATA - USERS
-- ============================================================================

INSERT INTO users (
    full_name,
    email,
    department_id,
    role
)
SELECT
    'K. Amrani',
    'k.amrani@omninetworks.local',
    id,
    'TECHNICIAN'
FROM departments
WHERE name = 'Finance';


INSERT INTO users (
    full_name,
    email,
    department_id,
    role
)
SELECT
    'A. Benali',
    'a.benali@omninetworks.local',
    id,
    'TECHNICIAN'
FROM departments
WHERE name = 'Finance';


INSERT INTO users (
    full_name,
    email,
    department_id,
    role
)
SELECT
    'S. Idrissi',
    's.idrissi@omninetworks.local',
    id,
    'TECHNICIAN'
FROM departments
WHERE name = 'RH';


INSERT INTO users (
    full_name,
    email,
    department_id,
    role
)
SELECT
    'M. Fassi',
    'm.fassi@omninetworks.local',
    id,
    'MANAGER'
FROM departments
WHERE name = 'Finance';


-- ============================================================================
-- 24. USER SKILLS
-- ============================================================================

INSERT INTO user_skills (
    user_id,
    skill_id
)
SELECT
    u.id,
    s.id
FROM users u
         CROSS JOIN skills s
WHERE
    u.full_name = 'K. Amrani'
  AND
    s.name = 'paie-finance';


-- ============================================================================
-- 25. METRIC RULES - IT
-- ============================================================================

INSERT INTO metric_rules (
    department_id,
    metric,
    operator,
    threshold,
    severity,
    weight
)
SELECT
    d.id,
    r.metric,
    r.operator,
    r.threshold,
    r.severity,
    r.weight
FROM departments d
         CROSS JOIN (
    VALUES
        ('cpu_usage',    '>', 95.0, 'CRITICAL', 1.0),
        ('cpu_usage',    '>', 80.0, 'MAJOR',    0.8),
        ('error_rate',   '>', 10.0, 'CRITICAL', 1.0),
        ('memory_usage', '>', 90.0, 'MAJOR',    0.7),
        ('disk_usage',   '>', 90.0, 'MAJOR',    0.6)
) AS r(metric, operator, threshold, severity, weight)
WHERE d.name = 'IT';


-- ============================================================================
-- 26. METRIC RULES - FINANCE
-- ============================================================================

INSERT INTO metric_rules (
    department_id,
    metric,
    operator,
    threshold,
    severity,
    weight
)
SELECT
    d.id,
    r.metric,
    r.operator,
    r.threshold,
    r.severity,
    r.weight
FROM departments d
         CROSS JOIN (
    VALUES
        ('fraud_score',          '>', 90.0,   'CRITICAL', 1.0),
        ('fraud_score',          '>', 70.0,   'MAJOR',    0.8),
        ('transaction_failure',  '>', 5.0,    'CRITICAL', 1.0),
        ('transaction_failure',  '>', 2.0,    'MAJOR',    0.7),
        ('latency_ms',           '>', 1000.0, 'MAJOR',    0.6)
) AS r(metric, operator, threshold, severity, weight)
WHERE d.name = 'Finance';


-- ============================================================================
-- 27. METRIC RULES - AGRICOLE
-- ============================================================================

INSERT INTO metric_rules (
    department_id,
    metric,
    operator,
    threshold,
    severity,
    weight
)
SELECT
    d.id,
    r.metric,
    r.operator,
    r.threshold,
    r.severity,
    r.weight
FROM departments d
         CROSS JOIN (
    VALUES
        ('soil_humidity',    '<', 15.0, 'CRITICAL', 1.0),
        ('soil_humidity',    '<', 25.0, 'MAJOR',    0.8),
        ('fertilizer_stock', '<', 10.0, 'MAJOR',    0.7),
        ('rainfall_mm',      '<', 20.0, 'MAJOR',    0.6)
) AS r(metric, operator, threshold, severity, weight)
WHERE d.name = 'Agricole';


-- ============================================================================
-- 28. METRIC RULES - SECURITE
-- ============================================================================

INSERT INTO metric_rules (
    department_id,
    metric,
    operator,
    threshold,
    severity,
    weight
)
SELECT
    d.id,
    r.metric,
    r.operator,
    r.threshold,
    r.severity,
    r.weight
FROM departments d
         CROSS JOIN (
    VALUES
        ('failed_attempts', '>', 50.0, 'CRITICAL', 1.0),
        ('failed_attempts', '>', 20.0, 'MAJOR',    0.8),
        ('flagged_ips',     '>', 5.0,  'CRITICAL', 0.9)
) AS r(metric, operator, threshold, severity, weight)
WHERE d.name = 'Securite';


-- ============================================================================
-- 29. METRIC RULES - RH
-- ============================================================================

INSERT INTO metric_rules (
    department_id,
    metric,
    operator,
    threshold,
    severity,
    weight
)
SELECT
    d.id,
    r.metric,
    r.operator,
    r.threshold,
    r.severity,
    r.weight
FROM departments d
         CROSS JOIN (
    VALUES
        ('anomaly_count', '>', 20.0, 'CRITICAL', 1.0),
        ('anomaly_count', '>', 10.0, 'MAJOR',    0.8),
        ('absent_rate',   '>', 15.0, 'MAJOR',    0.6)
) AS r(metric, operator, threshold, severity, weight)
WHERE d.name = 'RH';


-- ============================================================================
-- 30. METRIC RULES - MARITIME
-- ============================================================================

INSERT INTO metric_rules (
    department_id,
    metric,
    operator,
    threshold,
    severity,
    weight
)
SELECT
    d.id,
    r.metric,
    r.operator,
    r.threshold,
    r.severity,
    r.weight
FROM departments d
         CROSS JOIN (
    VALUES
        ('distance_km',   '<', 5.0, 'CRITICAL', 1.0),
        ('distance_km',   '<', 10.0, 'MAJOR',    0.8),
        ('wave_height_m', '>', 6.0, 'MAJOR',    0.7)
) AS r(metric, operator, threshold, severity, weight)
WHERE d.name = 'Maritime';


-- ============================================================================
-- 31. METRIC RULES - SANTE
-- ============================================================================

INSERT INTO metric_rules (
    department_id,
    metric,
    operator,
    threshold,
    severity,
    weight
)
SELECT
    d.id,
    r.metric,
    r.operator,
    r.threshold,
    r.severity,
    r.weight
FROM departments d
         CROSS JOIN (
    VALUES
        ('oxygen_saturation', '<', 85.0, 'CRITICAL', 1.0),
        ('oxygen_saturation', '<', 90.0, 'MAJOR',    0.8),
        ('oxygen_saturation', '<', 95.0, 'MINOR',    0.6)
) AS r(metric, operator, threshold, severity, weight)
WHERE d.name = 'Sante';


-- ============================================================================
-- 32. KEYWORD RULES - GENERIC
-- ============================================================================

INSERT INTO keyword_rules (
    keyword,
    score,
    department_id
)
VALUES
    ('critique',      0.900, NULL),
    ('critical',      1.000, NULL),
    ('panne',         0.700, NULL),
    ('inaccessible',  0.800, NULL),
    ('failure',       0.800, NULL),
    ('down',          0.800, NULL),
    ('unavailable',   0.800, NULL),
    ('urgent',        0.700, NULL),
    ('erreur',        0.500, NULL);


-- ============================================================================
-- 33. KEYWORD RULES - FINANCE
-- ============================================================================

INSERT INTO keyword_rules (
    keyword,
    score,
    department_id
)
SELECT
    'fraud',
    0.900,
    id
FROM departments
WHERE name = 'Finance';


INSERT INTO keyword_rules (
    keyword,
    score,
    department_id
)
SELECT
    'fraude',
    0.900,
    id
FROM departments
WHERE name = 'Finance';


-- ============================================================================
-- 34. KEYWORD RULES - SECURITE
-- ============================================================================

INSERT INTO keyword_rules (
    keyword,
    score,
    department_id
)
SELECT
    'intrusion',
    1.000,
    id
FROM departments
WHERE name = 'Securite';


INSERT INTO keyword_rules (
    keyword,
    score,
    department_id
)
SELECT
    'attaque',
    0.950,
    id
FROM departments
WHERE name = 'Securite';


-- ============================================================================
-- 35. KEYWORD RULES - MARITIME
-- ============================================================================

INSERT INTO keyword_rules (
    keyword,
    score,
    department_id
)
SELECT
    'naufrage',
    0.950,
    id
FROM departments
WHERE name = 'Maritime';


INSERT INTO keyword_rules (
    keyword,
    score,
    department_id
)
SELECT
    'drowning',
    1.000,
    id
FROM departments
WHERE name = 'Maritime';


-- ============================================================================
-- 36. KEYWORD RULES - AGRICOLE
-- ============================================================================

INSERT INTO keyword_rules (
    keyword,
    score,
    department_id
)
SELECT
    'sécheresse',
    0.900,
    id
FROM departments
WHERE name = 'Agricole';


INSERT INTO keyword_rules (
    keyword,
    score,
    department_id
)
SELECT
    'recolte compromisee',
    0.850,
    id
FROM departments
WHERE name = 'Agricole';


-- ============================================================================
-- 37. TEST SOURCE REFERENCE
-- ============================================================================
--
-- Le simulateur ne doit PAS utiliser "simulateur-test" comme source_id.
-- Il doit utiliser l'UUID de la source créée ci-dessous.
--
-- Pour récupérer l'UUID :
--
-- SELECT id, name FROM sources WHERE type = 'SIMULATOR';
--
-- ============================================================================


-- ============================================================================
-- FIN DU SCHEMA
-- ============================================================================