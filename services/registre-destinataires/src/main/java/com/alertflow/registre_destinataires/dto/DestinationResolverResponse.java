package com.alertflow.registre_destinataires.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DestinationResolverResponse {

    private UUID userId;
    private String userFullName;
    private String userEmail;
    private List<UUID> availableUserIds;
}