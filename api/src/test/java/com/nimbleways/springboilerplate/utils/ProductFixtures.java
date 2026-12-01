package com.nimbleways.springboilerplate.utils;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import java.time.LocalDate;

/** Readable factories for the three kinds of products used across the test suite. */
public final class ProductFixtures {

    private ProductFixtures() {
    }

    public static Product normalProduct(String name, int available, int leadTime) {
        return Product.builder()
                .type(ProductType.NORMAL)
                .name(name)
                .available(available)
                .leadTime(leadTime)
                .build();
    }

    public static Product seasonalProduct(
            String name, int available, int leadTime, LocalDate seasonStartDate, LocalDate seasonEndDate) {
        return Product.builder()
                .type(ProductType.SEASONAL)
                .name(name)
                .available(available)
                .leadTime(leadTime)
                .seasonStartDate(seasonStartDate)
                .seasonEndDate(seasonEndDate)
                .build();
    }

    public static Product expirableProduct(String name, int available, int leadTime, LocalDate expiryDate) {
        return Product.builder()
                .type(ProductType.EXPIRABLE)
                .name(name)
                .available(available)
                .leadTime(leadTime)
                .expiryDate(expiryDate)
                .build();
    }
}
