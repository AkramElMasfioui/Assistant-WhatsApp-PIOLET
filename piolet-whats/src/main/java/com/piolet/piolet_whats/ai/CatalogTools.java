
package com.piolet.piolet_whats.ai;

import com.piolet.piolet_whats.order.Product;
import com.piolet.piolet_whats.order.ProductRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CatalogTools {

    private final ProductRepository productRepository;

    public CatalogTools(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Tool(description = "Consulter le catalogue des produits disponibles. "
            + "Retourne le code, le nom et la surface couverte par chaque produit. "
            + "Ne calcule aucun prix et ne modifie jamais le stock.")
    public List<ProductInfo> consulterCatalogue() {

        return productRepository.findAll()
                .stream()
                .map(product -> new ProductInfo(
                        product.getCode(),
                        product.getName(),
                        product.getUnitArea().toPlainString()
                ))
                .toList();
    }

    public record ProductInfo(
            String code,
            String name,
            String unitArea
    ) {
    }
}
