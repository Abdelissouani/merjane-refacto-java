package com.nimbleways.springboilerplate.services.implementations.product;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;

/** Fulfillment rules applied to an ordered product of a given {@link ProductType}. */
public interface ProductOrderHandler {

    ProductType supportedType();

    void handle(Product product);
}
