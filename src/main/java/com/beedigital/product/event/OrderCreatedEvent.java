package com.beedigital.product.event;

import java.time.LocalDateTime;

// Copie locale du "contrat" de l'événement publié par order-service.
// Chaque service possède sa propre classe : pas de code partagé entre microservices.
// Les noms des champs doivent correspondre exactement au JSON reçu.
public record OrderCreatedEvent(
        Long orderId,
        Long productId,
        int quantity,
        String customerName,
        LocalDateTime createdAt
) {
}
