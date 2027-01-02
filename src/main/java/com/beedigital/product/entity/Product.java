package com.beedigital.product.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Entité reprise du monolithe BeeStore : elle appartient désormais
// uniquement au product-service (aucun autre service n'accède à cette table)
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Limites de taille : un texte de plusieurs Mo ne doit jamais atteindre la base
    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères.")
    @Column(length = 100, nullable = false)
    private String name;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères.")
    @Column(length = 500)
    private String description;

    @Min(value = 0, message = "Le prix ne peut pas être négatif.")
    private double price;

    @Min(value = 0, message = "Le stock ne peut pas être négatif.")
    private int stock;              // quantité disponible : décrémentée à chaque commande confirmée (saga)

    public Product() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}
