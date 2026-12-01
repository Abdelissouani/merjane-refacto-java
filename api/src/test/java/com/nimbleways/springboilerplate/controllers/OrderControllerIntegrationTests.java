package com.nimbleways.springboilerplate.controllers;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.expirableProduct;
import static com.nimbleways.springboilerplate.utils.ProductFixtures.normalProduct;
import static com.nimbleways.springboilerplate.utils.ProductFixtures.seasonalProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * End-to-end tests of {@code POST /orders/{orderId}/processOrder}: HTTP layer, business rules and
 * persistence are exercised together; only the notification side effect is mocked.
 */
@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIntegrationTests {

    private static final LocalDate TODAY = LocalDate.now();

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void processOrderShouldReturnTheOrderIdAndUpdateEveryOrderedProduct() throws Exception {
        Product usbCable = normalProduct("USB Cable", 30, 15);
        Product usbDongle = normalProduct("USB Dongle", 0, 10);
        Product butter = expirableProduct("Butter", 30, 15, TODAY.plusDays(26));
        Product milk = expirableProduct("Milk", 6, 90, TODAY.minusDays(2));
        Product watermelon = seasonalProduct("Watermelon", 30, 15, TODAY.minusDays(2), TODAY.plusDays(58));
        Product grapes = seasonalProduct("Grapes", 30, 15, TODAY.plusDays(180), TODAY.plusDays(240));
        Order order = saveOrder(usbCable, usbDongle, butter, milk, watermelon, grapes);

        mockMvc.perform(post("/orders/{orderId}/processOrder", order.getId()).contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()));

        assertThat(reload(usbCable).getAvailable()).isEqualTo(29);
        assertThat(reload(usbDongle).getAvailable()).isZero();
        assertThat(reload(butter).getAvailable()).isEqualTo(29);
        assertThat(reload(milk).getAvailable()).isZero();
        assertThat(reload(watermelon).getAvailable()).isEqualTo(29);
        assertThat(reload(grapes).getAvailable()).isEqualTo(30);
        verify(notificationService).sendDelayNotification(10, "USB Dongle");
        verify(notificationService).sendExpirationNotification("Milk", milk.getExpiryDate());
        verify(notificationService).sendOutOfStockNotification("Grapes");
    }

    @Nested
    class NormalProduct {

        @Test
        void inStockProductIsDecremented() throws Exception {
            Product product = normalProduct("USB Cable", 30, 15);

            processOrderOf(product);

            assertThat(reload(product).getAvailable()).isEqualTo(29);
            verifyNoInteractions(notificationService);
        }

        @Test
        void outOfStockProductWithLeadTimeTriggersADelayNotification() throws Exception {
            Product product = normalProduct("USB Dongle", 0, 10);

            processOrderOf(product);

            Product reloaded = reload(product);
            assertThat(reloaded.getAvailable()).isZero();
            assertThat(reloaded.getLeadTime()).isEqualTo(10);
            verify(notificationService).sendDelayNotification(10, "USB Dongle");
        }

        @Test
        void outOfStockProductWithoutLeadTimeTriggersNothing() throws Exception {
            Product product = normalProduct("Discontinued Mouse", 0, 0);

            processOrderOf(product);

            assertThat(reload(product).getAvailable()).isZero();
            verifyNoInteractions(notificationService);
        }
    }

    @Nested
    class SeasonalProduct {

        @Test
        void inSeasonAndInStockProductIsDecremented() throws Exception {
            Product product = seasonalProduct("Watermelon", 30, 15, TODAY.minusDays(2), TODAY.plusDays(58));

            processOrderOf(product);

            assertThat(reload(product).getAvailable()).isEqualTo(29);
            verifyNoInteractions(notificationService);
        }

        @Test
        void outOfStockProductRestockableBeforeSeasonEndTriggersADelayNotification() throws Exception {
            Product product = seasonalProduct("Strawberry", 0, 15, TODAY.minusDays(2), TODAY.plusDays(58));

            processOrderOf(product);

            assertThat(reload(product).getAvailable()).isZero();
            verify(notificationService).sendDelayNotification(15, "Strawberry");
            verify(notificationService, never()).sendOutOfStockNotification(anyString());
        }

        @Test
        void outOfStockProductNotRestockableBeforeSeasonEndIsMarkedUnavailable() throws Exception {
            Product product = seasonalProduct("Cherry", 0, 30, TODAY.minusDays(2), TODAY.plusDays(10));

            processOrderOf(product);

            assertThat(reload(product).getAvailable()).isZero();
            verify(notificationService).sendOutOfStockNotification("Cherry");
            verify(notificationService, never()).sendDelayNotification(anyInt(), anyString());
        }

        @Test
        void productWhoseSeasonHasEndedIsMarkedUnavailable() throws Exception {
            Product product = seasonalProduct("Peach", 30, 15, TODAY.minusDays(60), TODAY.minusDays(1));

            processOrderOf(product);

            assertThat(reload(product).getAvailable()).isZero();
            verify(notificationService).sendOutOfStockNotification("Peach");
        }

        @Test
        void productWhoseSeasonHasNotStartedTriggersAnOutOfStockNotificationWithoutTouchingTheStock()
                throws Exception {
            Product product = seasonalProduct("Grapes", 30, 15, TODAY.plusDays(180), TODAY.plusDays(240));

            processOrderOf(product);

            assertThat(reload(product).getAvailable()).isEqualTo(30);
            verify(notificationService).sendOutOfStockNotification("Grapes");
            verify(notificationService, never()).sendDelayNotification(anyInt(), anyString());
        }

        @Test
        void seasonStartingTodayIsNotYetConsideredOpenAndTriggersADelayNotification() throws Exception {
            Product product = seasonalProduct("Apricot", 30, 15, TODAY, TODAY.plusDays(60));

            processOrderOf(product);

            assertThat(reload(product).getAvailable()).isEqualTo(30);
            verify(notificationService).sendDelayNotification(15, "Apricot");
        }
    }

    @Nested
    class ExpirableProduct {

        @Test
        void notExpiredAndInStockProductIsDecremented() throws Exception {
            Product product = expirableProduct("Butter", 30, 15, TODAY.plusDays(26));

            processOrderOf(product);

            assertThat(reload(product).getAvailable()).isEqualTo(29);
            verifyNoInteractions(notificationService);
        }

        @Test
        void expiredProductIsMarkedUnavailableAndTriggersAnExpirationNotification() throws Exception {
            LocalDate expiryDate = TODAY.minusDays(2);
            Product product = expirableProduct("Milk", 6, 90, expiryDate);

            processOrderOf(product);

            assertThat(reload(product).getAvailable()).isZero();
            verify(notificationService).sendExpirationNotification("Milk", expiryDate);
        }

        @Test
        void productExpiringTodayIsConsideredExpired() throws Exception {
            Product product = expirableProduct("Yogurt", 6, 90, TODAY);

            processOrderOf(product);

            assertThat(reload(product).getAvailable()).isZero();
            verify(notificationService).sendExpirationNotification("Yogurt", TODAY);
        }

        @Test
        void outOfStockProductTriggersAnExpirationNotification() throws Exception {
            LocalDate expiryDate = TODAY.plusDays(26);
            Product product = expirableProduct("Cheese", 0, 15, expiryDate);

            processOrderOf(product);

            assertThat(reload(product).getAvailable()).isZero();
            verify(notificationService).sendExpirationNotification("Cheese", expiryDate);
            verify(notificationService, never()).sendDelayNotification(anyInt(), anyString());
        }
    }

    @Test
    void emptyOrderIsProcessedWithoutSideEffects() throws Exception {
        Order order = saveOrder();

        mockMvc.perform(post("/orders/{orderId}/processOrder", order.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()));

        verifyNoInteractions(notificationService);
    }

    @Test
    void unknownOrderIsRejectedWithNotFound() throws Exception {
        mockMvc.perform(post("/orders/{orderId}/processOrder", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order " + Long.MAX_VALUE + " not found"));

        verifyNoInteractions(notificationService);
    }

    private void processOrderOf(Product product) throws Exception {
        Order order = saveOrder(product);
        mockMvc.perform(post("/orders/{orderId}/processOrder", order.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()));
    }

    private Order saveOrder(Product... products) {
        List<Product> savedProducts = productRepository.saveAll(List.of(products));
        Order order = new Order();
        order.setItems(new HashSet<>(savedProducts));
        return orderRepository.save(order);
    }

    private Product reload(Product product) {
        return productRepository.findById(product.getId()).orElseThrow();
    }
}
