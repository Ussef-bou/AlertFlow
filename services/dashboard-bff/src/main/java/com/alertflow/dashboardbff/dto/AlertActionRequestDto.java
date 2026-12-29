package com.alertflow.dashboardbff.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertActionRequestDto {
    private UUID operatorId;
    private String operatorName;
    private String note;
}
