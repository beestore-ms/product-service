package com.beedigital.product.repository;

import com.beedigital.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data génère automatiquement les opérations CRUD (save, findById, findAll, deleteById...)
public interface ProductRepository extends JpaRepository<Product, Long> {
}
