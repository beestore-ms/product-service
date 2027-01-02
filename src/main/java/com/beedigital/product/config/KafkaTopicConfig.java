package com.beedigital.product.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// product-service publie désormais dans stock-events : c'est lui qui crée ce topic
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic stockEventsTopic(@Value("${app.kafka.topic-stock}") String topicName) {
        return TopicBuilder.name(topicName)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
