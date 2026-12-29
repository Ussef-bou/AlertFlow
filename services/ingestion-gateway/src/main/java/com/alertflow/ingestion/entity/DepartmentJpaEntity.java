package com.alertflow.ingestion.entity;

import jakarta.persistence.*;
import lombok.Getter;
import java.util.UUID;

@Entity
@Table(name = "departments")
@Getter
public class DepartmentJpaEntity {
    @Id
    private UUID id;
    private String name;
    private boolean active;
}