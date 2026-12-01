package com.nimbleways.springboilerplate.services.implementations.product;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.expirableProduct;
import static com.nimbleways.springboilerplate.utils.ProductFixtures.normalProduct;
import static com.nimbleways.springboilerplate.utils.ProductFixtures.seasonalProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@UnitTest
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    private static final LocalDate EXPIRY_DATE = LocalDate.of(2026, 6, 1);

    @Mock
    private ProductRepository productRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ProductService productService;

    @Test
    void sellDecrementsTheStockAndSavesTheProduct() {
        Product product = normalProduct("USB Cable", 30, 15);

        productService.sell(product);

        assertThat(product.getAvailable()).isEqualTo(29);
        verify(productRepository).save(product);
        verifyNoInteractions(notificationService);
    }

    @Test
    void notifyDelaySendsTheLeadTimeWithoutTouchingTheStock() {
        Product product = normalProduct("RJ45 Cable", 0, 15);

        productService.notifyDelay(product);

        assertThat(product.getAvailable()).isZero();
        assertThat(product.getLeadTime()).isEqualTo(15);
        verify(notificationService).sendDelayNotification(15, "RJ45 Cable");
        verifyNoInteractions(productRepository);
    }

    @Test
    void notifyOutOfStockOnlySendsTheNotification() {
        Product product = seasonalProduct("Grapes", 30, 15, null, null);

        productService.notifyOutOfStock(product);

        assertThat(product.getAvailable()).isEqualTo(30);
        verify(notificationService).sendOutOfStockNotification("Grapes");
        verifyNoInteractions(productRepository);
    }

    @Test
    void markAsOutOfStockNotifiesAndEmptiesTheStock() {
        Product product = seasonalProduct("Cherry", 30, 15, null, null);

        productService.markAsOutOfStock(product);

        assertThat(product.getAvailable()).isZero();
        verify(notificationService).sendOutOfStockNotification("Cherry");
        verify(productRepository).save(product);
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void markAsExpiredNotifiesWithTheExpiryDateAndEmptiesTheStock() {
        Product product = expirableProduct("Milk", 6, 90, EXPIRY_DATE);

        productService.markAsExpired(product);

        assertThat(product.getAvailable()).isZero();
        verify(notificationService).sendExpirationNotification("Milk", EXPIRY_DATE);
        verify(productRepository).save(product);
        verifyNoMoreInteractions(notificationService);
    }
}
