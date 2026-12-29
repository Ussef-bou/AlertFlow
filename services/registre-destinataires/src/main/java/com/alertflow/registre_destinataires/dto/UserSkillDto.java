package com.alertflow.registre_destinataires.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSkillDto {

    private UUID userId;
    private UUID skillId;
    private String skillName;
}