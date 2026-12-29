package com.alertflow.registre_destinataires.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionRuleDto {

    private UUID id;

    @NotBlank(message = "La sévérité minimale est obligatoire")
    private String minSeverity;

    private String tier;

    @NotBlank(message = "Le canal est obligatoire")
    private String channel;

    @NotBlank(message = "Le type de cible est obligatoire")
    private String targetType;

    @NotNull(message = "L'ID de la cible est obligatoire")
    private UUID targetId;

    private Boolean active;

    private Instant createdAt;

    @NotNull(message = "L'ID du département est obligatoire")
    private UUID departmentId;

    private String departmentName;
}