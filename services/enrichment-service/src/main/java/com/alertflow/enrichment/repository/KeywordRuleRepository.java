package com.alertflow.enrichment.repository;

import com.alertflow.enrichment.entity.KeywordRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface KeywordRuleRepository extends JpaRepository<KeywordRule, UUID> {

    @Query("SELECT k FROM KeywordRule k WHERE (k.departmentId = :departmentId OR k.departmentId IS NULL) AND k.active = true")
    List<KeywordRule> findActiveByDepartment(@Param("departmentId") UUID departmentId);
}