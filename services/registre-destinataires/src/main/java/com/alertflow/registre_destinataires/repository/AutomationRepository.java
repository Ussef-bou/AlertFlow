package com.alertflow.registre_destinataires.repository;

import com.alertflow.registre_destinataires.entity.Automation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AutomationRepository extends JpaRepository<Automation, UUID> {

    List<Automation> findByDepartmentId(UUID departmentId);

    List<Automation> findByActiveTrue();
}