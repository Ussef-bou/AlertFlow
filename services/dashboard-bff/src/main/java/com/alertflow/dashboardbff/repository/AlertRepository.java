package com.alertflow.dashboardbff.repository;

import com.alertflow.dashboardbff.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AlertRepository extends JpaRepository<Alert, UUID>, JpaSpecificationExecutor<Alert> {

    long countBySeverity(String severity);

    long countByStatusIn(List<String> statuses);

    /**
     * Alerts currently breaching their SLA: not yet resolved/closed, an SLA duration was
     * set (i.e. a tier was decided), and the first assignment attempt is older than
     * (assigned_at + sla_duration_seconds). See AlertQueryService for the rationale on
     * using the FIRST assignment as the SLA start instant (Option A - no alert_events
     * table needed, reconstructed purely from existing tables).
     */
    @Query(value = """
            SELECT a.* FROM alerts a
            JOIN (
                SELECT alert_id, MIN(assigned_at) AS first_assigned_at
                FROM alert_assignments
                GROUP BY alert_id
            ) fa ON fa.alert_id = a.id
            WHERE a.sla_duration_seconds IS NOT NULL
              AND a.status NOT IN ('RESOLVED', 'CLOSED', 'REJECTED', 'DUPLICATE_MERGED')
              AND fa.first_assigned_at + (a.sla_duration_seconds || ' seconds')::interval < now()
            """, nativeQuery = true)
    List<Alert> findSlaBreached();

    /**
     * Alerts that are still unassigned (no user, no automation) AND for which at least
     * one assignment attempt was skipped for lack of an available on-call recipient,
     * and which are not already terminal.
     */
    @Query(value = """
            SELECT DISTINCT a.* FROM alerts a
            JOIN alert_assignments aa ON aa.alert_id = a.id
            WHERE a.assigned_user_id IS NULL
              AND a.assigned_automation_id IS NULL
              AND aa.outcome = 'SKIPPED_UNAVAILABLE'
              AND a.status NOT IN ('RESOLVED', 'CLOSED', 'REJECTED', 'DUPLICATE_MERGED')
            ORDER BY a.received_at DESC
            """, nativeQuery = true)
    List<Alert> findUnassigned();

    @Query(value = """
            SELECT COUNT(DISTINCT a.id) FROM alerts a
            JOIN alert_assignments aa ON aa.alert_id = a.id
            WHERE a.assigned_user_id IS NULL
              AND a.assigned_automation_id IS NULL
              AND aa.outcome = 'SKIPPED_UNAVAILABLE'
              AND a.status NOT IN ('RESOLVED', 'CLOSED', 'REJECTED', 'DUPLICATE_MERGED')
            """, nativeQuery = true)
    long countUnassigned();

    @Query(value = """
            SELECT d.name AS department_name, COUNT(*) AS alert_count
            FROM alerts a
            JOIN departments d ON d.id = a.department_id
            GROUP BY d.name
            ORDER BY alert_count DESC
            """, nativeQuery = true)
    List<DepartmentCountProjection> countByDepartment();

    interface DepartmentCountProjection {
        String getDepartmentName();
        Long getAlertCount();
    }
}
