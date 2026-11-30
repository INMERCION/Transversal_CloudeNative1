package cl.duoc.kafka_admin_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

public record UpdateTopicConfigRequest(
        @Min(value = 60000, message = "La retencion minima es 60000 ms")
        Long retentionMs,

        @Pattern(
            regexp = "^(delete|compact|delete,compact|compact,delete)$",
            message = "cleanupPolicy debe ser delete, compact o una combinacion de ambos")
        String cleanupPolicy) {
}
