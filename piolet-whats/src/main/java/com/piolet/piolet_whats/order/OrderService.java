
package com.piolet.piolet_whats.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final ConversationRepository conversationRepository;
    private final QuoteRepository quoteRepository;
    private final ProductRepository productRepository;
    private final CustomerOrderRepository customerOrderRepository;

    public OrderService(
            ConversationRepository conversationRepository,
            QuoteRepository quoteRepository,
            ProductRepository productRepository,
            CustomerOrderRepository customerOrderRepository
    ) {
        this.conversationRepository = conversationRepository;
        this.quoteRepository = quoteRepository;
        this.productRepository = productRepository;
        this.customerOrderRepository = customerOrderRepository;
    }

    // Confirmer un devis et réserver le stock
    @Transactional
    public CustomerOrder confirmQuote(String customerPhone, Integer quoteNumber) {

        // 1. Verrouiller la conversation du client
        Conversation conversation = conversationRepository
                .findByPhoneForUpdate(customerPhone)
                .orElseThrow(() ->
                        new IllegalArgumentException("Conversation introuvable.")
                );

        // 2. Verrouiller le devis demandé
        Quote quote = quoteRepository
                .findByConversationAndNumberForUpdate(
                        conversation.getId(),
                        quoteNumber
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Devis introuvable : " + quoteNumber)
                );

        // 3. Éviter une deuxième réservation
        if (quote.getStatus() == QuoteStatus.CONFIRME) {
            return customerOrderRepository.findByQuote_Id(quote.getId())
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Le devis est confirmé, mais la commande est introuvable."
                            )
                    );
        }

        // 4. Refuser les devis remplacés
        if (quote.getStatus() == QuoteStatus.REMPLACE) {
            throw new IllegalArgumentException(
                    "Ce devis a été remplacé. Veuillez valider le devis actif."
            );
        }

        // 5. Refuser les devis annulés
        if (quote.getStatus() == QuoteStatus.ANNULE) {
            throw new IllegalArgumentException(
                    "Ce devis a été annulé. Il ne peut plus être confirmé."
            );
        }

        // 6. Seul un devis actif peut être confirmé
        if (quote.getStatus() != QuoteStatus.ACTIF) {
            throw new IllegalArgumentException(
                    "Ce devis ne peut pas être confirmé."
            );
        }

        // 7. Verrouiller le produit
        Product product = productRepository
                .findByCodeForUpdate(quote.getProductCode())
                .orElseThrow(() ->
                        new IllegalArgumentException("Produit introuvable.")
                );

        // 8. Décrémenter le stock
        product.decreaseStock(quote.getQuantity());

        // 9. Créer la commande
        CustomerOrder order = new CustomerOrder(quote);

        // 10. Confirmer le devis
        quote.confirm();

        productRepository.save(product);
        quoteRepository.save(quote);

        return customerOrderRepository.save(order);
    }

    // Annuler le devis actif du client
    @Transactional
    public String cancelActiveQuote(String customerPhone) {

        Conversation conversation = conversationRepository
                .findByPhoneForUpdate(customerPhone)
                .orElseThrow(() ->
                        new IllegalArgumentException("Conversation introuvable.")
                );

        Quote quote = quoteRepository
                .findActiveQuoteForUpdate(
                        conversation.getId(),
                        QuoteStatus.ACTIF
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Aucun devis actif à annuler."
                        )
                );

        quote.cancel();
        quoteRepository.save(quote);

        return "Le devis " + quote.getQuoteNumber() + " a été annulé.";
    }
}
