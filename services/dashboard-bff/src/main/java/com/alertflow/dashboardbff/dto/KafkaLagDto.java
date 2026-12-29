package com.alertflow.dashboardbff.dto;

import lombok.Builder;

@Builder
public record KafkaLagDto(
        String consumerGroup,
        String topic,
        long lag,
        boolean healthy,
        String errorMessage
) {
}
