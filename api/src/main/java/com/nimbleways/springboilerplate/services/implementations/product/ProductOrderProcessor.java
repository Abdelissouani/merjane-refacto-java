package com.nimbleways.springboilerplate.services.implementations.product;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Routes each ordered product to the {@link ProductOrderHandler} of its type. Fails at startup if a
 * product type has no handler or several, so a new type cannot be silently ignored.
 */
@Component
public class ProductOrderProcessor {

    private final Map<ProductType, ProductOrderHandler> handlersByType = new EnumMap<>(ProductType.class);

    public ProductOrderProcessor(List<ProductOrderHandler> handlers) {
        handlers.forEach(this::register);
        Set<ProductType> unsupportedTypes = EnumSet.allOf(ProductType.class);
        unsupportedTypes.removeAll(handlersByType.keySet());
        if (!unsupportedTypes.isEmpty()) {
            throw new IllegalStateException("No order handler registered for product types " + unsupportedTypes);
        }
    }

    public void process(Product product) {
        handlersByType.get(product.getType()).handle(product);
    }

    private void register(ProductOrderHandler handler) {
        ProductOrderHandler previous = handlersByType.putIfAbsent(handler.supportedType(), handler);
        if (previous != null) {
            throw new IllegalStateException("Several order handlers registered for product type " + handler.supportedType());
        }
    }
}
