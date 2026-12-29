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
public class AutomationDto {

    private UUID id;

    @NotBlank(message = "Le nom de l'automate est obligatoire")
    private String name;

    @NotBlank(message = "L'URL du webhook est obligatoire")
    private String webhookUrl;

    private Boolean active;

    private Instant createdAt;

    @NotNull(message = "L'ID du département est obligatoire")
    private UUID departmentId;

    private String departmentName;
}