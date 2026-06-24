package com.ticngo.ticngo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "pricing_categories")
public class PricingCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "Le prix de base est obligatoire")
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal basePrice;

    @Column(nullable = false)
    private Integer discountPercent = 0;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal finalPrice;
}
