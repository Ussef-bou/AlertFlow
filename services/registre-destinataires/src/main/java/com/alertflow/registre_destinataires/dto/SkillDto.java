package com.alertflow.registre_destinataires.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillDto {

    private UUID id;

    @NotBlank(message = "Le nom de la compétence est obligatoire")
    private String name;
}