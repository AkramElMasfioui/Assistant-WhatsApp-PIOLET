
package com.piolet.piolet_whats.order;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final ProductRepository productRepository;

    public ProductController(
            ProductService productService,
            ProductRepository productRepository
    ) {
        this.productService = productService;
        this.productRepository = productRepository;
    }

    // Afficher tous les produits
    @GetMapping
    public Object getAllProducts() {
        return productRepository.findAll();
    }

    // Calculer le prix à partir d'une surface
    @GetMapping("/calculate/surface")
    public OrderCalculation calculateBySurface(
            @RequestParam String code,
            @RequestParam BigDecimal surface
    ) {
        return productService.calculateBySurface(code, surface);
    }

    // Calculer le prix à partir d'une quantité
    @GetMapping("/calculate/quantity")
    public OrderCalculation calculateByQuantity(
            @RequestParam String code,
            @RequestParam Integer quantity
    ) {
        return productService.calculateByQuantity(code, quantity);
    }
}
