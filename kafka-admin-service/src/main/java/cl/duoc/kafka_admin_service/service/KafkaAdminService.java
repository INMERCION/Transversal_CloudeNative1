
package cl.duoc.kafka_admin_service.service;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.http.HttpStatus;

import cl.duoc.kafka_admin_service.dto.CreateTopicRequest;

@Service
public class KafkaAdminService {

    private final AdminClient adminClient;

    @Value("${app.kafka.max-brokers:3}")
    private int maxBrokers;

    public KafkaAdminService(AdminClient adminClient) {
        this.adminClient = adminClient;
    }

    // ==========================================
    // CREAR TOPICO
    // ==========================================
    public void crearTopic(CreateTopicRequest request) {

        if (request.replicas() > maxBrokers) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El factor de replicacion supera los brokers disponibles"
            );
        }

        try {

            NewTopic topic = new NewTopic(
                request.name(),
                request.partitions(),
                request.replicas()
            );

            adminClient.createTopics(
                List.of(topic)
            ).all().get(15, TimeUnit.SECONDS);

        } catch (Exception e) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No fue posible crear el topico: " + e.getMessage()
            );
        }
    }

    // ==========================================
    // LISTAR TOPICOS
    // ==========================================
    public List<String> listarTopics() {

        try {

            return adminClient.listTopics()
                .names()
                .get(15, TimeUnit.SECONDS)
                .stream()
                .sorted()
                .toList();

        } catch (Exception e) {

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "No fue posible listar los topicos Kafka"
            );
        }
    }

    // ==========================================
    // ELIMINAR TOPICO
    // ==========================================
    public void eliminarTopic(String name) {

        try {

            adminClient.deleteTopics(
                List.of(name)
            ).all().get(15, TimeUnit.SECONDS);

        } catch (Exception e) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No fue posible eliminar el topico: " + name
            );
        }
    }
}
