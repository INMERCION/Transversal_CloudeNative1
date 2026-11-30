package cl.duoc.auditoria_service.messaging;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duoc.auditoria_service.dto.kafka.PedidoAnalyticsEvent;
import cl.duoc.auditoria_service.dto.kafka.PedidoStreamEvent;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

@ExtendWith(MockitoExtension.class)
class KafkaEventConsumerTest {

    @Mock
    private KafkaEventProcessingService processingService;

    private KafkaEventConsumer consumer;

    @BeforeEach
    void setUp() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        consumer = new KafkaEventConsumer(processingService, validator);
    }

    @Test
    void procesaEventoDePedidoValido() {
        PedidoStreamEvent event = new PedidoStreamEvent(
                "event-1",
                "PEDIDO_CREADO",
                10L,
                "Ana",
                "Notebook",
                2,
                "EN_PREPARACION",
                "usuario-1",
                "ana@example.com",
                Instant.now(),
                "pedidos360-backend");

        consumer.consumirPedido(event);

        verify(processingService).procesarPedido(event);
    }

    @Test
    void procesaEventoAnaliticoValido() {
        PedidoAnalyticsEvent event = new PedidoAnalyticsEvent(
                "event-2",
                "PEDIDO_CREADO",
                10L,
                "EN_PREPARACION",
                2,
                Instant.now(),
                "pedidos360-backend");

        consumer.consumirAnalytics(event);

        verify(processingService).procesarAnalytics(event);
    }

    @Test
    void rechazaPayloadInvalido() {
        PedidoAnalyticsEvent event = new PedidoAnalyticsEvent(
                "",
                "PEDIDO_CREADO",
                10L,
                "EN_PREPARACION",
                2,
                Instant.now(),
                "pedidos360-backend");

        assertThrows(
                ConstraintViolationException.class,
                () -> consumer.consumirAnalytics(event));
    }
}
