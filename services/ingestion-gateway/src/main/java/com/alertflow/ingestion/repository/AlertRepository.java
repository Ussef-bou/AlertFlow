package com.alertflow.ingestion.repository;

import com.alertflow.ingestion.entity.AlertEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AlertRepository extends JpaRepository<AlertEntity, UUID> {
}