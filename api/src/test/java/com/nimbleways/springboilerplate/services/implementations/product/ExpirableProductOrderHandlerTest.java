package com.nimbleways.springboilerplate.services.implementations.product;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.expirableProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@UnitTest
@ExtendWith(MockitoExtension.class)
class ExpirableProductOrderHandlerTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    @Mock
    private ProductService productService;

    private ExpirableProductOrderHandler handler;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        handler = new ExpirableProductOrderHandler(productService, fixedClock);
    }

    @Test
    void supportsExpirableProducts() {
        assertThat(handler.supportedType()).isEqualTo(ProductType.EXPIRABLE);
    }

    @Test
    void notExpiredAndInStockProductIsSold() {
        Product product = expirableProduct("Butter", 30, 15, TODAY.plusDays(26));

        handler.handle(product);

        verify(productService).sell(product);
        verifyNoMoreInteractions(productService);
    }

    @Test
    void expiredProductIsMarkedExpired() {
        Product product = expirableProduct("Milk", 6, 90, TODAY.minusDays(2));

        handler.handle(product);

        verify(productService).markAsExpired(product);
        verifyNoMoreInteractions(productService);
    }

    @Test
    void productExpiringTodayIsMarkedExpired() {
        Product product = expirableProduct("Yogurt", 6, 90, TODAY);

        handler.handle(product);

        verify(productService).markAsExpired(product);
        verifyNoMoreInteractions(productService);
    }

    @Test
    void outOfStockProductIsMarkedExpired() {
        Product product = expirableProduct("Cheese", 0, 15, TODAY.plusDays(26));

        handler.handle(product);

        verify(productService).markAsExpired(product);
        verifyNoMoreInteractions(productService);
    }
}
