package com.beedigital.product.messaging;

import com.beedigital.product.event.OrderCreatedEvent;
import com.beedigital.product.event.StockCheckedEvent;
import com.beedigital.product.service.StockService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// Consumer Kafka : écoute le topic order-events
@Component
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final StockService stockService;
    private final StockEventPublisher publisher;

    public OrderEventListener(StockService stockService, StockEventPublisher publisher) {
        this.stockService = stockService;
        this.publisher = publisher;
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

        // Saga : 1) réserver le stock (transaction locale dans product_db)
        StockCheckedEvent result = stockService.reserve(event);
        log.info("Commande #{} -> {}", event.orderId(),
                result.reserved() ? "STOCK RÉSERVÉ" : "REJETÉE (" + result.reason() + ")");

        //       2) répondre à order-service via le topic stock-events
        publisher.publish(result);
    }
}
