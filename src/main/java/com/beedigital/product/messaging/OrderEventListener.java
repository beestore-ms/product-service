package com.beedigital.product.messaging;

import com.beedigital.product.event.OrderCreatedEvent;
import com.beedigital.product.repository.ProductRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// Consumer Kafka : écoute le topic order-events
@Component
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final ProductRepository productRepository;

    public OrderEventListener(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Méthode appelée automatiquement par Spring à chaque nouveau message du topic
    @KafkaListener(topics = "${app.kafka.topic-orders}", groupId = "product-service")
    public void onOrderCreated(ConsumerRecord<String, OrderCreatedEvent> record) {
        OrderCreatedEvent event = record.value();

        // Informations techniques : où se trouve le message dans Kafka
        log.info("Message reçu -> topic={} partition={} offset={} key={}",
                record.topic(), record.partition(), record.offset(), record.key());

        // Contenu métier de l'événement
        log.info("Commande #{} : client={}, produit={}, quantité={}",
                event.orderId(), event.customerName(), event.productId(), event.quantity());

        // TP1 : on vérifie seulement le stock, sans le modifier (la mise à jour se fera au TP3)
        productRepository.findById(event.productId()).ifPresentOrElse(
                p -> log.info("Produit '{}' : stock actuel={}, demandé={} -> {}",
                        p.getName(), p.getStock(), event.quantity(),
                        p.getStock() >= event.quantity() ? "STOCK SUFFISANT" : "STOCK INSUFFISANT"),
                () -> log.warn("Produit {} inexistant dans le catalogue", event.productId())
        );
    }
}
