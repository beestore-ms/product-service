package com.beedigital.product.service;

import com.beedigital.product.entity.Product;
import com.beedigital.product.event.OrderCreatedEvent;
import com.beedigital.product.event.StockCheckedEvent;
import com.beedigital.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

// Étape "stock" de la saga : réserver le stock d'une commande, ou la refuser
@Service
public class StockService {

    private final ProductRepository repository;

    public StockService(ProductRepository repository) {
        this.repository = repository;
    }

    // @Transactional : la lecture du stock et sa mise à jour forment un tout dans product_db
    @Transactional
    public StockCheckedEvent reserve(OrderCreatedEvent order) {
        Optional<Product> found = repository.findById(order.productId());

        // Cas 1 : le produit n'existe pas (ou a été supprimé entre-temps)
        if (found.isEmpty()) {
            return StockCheckedEvent.rejected(order, "Produit " + order.productId() + " introuvable");
        }

        Product product = found.get();

        // Cas 2 : stock insuffisant -> rien n'est modifié
        if (product.getStock() < order.quantity()) {
            return StockCheckedEvent.rejected(order,
                    "Stock insuffisant : " + product.getStock() + " disponible(s), " + order.quantity() + " demandé(s)");
        }

        // Cas 3 : stock suffisant -> on le décrémente (la modification est enregistrée en fin de transaction)
        product.setStock(product.getStock() - order.quantity());
        return StockCheckedEvent.reserved(order);
    }
}
