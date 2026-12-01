package com.nimbleways.springboilerplate.services.implementations;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.normalProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.exceptions.OrderNotFoundException;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.services.implementations.product.ProductOrderProcessor;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@UnitTest
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final Long ORDER_ID = 42L;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductOrderProcessor productOrderProcessor;

    @InjectMocks
    private OrderService orderService;

    @Test
    void everyProductOfTheOrderIsProcessedAndTheOrderIdIsReturned() {
        Product usbCable = normalProduct("USB Cable", 30, 15);
        Product usbDongle = normalProduct("USB Dongle", 0, 10);
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(new Order(ORDER_ID, Set.of(usbCable, usbDongle))));

        Long processedOrderId = orderService.processOrder(ORDER_ID);

        assertThat(processedOrderId).isEqualTo(ORDER_ID);
        verify(productOrderProcessor).process(usbCable);
        verify(productOrderProcessor).process(usbDongle);
    }

    @Test
    void unknownOrderIsRejected() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.processOrder(ORDER_ID))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessage("Order 42 not found");
        verifyNoInteractions(productOrderProcessor);
    }
}
