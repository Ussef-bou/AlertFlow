package com.alertflow.dashboardbff.service;

import com.alertflow.dashboardbff.config.KafkaMonitoringProperties;
import com.alertflow.dashboardbff.dto.KafkaLagDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.ListConsumerGroupOffsetsResult;
import org.apache.kafka.clients.admin.OffsetSpec;
import org.apache.kafka.common.TopicPartition;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Reports Kafka consumer lag per (consumer-group, topic) pair configured in
 * alertflow.kafka-monitoring.pairs. This mirrors the "Kafka Status" table in the
 * dashboard mockup: lag = 0 across the board is the visual proof that AlertFlow's
 * pipeline is keeping up in real time.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaMonitoringService {

    private static final long ADMIN_TIMEOUT_SECONDS = 5;

    private final AdminClient adminClient;
    private final KafkaMonitoringProperties properties;

    public List<KafkaLagDto> getLagReport() {
        return properties.getPairs().stream()
                .map(pair -> computeLag(pair.getConsumerGroup(), pair.getTopic()))
                .toList();
    }

    private KafkaLagDto computeLag(String consumerGroup, String topic) {
        try {
            ListConsumerGroupOffsetsResult offsetsResult = adminClient.listConsumerGroupOffsets(consumerGroup);
            Map<TopicPartition, org.apache.kafka.clients.consumer.OffsetAndMetadata> committedOffsets =
                    offsetsResult.partitionsToOffsetAndMetadata().get(ADMIN_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            List<TopicPartition> partitions = committedOffsets.keySet().stream()
                    .filter(tp -> tp.topic().equals(topic))
                    .toList();

            if (partitions.isEmpty()) {
                return KafkaLagDto.builder()
                        .consumerGroup(consumerGroup)
                        .topic(topic)
                        .lag(0)
                        .healthy(false)
                        .errorMessage("No committed offsets found for this consumer group/topic - has it consumed anything yet?")
                        .build();
            }

            Map<TopicPartition, OffsetSpec> latestSpecs = new HashMap<>();
            partitions.forEach(tp -> latestSpecs.put(tp, OffsetSpec.latest()));

            Map<TopicPartition, org.apache.kafka.clients.admin.ListOffsetsResult.ListOffsetsResultInfo> endOffsets =
                    adminClient.listOffsets(latestSpecs).all().get(ADMIN_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            long totalLag = 0;
            for (TopicPartition tp : partitions) {
                long committed = committedOffsets.get(tp).offset();
                long end = endOffsets.get(tp).offset();
                totalLag += Math.max(end - committed, 0);
            }

            return KafkaLagDto.builder()
                    .consumerGroup(consumerGroup)
                    .topic(topic)
                    .lag(totalLag)
                    .healthy(totalLag == 0)
                    .errorMessage(null)
                    .build();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return errorDto(consumerGroup, topic, e);
        } catch (ExecutionException | TimeoutException e) {
            log.warn("Could not fetch Kafka lag for group={} topic={}: {}", consumerGroup, topic, e.getMessage());
            return errorDto(consumerGroup, topic, e);
        }
    }

    private KafkaLagDto errorDto(String consumerGroup, String topic, Exception e) {
        return KafkaLagDto.builder()
                .consumerGroup(consumerGroup)
                .topic(topic)
                .lag(-1)
                .healthy(false)
                .errorMessage(e.getMessage())
                .build();
    }
}
