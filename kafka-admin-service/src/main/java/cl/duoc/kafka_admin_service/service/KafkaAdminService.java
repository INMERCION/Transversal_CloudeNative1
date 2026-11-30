package cl.duoc.kafka_admin_service.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.apache.kafka.clients.admin.AlterConfigOp;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.Config;
import org.apache.kafka.clients.admin.ConfigEntry;
import org.apache.kafka.clients.admin.GroupListing;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.admin.TopicDescription;
import org.apache.kafka.common.config.ConfigResource;
import org.apache.kafka.common.config.TopicConfig;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.http.HttpStatus;

import cl.duoc.kafka_admin_service.dto.CreateTopicRequest;
import cl.duoc.kafka_admin_service.dto.TopicDetailsResponse;
import cl.duoc.kafka_admin_service.dto.UpdateTopicConfigRequest;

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

    public TopicDetailsResponse obtenerTopic(String name) {
        try {
            TopicDescription description = adminClient
                .describeTopics(List.of(name))
                .allTopicNames()
                .get(15, TimeUnit.SECONDS)
                .get(name);

            ConfigResource resource = new ConfigResource(
                ConfigResource.Type.TOPIC,
                name
            );

            Config config = adminClient
                .describeConfigs(List.of(resource))
                .all()
                .get(15, TimeUnit.SECONDS)
                .get(resource);

            Map<String, String> selectedConfigs = new LinkedHashMap<>();
            addConfig(config, selectedConfigs, TopicConfig.RETENTION_MS_CONFIG);
            addConfig(config, selectedConfigs, TopicConfig.CLEANUP_POLICY_CONFIG);
            addConfig(config, selectedConfigs, TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG);

            short replicationFactor = description.partitions().isEmpty()
                ? 0
                : (short) description.partitions().get(0).replicas().size();

            return new TopicDetailsResponse(
                name,
                description.partitions().size(),
                replicationFactor,
                selectedConfigs
            );

        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No fue posible obtener el topico: " + name
            );
        }
    }

    public void actualizarConfig(String name, UpdateTopicConfigRequest request) {
        List<AlterConfigOp> operations = new ArrayList<>();

        if (request.retentionMs() != null) {
            operations.add(new AlterConfigOp(
                new ConfigEntry(
                    TopicConfig.RETENTION_MS_CONFIG,
                    request.retentionMs().toString()
                ),
                AlterConfigOp.OpType.SET
            ));
        }

        if (request.cleanupPolicy() != null && !request.cleanupPolicy().isBlank()) {
            operations.add(new AlterConfigOp(
                new ConfigEntry(
                    TopicConfig.CLEANUP_POLICY_CONFIG,
                    request.cleanupPolicy()
                ),
                AlterConfigOp.OpType.SET
            ));
        }

        if (operations.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debe indicar retentionMs o cleanupPolicy"
            );
        }

        try {
            ConfigResource resource = new ConfigResource(
                ConfigResource.Type.TOPIC,
                name
            );

            adminClient.incrementalAlterConfigs(
                Map.of(resource, operations)
            ).all().get(15, TimeUnit.SECONDS);

        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "No fue posible actualizar el topico: " + name
            );
        }
    }

    public List<String> listarConsumerGroups() {
        try {
            return adminClient.listGroups()
                .all()
                .get(15, TimeUnit.SECONDS)
                .stream()
                .map(GroupListing::groupId)
                .sorted()
                .toList();

        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "No fue posible listar los consumer groups"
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

    private void addConfig(
            Config config,
            Map<String, String> selectedConfigs,
            String key) {
        ConfigEntry entry = config.get(key);
        if (entry != null && entry.value() != null) {
            selectedConfigs.put(key, entry.value());
        }
    }
}
