package com.nimbleways.springboilerplate.services.implementations.product;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** An expirable product is sold while in stock and not expired; otherwise it becomes unavailable. */
@Component
@RequiredArgsConstructor
public class ExpirableProductOrderHandler implements ProductOrderHandler {

    private final ProductService productService;
    private final Clock clock;

    @Override
    public ProductType supportedType() {
        return ProductType.EXPIRABLE;
    }

    @Override
    public void handle(Product product) {
        LocalDate today = LocalDate.now(clock);
        if (product.isInStock() && !product.isExpiredAt(today)) {
            productService.sell(product);
        } else {
            productService.markAsExpired(product);
        }
    }
}
