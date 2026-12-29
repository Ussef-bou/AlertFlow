package com.alertflow.classification_service_java.repository;

import com.alertflow.classification_service_java.entity.AlertEntity;
import org.springframework.data.jpa.repository.JpaRepository;  // ← AJOUTER CET IMPORT
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AlertRepository extends JpaRepository<AlertEntity, UUID> {
}