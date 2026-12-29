package com.alertflow.registre_destinataires.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentDto {

    private UUID id;

    @NotBlank(message = "Le nom du département est obligatoire")
    private String name;

    @NotNull(message = "Le poids par défaut est obligatoire")
    private Double defaultWeight;
}