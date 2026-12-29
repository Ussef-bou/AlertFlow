package com.alertflow.registre_destinataires.dto;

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
public class OnCallDto {

    private UUID id;

    @NotNull(message = "Le niveau d'escalade est obligatoire")
    private Integer escalationLevel;

    @NotNull(message = "La date de début est obligatoire")
    private Instant startsAt;

    @NotNull(message = "La date de fin est obligatoire")
    private Instant endsAt;

    private Instant createdAt;

    @NotNull(message = "L'ID de l'utilisateur est obligatoire")
    private UUID userId;

    private String userFullName;

    @NotNull(message = "L'ID du département est obligatoire")
    private UUID departmentId;

    private String departmentName;
}