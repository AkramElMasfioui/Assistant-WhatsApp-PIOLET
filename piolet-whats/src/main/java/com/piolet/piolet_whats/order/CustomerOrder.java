
package com.piolet.piolet_whats.order;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "customer_orders",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_order_quote",
                        columnNames = "quote_id"
                )
        }
)
public class CustomerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quote_id", nullable = false, unique = true)
    private Quote quote;

    @Column(name = "product_code", nullable = false)
    private String productCode;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected CustomerOrder() {
    }

    public CustomerOrder(Quote quote) {
        this.quote = quote;
        this.productCode = quote.getProductCode();
        this.productName = quote.getProductName();
        this.quantity = quote.getQuantity();
        this.unitPrice = quote.getUnitPrice();
        this.totalPrice = quote.getTotalPrice();
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Quote getQuote() {
        return quote;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getProductName() {
        return productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
