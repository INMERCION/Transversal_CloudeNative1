package cl.duoc.auditoria_service.messaging;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import cl.duoc.auditoria_service.dto.kafka.PedidoAnalyticsEvent;
import cl.duoc.auditoria_service.dto.kafka.PedidoStreamEvent;

@Service
public class KafkaEventProcessingService {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventProcessingService.class);

    private final ConcurrentHashMap<String, LongAdder> eventsByType = new ConcurrentHashMap<>();
    private final LongAdder processedUnits = new LongAdder();

    public void procesarPedido(PedidoStreamEvent event) {
        eventsByType.computeIfAbsent(event.eventType(), ignored -> new LongAdder()).increment();

        log.info(
                "Pedido procesado desde Kafka eventId={} type={} pedidoId={} estado={} source={}",
                event.eventId(),
                event.eventType(),
                event.pedidoId(),
                event.estado(),
                event.source());
    }

    public void procesarAnalytics(PedidoAnalyticsEvent event) {
        processedUnits.add(event.cantidad());

        log.info(
                "Analitica procesada desde Kafka eventId={} pedidoId={} cantidad={} totalUnidades={}",
                event.eventId(),
                event.pedidoId(),
                event.cantidad(),
                processedUnits.sum());
    }
}
