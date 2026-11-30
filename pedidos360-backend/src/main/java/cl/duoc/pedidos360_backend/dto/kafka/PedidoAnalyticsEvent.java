package cl.duoc.pedidos360_backend.dto.kafka;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoAnalyticsEvent(
        @NotBlank String eventId,
        @NotBlank String eventType,
        @NotNull @Positive Long pedidoId,
        @NotBlank String estado,
        @NotNull @Positive Integer cantidad,
        @NotNull Instant occurredAt,
        @NotBlank String source) {
}
