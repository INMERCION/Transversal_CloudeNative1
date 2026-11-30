package cl.duoc.pedidos360_backend.service;

import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import cl.duoc.pedidos360_backend.dto.kafka.PedidoAnalyticsEvent;
import cl.duoc.pedidos360_backend.dto.kafka.PedidoStreamEvent;
import cl.duoc.pedidos360_backend.model.Pedido;

@Service
public class KafkaProducerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaProducerService.class);
    private static final String SOURCE = "pedidos360-backend";

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String eventsTopic;
    private final String analyticsTopic;

    public KafkaProducerService(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topics.events:pedidos.events.v1}") String eventsTopic,
            @Value("${app.kafka.topics.analytics:pedidos.analytics.v1}") String analyticsTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.eventsTopic = eventsTopic;
        this.analyticsTopic = analyticsTopic;
    }

    public void publicarCambioPedido(String eventType, Pedido pedido, Jwt jwt) {
        Instant occurredAt = Instant.now();
        String usuarioId = jwt != null ? jwt.getSubject() : null;
        String email = jwt != null ? jwt.getClaimAsString("email") : null;

        PedidoStreamEvent streamEvent = new PedidoStreamEvent(
                UUID.randomUUID().toString(),
                eventType,
                pedido.getId(),
                pedido.getCliente(),
                pedido.getProducto(),
                pedido.getCantidad(),
                pedido.getEstado().name(),
                usuarioId,
                email,
                occurredAt,
                SOURCE);

        PedidoAnalyticsEvent analyticsEvent = new PedidoAnalyticsEvent(
                UUID.randomUUID().toString(),
                eventType,
                pedido.getId(),
                pedido.getEstado().name(),
                pedido.getCantidad(),
                occurredAt,
                SOURCE);

        enviar(eventsTopic, pedido.getId().toString(), streamEvent);
        enviar(analyticsTopic, pedido.getId().toString(), analyticsEvent);
    }

    private void enviar(String topic, String key, Object event) {
        kafkaTemplate.send(topic, key, event)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("No se pudo publicar evento Kafka topic={} key={}", topic, key, error);
                        return;
                    }

                    var metadata = result.getRecordMetadata();
                    log.info(
                            "Evento Kafka publicado topic={} partition={} offset={} key={}",
                            metadata.topic(),
                            metadata.partition(),
                            metadata.offset(),
                            key);
                });
    }
}
