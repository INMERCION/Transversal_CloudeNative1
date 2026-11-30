package cl.duoc.kafka_admin_service.dto;

import java.util.Map;

public record TopicDetailsResponse(
        String name,
        int partitions,
        short replicationFactor,
        Map<String, String> configs) {
}
