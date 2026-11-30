package cl.duoc.auditoria_service.messaging;

import java.util.Set;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import cl.duoc.auditoria_service.dto.kafka.PedidoAnalyticsEvent;
import cl.duoc.auditoria_service.dto.kafka.PedidoStreamEvent;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;

@Component
public class KafkaEventConsumer {

    private final KafkaEventProcessingService processingService;
    private final Validator validator;

    public KafkaEventConsumer(
            KafkaEventProcessingService processingService,
            Validator validator) {
        this.processingService = processingService;
        this.validator = validator;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.events:pedidos.events.v1}",
            groupId = "${app.kafka.groups.events:auditoria-pedidos-v1}")
    public void consumirPedido(PedidoStreamEvent event) {
        validar(event);
        processingService.procesarPedido(event);
    }

    @KafkaListener(
            topics = "${app.kafka.topics.analytics:pedidos.analytics.v1}",
            groupId = "${app.kafka.groups.analytics:auditoria-analytics-v1}")
    public void consumirAnalytics(PedidoAnalyticsEvent event) {
        validar(event);
        processingService.procesarAnalytics(event);
    }

    private <T> void validar(T event) {
        Set<ConstraintViolation<T>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException("Evento Kafka invalido", violations);
        }
    }
}
