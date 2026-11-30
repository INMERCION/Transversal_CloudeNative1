package cl.duoc.pedidos360_backend.dto.kafka;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoStreamEvent(
        @NotBlank String eventId,
        @NotBlank String eventType,
        @NotNull @Positive Long pedidoId,
        @NotBlank String cliente,
        @NotBlank String producto,
        @NotNull @Positive Integer cantidad,
        @NotBlank String estado,
        String usuarioId,
        String email,
        @NotNull Instant occurredAt,
        @NotBlank String source) {
}
