package com.alertflow.ingestion.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.util.UUID;

@Entity
@Table(name = "sources")
@Getter
public class SourceJpaEntity {

    @Id
    private UUID id;

    private String type;

    private boolean active;

    protected SourceJpaEntity() {}
}