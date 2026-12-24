
package com.piolet.piolet_whats.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class QuoteService {

    private final ConversationRepository conversationRepository;
    private final QuoteRepository quoteRepository;
    private final ProductRepository productRepository;

    public QuoteService(
            ConversationRepository conversationRepository,
            QuoteRepository quoteRepository,
            ProductRepository productRepository
    ) {
        this.conversationRepository = conversationRepository;
        this.quoteRepository = quoteRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Quote createQuote(
            String customerPhone,
            String productCode,
            Integer quantity
    ) {
        validateInput(customerPhone, quantity);

        // Créer la conversation si elle n'existe pas
        conversationRepository.createIfNotExists(customerPhone);

        // Verrouiller la conversation
        Conversation conversation = conversationRepository
                .findByPhoneForUpdate(customerPhone)
                .orElseThrow(() ->
                        new IllegalStateException("Conversation introuvable.")
                );

        // Récupérer le produit
        Product product = productRepository
                .findById(productCode.toUpperCase())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Produit introuvable : " + productCode
                        )
                );

        // Vérifier le stock disponible pour établir le devis
        if (quantity > product.getStock()) {
            throw new IllegalArgumentException(
                    "Stock insuffisant pour " + productCode
            );
        }

        // Calculer le prix total
        BigDecimal totalPrice = product.getUnitPrice()
                .multiply(BigDecimal.valueOf(quantity));

        // Remplacer le devis actif, s'il existe
        Quote activeQuote = quoteRepository
                .findActiveQuoteForUpdate(
                        conversation.getId(),
                        QuoteStatus.ACTIF
                )
                .orElse(null);

        if (activeQuote != null) {
            activeQuote.replace();
            quoteRepository.save(activeQuote);
        }

        // Calculer le prochain numéro de devis
        Quote lastQuote = quoteRepository
                .findFirstByConversation_IdOrderByQuoteNumberDesc(
                        conversation.getId()
                )
                .orElse(null);

        int nextNumber = (lastQuote == null)
                ? 1
                : lastQuote.getQuoteNumber() + 1;

        // Créer le nouveau devis
        Quote quote = new Quote(
                conversation,
                nextNumber,
                product,
                quantity,
                totalPrice
        );

        return quoteRepository.save(quote);
    }

    private void validateInput(String customerPhone, Integer quantity) {
        if (customerPhone == null || customerPhone.isBlank()) {
            throw new IllegalArgumentException(
                    "Le numéro client est obligatoire."
            );
        }

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "La quantité doit être supérieure à zéro."
            );
        }
    }
}
