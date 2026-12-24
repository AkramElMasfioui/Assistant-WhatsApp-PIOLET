package com.piolet.piolet_whats.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "unit_area", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitArea;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private Integer stock;

    protected Product() {
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getUnitArea() {
        return unitArea;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public Integer getStock() {
        return stock;
    }

    public void decreaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "La quantité doit être supérieure à zéro."
            );
        }

        if (quantity > this.stock) {
            throw new IllegalArgumentException(
                    "Stock insuffisant pour " + this.code
            );
        }

        this.stock -= quantity;
    }

}