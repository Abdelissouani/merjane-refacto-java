package com.nimbleways.springboilerplate.services.implementations.product;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * A seasonal product is sold while in season and in stock. Otherwise it becomes unavailable if it
 * cannot be restocked before the season ends, customers are told it is out of stock if the season has
 * not started yet, and are told about the restocking delay in the remaining cases.
 */
@Component
@RequiredArgsConstructor
public class SeasonalProductOrderHandler implements ProductOrderHandler {

    private final ProductService productService;
    private final Clock clock;

    @Override
    public ProductType supportedType() {
        return ProductType.SEASONAL;
    }

    @Override
    public void handle(Product product) {
        LocalDate today = LocalDate.now(clock);
        if (product.isInSeasonAt(today) && product.isInStock()) {
            productService.sell(product);
        } else if (product.isRestockExpectedAfterSeasonEnd(today)) {
            productService.markAsOutOfStock(product);
        } else if (product.isSeasonNotStartedAt(today)) {
            productService.notifyOutOfStock(product);
        } else {
            productService.notifyDelay(product);
        }
    }
}
