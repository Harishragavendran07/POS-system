package com.pos.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String sku;

    private String description;
    private double mrp;
    private double sellingPrice;
    private String brand;

    @Column(length = 500)
    private String image;

    private Long categoryId;
    private Long storeId;
    private LocalDateTime createdAt;
}
