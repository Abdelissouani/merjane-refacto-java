package com.nimbleways.springboilerplate.entities;

/** Commercial category of a product, which drives how an order for it is fulfilled. */
public enum ProductType {
    /** No particularity: when out of stock, customers are told about the restocking delay. */
    NORMAL,
    /** Only sold during its season: out of stock beyond the season end means unavailable. */
    SEASONAL,
    /** Sold normally until its expiry date, unavailable afterwards. */
    EXPIRABLE
}
