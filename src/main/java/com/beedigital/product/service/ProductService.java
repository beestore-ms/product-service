package com.beedigital.product.service;

import com.beedigital.product.entity.Product;
import com.beedigital.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

// Logique métier du catalogue (CRUD repris du monolithe)
@Service
public class ProductService {

    private final ProductRepository repository;

    // Injection par constructeur (recommandée) : la dépendance est obligatoire et testable
    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product findById(Long id) {
        // 404 si le produit n'existe pas
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Produit " + id + " introuvable"));
    }

    public Product create(Product product) {
        product.setId(null);                       // l'id est généré par la base
        return repository.save(product);
    }

    public Product update(Long id, Product data) {
        Product existing = findById(id);
        existing.setName(data.getName());
        existing.setDescription(data.getDescription());
        existing.setPrice(data.getPrice());
        existing.setStock(data.getStock());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
