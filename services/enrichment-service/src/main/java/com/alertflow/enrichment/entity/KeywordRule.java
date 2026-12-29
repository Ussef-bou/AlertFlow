package com.alertflow.enrichment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "keyword_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KeywordRule {

    @Id
    private UUID id;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(nullable = false)
    private String keyword;

    @Column(nullable = false)
    private BigDecimal score;

    @Column(nullable = false)
    private boolean active;
}