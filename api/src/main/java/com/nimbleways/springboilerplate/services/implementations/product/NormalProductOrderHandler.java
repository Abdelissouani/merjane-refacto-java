package com.nimbleways.springboilerplate.services.implementations.product;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** A normal product is sold while in stock; otherwise customers are told about the restocking delay. */
@Component
@RequiredArgsConstructor
public class NormalProductOrderHandler implements ProductOrderHandler {

    private final ProductService productService;

    @Override
    public ProductType supportedType() {
        return ProductType.NORMAL;
    }

    @Override
    public void handle(Product product) {
        if (product.isInStock()) {
            productService.sell(product);
        } else if (product.hasLeadTime()) {
            productService.notifyDelay(product);
        }
    }
}
