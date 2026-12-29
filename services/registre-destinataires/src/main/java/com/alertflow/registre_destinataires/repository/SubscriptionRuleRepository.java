package com.alertflow.registre_destinataires.repository;

import com.alertflow.registre_destinataires.entity.SubscriptionRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SubscriptionRuleRepository extends JpaRepository<SubscriptionRule, UUID> {

    List<SubscriptionRule> findByDepartmentId(UUID departmentId);

    List<SubscriptionRule> findByActiveTrue();

    @Query("SELECT s FROM SubscriptionRule s WHERE s.department.id = :departmentId AND s.minSeverity IN :severities AND s.active = true")
    List<SubscriptionRule> findActiveRulesByDepartmentAndSeverities(
            @Param("departmentId") UUID departmentId,
            @Param("severities") List<String> severities
    );

    @Query("SELECT s FROM SubscriptionRule s WHERE s.department.id = :departmentId AND s.tier = :tier AND s.active = true")
    List<SubscriptionRule> findActiveRulesByDepartmentAndTier(
            @Param("departmentId") UUID departmentId,
            @Param("tier") String tier
    );
}