
package com.piolet.piolet_whats.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Calcul d'une commande à partir d'une surface
    public OrderCalculation calculateBySurface(String productCode, BigDecimal surface) {

        validateValue(surface, "La surface");

        Product product = findProduct(productCode);

        BigDecimal numberOfPlates = surface.divide(
                product.getUnitArea(),
                0,
                RoundingMode.CEILING
        );

        int quantity = numberOfPlates.intValueExact();

        return calculateTotal(product, quantity);
    }

    // Calcul d'une commande à partir d'un nombre de plaques
    public OrderCalculation calculateByQuantity(String productCode, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "La quantité doit être supérieure à zéro."
            );
        }

        Product product = findProduct(productCode);

        return calculateTotal(product, quantity);
    }

    private Product findProduct(String productCode) {

        if (productCode == null || productCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Le code produit est obligatoire."
            );
        }

        return productRepository.findById(productCode.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Produit introuvable : " + productCode
                ));
    }

    private void validateValue(BigDecimal value, String fieldName) {

        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " doit être supérieure à zéro."
            );
        }
    }

    private OrderCalculation calculateTotal(Product product, int quantity) {

        if (quantity > product.getStock()) {
            throw new IllegalArgumentException(
                    "Stock insuffisant pour " + product.getCode()
                            + ". Stock disponible : " + product.getStock()
            );
        }

        BigDecimal total = product.getUnitPrice()
                .multiply(BigDecimal.valueOf(quantity));

        return new OrderCalculation(
                product.getCode(),
                product.getName(),
                quantity,
                total
        );
    }
}
