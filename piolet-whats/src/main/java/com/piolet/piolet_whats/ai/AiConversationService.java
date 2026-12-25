
package com.piolet.piolet_whats.ai;

import com.piolet.piolet_whats.order.OrderCalculation;
import com.piolet.piolet_whats.order.OrderService;
import com.piolet.piolet_whats.order.ProductService;
import com.piolet.piolet_whats.order.Quote;
import com.piolet.piolet_whats.order.QuoteMessageParser;
import com.piolet.piolet_whats.order.QuoteService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class AiConversationService {

    private final MessageUnderstandingService understandingService;
    private final ParsedMessageValidator validator;
    private final ConversationContext conversationContext;
    private final ContextResolver contextResolver;
    private final AmbiguityHandler ambiguityHandler;
    private final ProductService productService;
    private final QuoteService quoteService;
    private final QuoteMessageParser quoteMessageParser;
    private final OrderService orderService;

    public AiConversationService(
            MessageUnderstandingService understandingService,
            ParsedMessageValidator validator,
            ConversationContext conversationContext,
            ContextResolver contextResolver,
            AmbiguityHandler ambiguityHandler,
            ProductService productService,
            QuoteService quoteService,
            QuoteMessageParser quoteMessageParser,
            OrderService orderService
    ) {
        this.understandingService = understandingService;
        this.validator = validator;
        this.conversationContext = conversationContext;
        this.contextResolver = contextResolver;
        this.ambiguityHandler = ambiguityHandler;
        this.productService = productService;
        this.quoteService = quoteService;
        this.quoteMessageParser = quoteMessageParser;
        this.orderService = orderService;
    }

    public String process(String phone, String message) {

        // 1. Confirmation stricte : Java décide, jamais le LLM.
        Integer quoteNumber =
                quoteMessageParser.extractQuoteNumber(message);

        if (quoteNumber != null) {
            orderService.confirmQuote(phone, quoteNumber);
            conversationContext.remove(phone);
            return "Votre commande est confirmée !";
        }

        // 2. Annulation
        if (quoteMessageParser.isCancelMessage(message)) {
            String result = orderService.cancelActiveQuote(phone);
            conversationContext.remove(phone);
            return result;
        }

        // 3. Compréhension du message avec Gemini
        ParsedMessage current = understandingService.understand(message);

        ParsedMessage previous = conversationContext.get(phone);

        ParsedMessage merged = contextResolver.merge(previous, current);

        merged = validator.validate(merged);

        // 4. Vérifier les informations manquantes
        String question = ambiguityHandler.getClarificationQuestion(merged);

        if (question != null) {
            conversationContext.save(phone, merged);
            return question;
        }

        // 5. Créer le devis
        if (merged.intention() == ParsedMessage.Intent.DEVIS
                || merged.intention() == ParsedMessage.Intent.MODIFIER) {

            OrderCalculation calculation;

            if (merged.surface() != null) {
                calculation = productService.calculateBySurface(
                        merged.productCode(),
                        BigDecimal.valueOf(merged.surface())
                );
            } else {
                calculation = productService.calculateByQuantity(
                        merged.productCode(),
                        merged.quantity()
                );
            }

            Quote quote = quoteService.createQuote(
                    phone,
                    calculation.productCode(),
                    calculation.quantity()
            );

            conversationContext.remove(phone);

            return "Votre devis n°" + quote.getQuoteNumber()
                    + " est prêt !\n\n"
                    + "Produit : " + quote.getProductName() + "\n"
                    + "Référence : " + quote.getProductCode() + "\n"
                    + "Quantité : " + quote.getQuantity() + " plaques\n"
                    + "Prix unitaire : " + quote.getUnitPrice() + " €\n"
                    + "Total : " + quote.getTotalPrice() + " €\n\n"
                    + "Pour confirmer, écrivez exactement : "
                    + "Je valide le devis " + quote.getQuoteNumber();
        }

        conversationContext.remove(phone);

        return "Pouvez-vous préciser votre demande ?";
    }
}
