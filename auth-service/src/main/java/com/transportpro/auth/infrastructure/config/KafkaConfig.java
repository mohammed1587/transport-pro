package com.transportpro.auth.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public ProducerFactory<String, String> producerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,  bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,   StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.ACKS_CONFIG,       "all");
        props.put(ProducerConfig.RETRIES_CONFIG,    3);
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    public KafkaTemplate<String, String> kafkaTemplate(ProducerFactory<String, String> pf) {
        return new KafkaTemplate<>(pf);
    }

    // ── Création automatique des topics ──────────────────
    @Bean public NewTopic userCreatedTopic()       { return TopicBuilder.name("user.created").partitions(3).replicas(1).build(); }
    @Bean public NewTopic userLoggedInTopic()      { return TopicBuilder.name("user.logged_in").partitions(3).replicas(1).build(); }
    @Bean public NewTopic userBlockedTopic()       { return TopicBuilder.name("user.blocked").partitions(3).replicas(1).build(); }
    @Bean public NewTopic userDeletedTopic()       { return TopicBuilder.name("user.deleted").partitions(3).replicas(1).build(); }
    @Bean public NewTopic passwordChangedTopic()   { return TopicBuilder.name("user.password_changed").partitions(3).replicas(1).build(); }
    @Bean public NewTopic tokenRevokedTopic()      { return TopicBuilder.name("token.revoked").partitions(3).replicas(1).build(); }
}
