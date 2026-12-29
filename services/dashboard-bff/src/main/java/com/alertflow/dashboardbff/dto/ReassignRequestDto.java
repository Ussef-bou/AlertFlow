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
public class ReassignRequestDto {
    private UUID targetUserId;
    private String targetUserName;
    private UUID operatorId;
    private String operatorName;
    private String reason;
}
