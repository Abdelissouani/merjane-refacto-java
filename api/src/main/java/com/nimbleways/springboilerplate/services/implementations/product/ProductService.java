package com.nimbleways.springboilerplate.services.implementations.product;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * The outcomes an ordered product can end up with: each one updates the stock and/or notifies the
 * customers. Deciding which outcome applies is the job of the {@link ProductOrderHandler}s.
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final NotificationService notificationService;

    public void sell(Product product) {
        product.decrementAvailable();
        productRepository.save(product);
    }

    public void notifyDelay(Product product) {
        notificationService.sendDelayNotification(product.getLeadTime(), product.getName());
    }

    public void notifyOutOfStock(Product product) {
        notificationService.sendOutOfStockNotification(product.getName());
    }

    public void markAsOutOfStock(Product product) {
        notifyOutOfStock(product);
        product.markAsUnavailable();
        productRepository.save(product);
    }

    public void markAsExpired(Product product) {
        notificationService.sendExpirationNotification(product.getName(), product.getExpiryDate());
        product.markAsUnavailable();
        productRepository.save(product);
    }
}
