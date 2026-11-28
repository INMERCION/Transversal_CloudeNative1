
package cl.duoc.kafka_admin_service.config;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaAdminConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean(destroyMethod = "close")
    public AdminClient kafkaAdminClient() {

        Map<String, Object> properties = new HashMap<>();

        // Direcciones de los tres brokers locales
        properties.put(
            AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG,
            bootstrapServers
        );

        // Tiempo máximo de espera de las operaciones
        properties.put(
            AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG,
            10000
        );

        properties.put(
            AdminClientConfig.DEFAULT_API_TIMEOUT_MS_CONFIG,
            15000
        );

        return AdminClient.create(properties);
    }
}
