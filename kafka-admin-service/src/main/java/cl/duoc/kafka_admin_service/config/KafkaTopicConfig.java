package cl.duoc.kafka_admin_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String PEDIDOS_EVENTS_TOPIC = "pedidos.events.v1";
    public static final String PEDIDOS_ANALYTICS_TOPIC = "pedidos.analytics.v1";
    public static final String PEDIDOS_EVENTS_DLT_TOPIC = "pedidos.events.v1.DLT";
    public static final String PEDIDOS_ANALYTICS_DLT_TOPIC = "pedidos.analytics.v1.DLT";

    // Eventos de negocio: se conservan 7 días
    @Bean
    public NewTopic pedidosEventsTopic() {
        return TopicBuilder.name(PEDIDOS_EVENTS_TOPIC)
            .partitions(3)
            .replicas(3)
            .config(TopicConfig.RETENTION_MS_CONFIG, "604800000")
            .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
            .build();
    }

    // Analítica: se conserva 30 días
    @Bean
    public NewTopic pedidosAnalyticsTopic() {
        return TopicBuilder.name(PEDIDOS_ANALYTICS_TOPIC)
            .partitions(3)
            .replicas(3)
            .config(TopicConfig.RETENTION_MS_CONFIG, "2592000000")
            .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
            .build();
    }

    @Bean
    public NewTopic pedidosEventsDltTopic() {
        return dltTopic(PEDIDOS_EVENTS_DLT_TOPIC);
    }

    @Bean
    public NewTopic pedidosAnalyticsDltTopic() {
        return dltTopic(PEDIDOS_ANALYTICS_DLT_TOPIC);
    }

    private NewTopic dltTopic(String name) {
        return TopicBuilder.name(name)
            .partitions(3)
            .replicas(3)
            .config(TopicConfig.RETENTION_MS_CONFIG, "1209600000")
            .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
            .build();
    }
}
