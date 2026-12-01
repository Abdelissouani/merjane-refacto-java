package com.nimbleways.springboilerplate.services.implementations.product;

import static com.nimbleways.springboilerplate.utils.ProductFixtures.seasonalProduct;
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
class SeasonalProductOrderHandlerTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    @Mock
    private ProductService productService;

    private SeasonalProductOrderHandler handler;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        handler = new SeasonalProductOrderHandler(productService, fixedClock);
    }

    @Test
    void supportsSeasonalProducts() {
        assertThat(handler.supportedType()).isEqualTo(ProductType.SEASONAL);
    }

    @Test
    void inSeasonAndInStockProductIsSold() {
        Product product = seasonalProduct("Watermelon", 30, 15, TODAY.minusDays(2), TODAY.plusDays(58));

        handler.handle(product);

        verify(productService).sell(product);
        verifyNoMoreInteractions(productService);
    }

    @Test
    void outOfStockProductRestockableBeforeSeasonEndTriggersADelayNotification() {
        Product product = seasonalProduct("Strawberry", 0, 15, TODAY.minusDays(2), TODAY.plusDays(58));

        handler.handle(product);

        verify(productService).notifyDelay(product);
        verifyNoMoreInteractions(productService);
    }

    @Test
    void outOfStockProductRestockedAfterSeasonEndIsMarkedOutOfStock() {
        Product product = seasonalProduct("Cherry", 0, 30, TODAY.minusDays(2), TODAY.plusDays(10));

        handler.handle(product);

        verify(productService).markAsOutOfStock(product);
        verifyNoMoreInteractions(productService);
    }

    @Test
    void productRestockedExactlyOnSeasonEndTriggersADelayNotification() {
        Product product = seasonalProduct("Melon", 0, 10, TODAY.minusDays(2), TODAY.plusDays(10));

        handler.handle(product);

        verify(productService).notifyDelay(product);
        verifyNoMoreInteractions(productService);
    }

    @Test
    void productWhoseSeasonHasEndedIsMarkedOutOfStock() {
        Product product = seasonalProduct("Peach", 30, 15, TODAY.minusDays(60), TODAY.minusDays(1));

        handler.handle(product);

        verify(productService).markAsOutOfStock(product);
        verifyNoMoreInteractions(productService);
    }

    @Test
    void productWhoseSeasonHasNotStartedTriggersAnOutOfStockNotification() {
        Product product = seasonalProduct("Grapes", 30, 15, TODAY.plusDays(180), TODAY.plusDays(240));

        handler.handle(product);

        verify(productService).notifyOutOfStock(product);
        verifyNoMoreInteractions(productService);
    }

    @Test
    void productWhoseSeasonCannotBeReachedByRestockingIsMarkedOutOfStockEvenBeforeItStarts() {
        Product product = seasonalProduct("Pumpkin", 0, 90, TODAY.plusDays(10), TODAY.plusDays(40));

        handler.handle(product);

        verify(productService).markAsOutOfStock(product);
        verifyNoMoreInteractions(productService);
    }

    @Test
    void seasonStartingTodayIsNotYetOpenSoADelayIsNotified() {
        Product product = seasonalProduct("Apricot", 30, 15, TODAY, TODAY.plusDays(60));

        handler.handle(product);

        verify(productService).notifyDelay(product);
        verifyNoMoreInteractions(productService);
    }
}
