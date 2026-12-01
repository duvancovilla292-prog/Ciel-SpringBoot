package edu.jhcp.springboot.commerce.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private boolean available;

    // Muchos productos pertenecen a una categoría: N:1 desde este lado.
    // EAGER es el valor predeterminado de ManyToOne, aquí explícito para la introducción.
    // Carga la categoría para mostrarla en JSON; no es una regla universal de rendimiento.
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    protected Product() {
        // Constructor para JPA, no para inyección de dependencias.
    }

    public Product(String name, BigDecimal price, boolean available, Category category) {
        this.name = name;
        this.price = price;
        this.available = available;
        this.category = category;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public Category getCategory() { return category; }
}
