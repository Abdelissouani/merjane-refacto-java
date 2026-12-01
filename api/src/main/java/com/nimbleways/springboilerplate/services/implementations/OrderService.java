package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.exceptions.OrderNotFoundException;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.services.implementations.product.ProductOrderProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductOrderProcessor productOrderProcessor;

    /**
     * Applies the fulfillment rules to every product of the order, atomically.
     *
     * @return the id of the processed order
     * @throws OrderNotFoundException if no order has this id
     */
    @Transactional
    public Long processOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        order.getItems().forEach(productOrderProcessor::process);
        return order.getId();
    }
}
