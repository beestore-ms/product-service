package com.beedigital.product.messaging;

import com.beedigital.product.event.StockCheckedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

// Producer Kafka : renvoie le résultat de la vérification du stock à order-service
@Component
public class StockEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(StockEventPublisher.class);

    private final KafkaTemplate<String, StockCheckedEvent> kafkaTemplate;
    private final String topic;

    public StockEventPublisher(KafkaTemplate<String, StockCheckedEvent> kafkaTemplate,
                               @Value("${app.kafka.topic-stock}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(StockCheckedEvent event) {
        // Même clé que l'événement de commande : l'id de la commande
        String key = String.valueOf(event.orderId());
        kafkaTemplate.send(topic, key, event).whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Réponse publiée -> topic={} commande #{} reserved={}",
                        topic, event.orderId(), event.reserved());
            } else {
                log.error("Échec de publication de la réponse pour la commande {}", key, ex);
            }
        });
    }
}
