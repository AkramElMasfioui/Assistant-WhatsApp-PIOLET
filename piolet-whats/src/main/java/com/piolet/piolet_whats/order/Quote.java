
package com.piolet.piolet_whats.order;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "quotes",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_quote_conversation_number",
                        columnNames = {"conversation_id", "quote_number"}
                )
        }
)
public class Quote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @Column(name = "quote_number", nullable = false)
    private Integer quoteNumber;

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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QuoteStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected Quote() {
    }

    public Quote(
            Conversation conversation,
            Integer quoteNumber,
            Product product,
            Integer quantity,
            BigDecimal totalPrice
    ) {
        this.conversation = conversation;
        this.quoteNumber = quoteNumber;
        this.productCode = product.getCode();
        this.productName = product.getName();
        this.quantity = quantity;
        this.unitPrice = product.getUnitPrice();
        this.totalPrice = totalPrice;
        this.status = QuoteStatus.ACTIF;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Conversation getConversation() { return conversation; }
    public Integer getQuoteNumber() { return quoteNumber; }
    public String getProductCode() { return productCode; }
    public String getProductName() { return productName; }
    public Integer getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public QuoteStatus getStatus() { return status; }

    public void replace() {
        this.status = QuoteStatus.REMPLACE;
    }

    public void cancel() {
        this.status = QuoteStatus.ANNULE;
    }

    public void confirm() {
        this.status = QuoteStatus.CONFIRME;
    }
}
