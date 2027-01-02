package com.beedigital.product.event;

// Réponse de product-service à une commande, publiée dans le topic stock-events.
//  - reserved = true  : le stock a été réservé (décrémenté), la commande peut être confirmée
//  - reserved = false : la commande doit être rejetée, "reason" explique pourquoi
public record StockCheckedEvent(
        Long orderId,
        Long productId,
        int quantity,
        boolean reserved,
        String reason
) {
    public static StockCheckedEvent reserved(OrderCreatedEvent order) {
        return new StockCheckedEvent(order.orderId(), order.productId(), order.quantity(), true, null);
    }

    public static StockCheckedEvent rejected(OrderCreatedEvent order, String reason) {
        return new StockCheckedEvent(order.orderId(), order.productId(), order.quantity(), false, reason);
    }
}
